package com.cryocybern.autotab.db;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gerenciador do banco de dados SQLite local.
 * Arquivo salvo em: %USERPROFILE%/autotab_data/autotab.db
 *
 * Cada chamada a {@link #getConnection()} abre uma conexão nova e configurada,
 * para que os DAOs possam usar try-with-resources sem fechar uma conexão compartilhada.
 */
public class DatabaseManager {

    private static final Logger log = LoggerFactory.getLogger(DatabaseManager.class);
    private static final String DB_DIR_NAME = "autotab_data";
    private static final String DB_FILE_NAME = "autotab.db";

    private static String dbUrl;
    private static boolean initialized = false;

    private DatabaseManager() {}

    public static void initialize() throws SQLException, IOException {
        Path dbDir = getDbDirectory();
        Files.createDirectories(dbDir);

        Path dbFile = dbDir.resolve(DB_FILE_NAME);
        dbUrl = "jdbc:sqlite:" + dbFile.toAbsolutePath();

        try (Connection conn = openConnection()) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA journal_mode = WAL;");
            }
            createTables(conn);
            runMigrations(conn);
            seedDefaultData(conn);
        }

        initialized = true;
        log.info("Banco SQLite pronto: {}", dbFile.toAbsolutePath());
    }

    private static Path getDbDirectory() {
        String userHome = System.getProperty("user.home");
        return Paths.get(userHome, DB_DIR_NAME);
    }

    private static Connection openConnection() throws SQLException {
        if (dbUrl == null) {
            throw new IllegalStateException("Banco não inicializado. Chame initialize() primeiro.");
        }
        Connection conn = DriverManager.getConnection("jdbc:sqlite:" + getDatabaseFile().getAbsolutePath());
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute("PRAGMA busy_timeout = 5000;");
            stmt.execute("PRAGMA synchronous = NORMAL;");
        } catch (SQLException e) {
            try { conn.close(); } catch (SQLException ignored) {}
            throw e;
        }
        return conn;
    }

    /**
     * Retorna uma NOVA conexão configurada com o banco local.
     * O chamador é responsável por fechá-la (try-with-resources).
     */
    public static Connection getConnection() throws SQLException {
        if (!initialized) {
            throw new IllegalStateException("Banco não inicializado. Chame initialize() primeiro.");
        }
        return openConnection();
    }

    public static void shutdown() {
        initialized = false;
        log.info("Conexões SQLite encerradas");
    }

    private static void createTables(Connection connection) throws SQLException {
        String[] tables = {
            """
            CREATE TABLE IF NOT EXISTS leads (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                status TEXT NOT NULL DEFAULT 'Prospecção',
                nome_negocio TEXT NOT NULL,
                niche TEXT,
                contato_nome TEXT,
                telefone TEXT,
                email TEXT,
                instagram TEXT,
                endereco TEXT,
                cidade TEXT,
                fonte TEXT,
                primeiro_contato DATE,
                ultimo_followup DATE,
                proximo_passo TEXT,
                valor_estimado REAL DEFAULT 0,
                observacoes TEXT,
                criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                atualizado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS projetos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                lead_id INTEGER NOT NULL,
                pacote TEXT NOT NULL,
                valor_venda REAL NOT NULL,
                valor_entrada REAL NOT NULL,
                valor_entrega REAL NOT NULL,
                manutencao_mensal REAL DEFAULT 0,
                data_fechamento DATE,
                data_entrega_prevista DATE,
                data_entrega_real DATE,
                entrada_recebida BOOLEAN DEFAULT FALSE,
                entrega_recebida BOOLEAN DEFAULT FALSE,
                depoimento_coletado BOOLEAN DEFAULT FALSE,
                indicacao_gerada BOOLEAN DEFAULT FALSE,
                status TEXT NOT NULL DEFAULT 'Em Andamento',
                observacoes TEXT,
                criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                atualizado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (lead_id) REFERENCES leads(id) ON DELETE CASCADE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS receitas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                projeto_id INTEGER,
                tipo TEXT NOT NULL,
                descricao TEXT,
                valor REAL NOT NULL,
                data_recebimento DATE NOT NULL,
                observacoes TEXT,
                criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (projeto_id) REFERENCES projetos(id) ON DELETE SET NULL
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS despesas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                categoria TEXT NOT NULL,
                descricao TEXT,
                valor REAL NOT NULL,
                data_despesa DATE NOT NULL,
                recorrente BOOLEAN DEFAULT FALSE,
                observacoes TEXT,
                criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS tarefas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                lead_id INTEGER,
                projeto_id INTEGER,
                titulo TEXT NOT NULL,
                descricao TEXT,
                prioridade TEXT DEFAULT 'Média',
                status TEXT NOT NULL DEFAULT 'Pendente',
                data_vencimento DATE,
                data_conclusao DATE,
                criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (lead_id) REFERENCES leads(id) ON DELETE CASCADE,
                FOREIGN KEY (projeto_id) REFERENCES projetos(id) ON DELETE CASCADE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS configuracoes (
                chave TEXT PRIMARY KEY,
                valor TEXT,
                descricao TEXT
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS historico_interacoes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                lead_id INTEGER NOT NULL,
                tipo TEXT NOT NULL,
                descricao TEXT,
                resultado TEXT,
                proxima_acao TEXT,
                data_interacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (lead_id) REFERENCES leads(id) ON DELETE CASCADE
            )
            """
        };

        try (Statement stmt = connection.createStatement()) {
            for (String sql : tables) {
                stmt.execute(sql);
            }
        }

        createIndexes(connection);
    }

    private static void createIndexes(Connection connection) throws SQLException {
        String[] indexes = {
            "CREATE INDEX IF NOT EXISTS idx_leads_status ON leads(status)",
            "CREATE INDEX IF NOT EXISTS idx_leads_cidade ON leads(cidade)",
            "CREATE INDEX IF NOT EXISTS idx_leads_niche ON leads(niche)",
            "CREATE INDEX IF NOT EXISTS idx_projetos_lead ON projetos(lead_id)",
            "CREATE INDEX IF NOT EXISTS idx_projetos_status ON projetos(status)",
            "CREATE INDEX IF NOT EXISTS idx_receitas_data ON receitas(data_recebimento)",
            "CREATE INDEX IF NOT EXISTS idx_despesas_data ON despesas(data_despesa)",
            "CREATE INDEX IF NOT EXISTS idx_tarefas_vencimento ON tarefas(data_vencimento)",
            "CREATE INDEX IF NOT EXISTS idx_historico_lead ON historico_interacoes(lead_id)"
        };

        try (Statement stmt = connection.createStatement()) {
            for (String sql : indexes) {
                stmt.execute(sql);
            }
        }
    }

    private static void runMigrations(Connection connection) throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS schema_migrations (
                    version INTEGER PRIMARY KEY,
                    applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);
        }

        int currentVersion = 0;
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COALESCE(MAX(version), 0) FROM schema_migrations")) {
            if (rs.next()) currentVersion = rs.getInt(1);
        }

        // Migrações futuras virão aqui
        // if (currentVersion < 1) { ... migrate ... }

        if (currentVersion == 0) {
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("INSERT INTO schema_migrations (version) VALUES (1)");
            }
        }
    }

    private static void seedDefaultData(Connection connection) throws SQLException {
        String[][] configs = {
            {"empresa_nome", "CryoCybern", "Nome exibido no app"},
            {"pacote_landing", "1200", "Valor padrão Landing Page"},
            {"pacote_site_completo", "1700", "Valor padrão Site Completo"},
            {"pacote_site_automacao", "2500", "Valor padrão Site + Automação"},
            {"pacote_ecommerce", "2200", "Valor padrão E-commerce Simples"},
            {"manutencao_basico", "97", "Manutenção Básica/mês"},
            {"manutencao_pro", "147", "Manutenção Pro/mês"},
            {"manutencao_full", "297", "Manutenção Full/mês"},
            {"desconto_estreia_pct", "40", "Desconto estreia (%)"},
            {"desconto_segunda_onda_pct", "25", "Desconto 2ª onda (%)"},
            {"entrada_pct", "50", "Entrada (%)"},
            {"meta_leads_semana", "10", "Meta leads novos/semana"},
            {"meta_propostas_semana", "3", "Meta propostas/semana"},
            {"meta_fechamentos_mes", "2", "Meta fechamentos/mês"},
            {"meta_receita_mes", "5000", "Meta de receita do mês (R$)"},
            {"meta_lucro_mes", "3000", "Meta de lucro do mês (R$)"},
            {"meta_recorrente", "1000", "Meta de receita recorrente (R$/mês)"}
        };

        String sql = "INSERT OR IGNORE INTO configuracoes (chave, valor, descricao) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (String[] c : configs) {
                ps.setString(1, c[0]);
                ps.setString(2, c[1]);
                ps.setString(3, c[2] != null ? c[2] : "");
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public static String getConfig(String chave) throws SQLException {
        String sql = "SELECT valor FROM configuracoes WHERE chave = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, chave);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    public static void setConfig(String chave, String valor) throws SQLException {
        String sql = "INSERT INTO configuracoes (chave, valor) VALUES (?, ?) "
                + "ON CONFLICT(chave) DO UPDATE SET valor = excluded.valor";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, chave);
            ps.setString(2, valor);
            ps.executeUpdate();
        }
    }

    public static Map<String, String> getAllConfigs() throws SQLException {
        Map<String, String> map = new LinkedHashMap<>();
        String sql = "SELECT chave, valor FROM configuracoes ORDER BY chave";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("chave"), rs.getString("valor"));
            }
        }
        return map;
    }

    public static double getConfigDouble(String chave, double padrao) {
        try {
            String v = getConfig(chave);
            if (v != null && !v.isBlank()) return Double.parseDouble(v.replace(",", "."));
        } catch (Exception e) {
            log.warn("Config '{}' inválida, usando padrão {}", chave, padrao);
        }
        return padrao;
    }

    public static File getDatabaseFile() {
        return getDbDirectory().resolve(DB_FILE_NAME).toFile();
    }

    /**
     * Gera um backup consistente do banco usando VACUUM INTO (SQLite 3.27+).
     */
    public static void backupTo(File destination) throws IOException, SQLException {
        File dest = destination.getAbsoluteFile();
        if (dest.getParentFile() != null) {
            Files.createDirectories(dest.getParentFile().toPath());
        }
        Files.deleteIfExists(dest.toPath());

        String path = dest.getAbsolutePath().replace("'", "''");
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("VACUUM INTO '" + path + "'");
        }
        log.info("Backup do banco salvo em {}", dest);
    }
}
