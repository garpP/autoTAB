package com.cryocybern.autotab.ui;

import com.cryocybern.autotab.db.DatabaseManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Aba de Configurações: preços, descontos, metas e backup do banco local.
 */
public class ConfigTab extends BaseTab {

    private final Map<String, TextField> campos = new LinkedHashMap<>();
    private final Map<String, String> valoresAtuais = new LinkedHashMap<>();
    private Label lblDbPath;
    private Label lblDbInfo;
    private Label lblStatus;

    private static final String[][] GRUPOS = {
        {"🏢 Empresa", "empresa_nome"},
        {"📦 Preços dos Pacotes (R$)", "pacote_landing", "pacote_site_completo", "pacote_site_automacao", "pacote_ecommerce"},
        {"🔧 Manutenção Mensal (R$)", "manutencao_basico", "manutencao_pro", "manutencao_full"},
        {"🏷️ Descontos e Entrada (%)", "desconto_estreia_pct", "desconto_segunda_onda_pct", "entrada_pct"},
        {"🎯 Metas", "meta_leads_semana", "meta_propostas_semana", "meta_fechamentos_mes",
                "meta_receita_mes", "meta_lucro_mes", "meta_recorrente"}
    };

    private static final Map<String, String> LABELS = Map.ofEntries(
        Map.entry("empresa_nome", "Nome da empresa"),
        Map.entry("pacote_landing", "Landing Page"),
        Map.entry("pacote_site_completo", "Site Completo"),
        Map.entry("pacote_site_automacao", "Site + Automação"),
        Map.entry("pacote_ecommerce", "E-commerce Simples"),
        Map.entry("manutencao_basico", "Manutenção Básica / mês"),
        Map.entry("manutencao_pro", "Manutenção Pro / mês"),
        Map.entry("manutencao_full", "Manutenção Full / mês"),
        Map.entry("desconto_estreia_pct", "Desconto Estreia"),
        Map.entry("desconto_segunda_onda_pct", "Desconto 2ª Onda"),
        Map.entry("entrada_pct", "Entrada padrão do projeto"),
        Map.entry("meta_leads_semana", "Meta de leads novos / semana"),
        Map.entry("meta_propostas_semana", "Meta de propostas / semana"),
        Map.entry("meta_fechamentos_mes", "Meta de fechamentos / mês"),
        Map.entry("meta_receita_mes", "Meta de receita do mês (R$)"),
        Map.entry("meta_lucro_mes", "Meta de lucro do mês (R$)"),
        Map.entry("meta_recorrente", "Meta de receita recorrente (R$/mês)")
    );

    private static final Map<String, String> PADROES = Map.ofEntries(
        Map.entry("empresa_nome", "CryoCybern"),
        Map.entry("pacote_landing", "1200"),
        Map.entry("pacote_site_completo", "1700"),
        Map.entry("pacote_site_automacao", "2500"),
        Map.entry("pacote_ecommerce", "2200"),
        Map.entry("manutencao_basico", "97"),
        Map.entry("manutencao_pro", "147"),
        Map.entry("manutencao_full", "297"),
        Map.entry("desconto_estreia_pct", "40"),
        Map.entry("desconto_segunda_onda_pct", "25"),
        Map.entry("entrada_pct", "50"),
        Map.entry("meta_leads_semana", "10"),
        Map.entry("meta_propostas_semana", "3"),
        Map.entry("meta_fechamentos_mes", "2"),
        Map.entry("meta_receita_mes", "5000"),
        Map.entry("meta_lucro_mes", "3000"),
        Map.entry("meta_recorrente", "1000")
    );

    public ConfigTab(MainWindow mainWindow) {
        super(mainWindow, "Config", "⚙️");
    }

    @Override
    protected void initializeUI() {
        VBox box = new VBox(16);
        box.setPadding(new Insets(16));

        Label titulo = new Label("⚙️ Configurações");
        titulo.getStyleClass().add("dashboard-title");

        // Formulário dinâmico a partir dos grupos
        for (String[] grupo : GRUPOS) {
            VBox painel = new VBox(8);
            painel.getStyleClass().add("panel");
            painel.setPadding(new Insets(14));

            Label lblGrupo = new Label(grupo[0]);
            lblGrupo.getStyleClass().add("section-title");
            painel.getChildren().add(lblGrupo);

            GridPane grid = new GridPane();
            grid.setHgap(12);
            grid.setVgap(8);
            grid.setPadding(new Insets(4, 0, 0, 0));
            int row = 0;
            for (int i = 1; i < grupo.length; i++) {
                String chave = grupo[i];
                Label lbl = new Label(LABELS.getOrDefault(chave, chave));
                lbl.setMinWidth(240);
                TextField tf = new TextField();
                tf.setPrefWidth(180);
                tf.setMaxWidth(220);
                campos.put(chave, tf);
                grid.add(lbl, 0, row);
                grid.add(tf, 1, row);
                row++;
            }
            painel.getChildren().add(grid);
            box.getChildren().add(painel);
        }

        // Botões salvar / restaurar
        Button btnSalvar = new Button("💾 Salvar Configurações");
        btnSalvar.getStyleClass().add("btn-primary");
        btnSalvar.setOnAction(e -> salvar());

        Button btnRestaurar = new Button("↩️ Restaurar Padrões");
        btnRestaurar.setOnAction(e -> {
            if (mainWindow.showConfirm("Restaurar", "Restaurar todos os valores padrão?")) {
                restaurarPadroes();
                salvar();
            }
        });

        lblStatus = new Label();
        lblStatus.getStyleClass().add("muted-label");

        HBox botoes = new HBox(10, btnSalvar, btnRestaurar, lblStatus);
        botoes.setAlignment(Pos.CENTER_LEFT);
        box.getChildren().add(botoes);

        // Banco de dados / backup
        VBox dbPanel = new VBox(8);
        dbPanel.getStyleClass().add("panel");
        dbPanel.setPadding(new Insets(14));

        Label lblDbTitulo = new Label("🗄️ Banco de Dados Local");
        lblDbTitulo.getStyleClass().add("section-title");

        lblDbPath = new Label();
        lblDbPath.setWrapText(true);
        lblDbInfo = new Label();
        lblDbInfo.getStyleClass().add("muted-label");

        Button btnBackup = new Button("💾 Fazer Backup Agora");
        btnBackup.setOnAction(e -> fazerBackup());
        Button btnAbrirPasta = new Button("📂 Abrir Pasta do Banco");
        btnAbrirPasta.setOnAction(e -> abrirPastaBanco());
        Button btnExportarTudo = new Button("📤 Exportar Todos os Dados (CSV)");
        btnExportarTudo.setOnAction(e -> exportarTudo());

        HBox dbBotoes = new HBox(10, btnBackup, btnAbrirPasta, btnExportarTudo);
        dbPanel.getChildren().addAll(lblDbTitulo, lblDbPath, lblDbInfo, dbBotoes);

        Label sobre = new Label("autoTab v1.0.0  •  JavaFX + SQLite local  •  CryoCybern  •  "
                + "Os dados ficam somente neste computador.");
        sobre.getStyleClass().add("muted-label");

        box.getChildren().addAll(dbPanel, sobre);

        ScrollPane scroll = new ScrollPane(box);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("dashboard-scroll");
        content.setCenter(scroll);
    }

    @Override
    public void carregarDados() throws SQLException {
        Map<String, String> configs = DatabaseManager.getAllConfigs();
        valoresAtuais.clear();
        valoresAtuais.putAll(configs);
        javafx.application.Platform.runLater(() -> {
            for (Map.Entry<String, TextField> e : campos.entrySet()) {
                String v = configs.get(e.getKey());
                e.getValue().setText(v != null ? v : PADROES.getOrDefault(e.getKey(), ""));
            }
            atualizarInfoBanco();
            lblStatus.setText("");
        });
    }

    private void atualizarInfoBanco() {
        File db = DatabaseManager.getDatabaseFile();
        lblDbPath.setText("Arquivo: " + db.getAbsolutePath());
        if (db.exists()) {
            lblDbInfo.setText("Tamanho: " + String.format("%,d", db.length() / 1024) + " KB");
        } else {
            lblDbInfo.setText("Arquivo ainda não criado");
        }
    }

    private void salvar() {
        // Validar números (aceita vírgula ou ponto)
        for (Map.Entry<String, TextField> e : campos.entrySet()) {
            String chave = e.getKey();
            String valor = e.getValue().getText() == null ? "" : e.getValue().getText().trim();
            if (chave.equals("empresa_nome")) {
                if (valor.isEmpty()) valor = PADROES.get(chave);
            } else {
                try {
                    Double.parseDouble(valor.replace(",", "."));
                } catch (NumberFormatException ex) {
                    mainWindow.showError("Validação",
                            "Valor inválido para '" + LABELS.getOrDefault(chave, chave) + "': " + valor);
                    return;
                }
            }
            try {
                DatabaseManager.setConfig(chave, valor.replace(",", "."));
            } catch (SQLException ex) {
                mainWindow.showError("Erro", "Falha ao salvar configuração: " + ex.getMessage());
                return;
            }
        }
        lblStatus.setText("✅ Configurações salvas");
        mainWindow.setStatus("Configurações salvas");
    }

    private void restaurarPadroes() {
        for (Map.Entry<String, TextField> e : campos.entrySet()) {
            e.getValue().setText(PADROES.getOrDefault(e.getKey(), ""));
        }
    }

    private void fazerBackup() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Salvar backup do banco");
        chooser.setInitialFileName("autotab_backup_" + LocalDate.now() + ".db");
        File home = new File(System.getProperty("user.home"));
        if (home.isDirectory()) chooser.setInitialDirectory(home);
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Banco SQLite (*.db)", "*.db"),
                new FileChooser.ExtensionFilter("Todos os arquivos", "*.*"));
        File destino = chooser.showSaveDialog(mainWindow.getStage());
        if (destino == null) return;
        try {
            DatabaseManager.backupTo(destino);
            mainWindow.showInfo("Backup", "Backup salvo em:\n" + destino.getAbsolutePath());
            updateInfo();
        } catch (Exception e) {
            mainWindow.showError("Erro", "Falha ao gerar backup: " + e.getMessage());
        }
    }

    private void abrirPastaBanco() {
        try {
            File dir = DatabaseManager.getDatabaseFile().getParentFile();
            if (dir != null && dir.exists() && java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().open(dir);
            } else {
                mainWindow.showInfo("Pasta do Banco", dir != null ? dir.getAbsolutePath() : "—");
            }
        } catch (Exception e) {
            mainWindow.showError("Erro", "Não foi possível abrir a pasta: " + e.getMessage());
        }
    }

    private void exportarTudo() {
        try {
            File home = new File(System.getProperty("user.home"));
            String data = LocalDate.now().toString();
            var metrics = mainWindow.getMetrics();
            File fLeads = new File(home, "autotab_leads_" + data + ".csv");
            File fProjetos = new File(home, "autotab_projetos_" + data + ".csv");
            File fFin = new File(home, "autotab_financeiro_" + data + ".csv");
            Files.writeString(fLeads.toPath(), metrics.exportarLeadsCSV());
            Files.writeString(fProjetos.toPath(), metrics.exportarProjetosCSV());
            Files.writeString(fFin.toPath(),
                    metrics.exportarFinanceiroCSV(LocalDate.of(2000, 1, 1), LocalDate.of(2100, 12, 31)));
            mainWindow.showInfo("Exportado", "Arquivos CSV salvos em:\n" + home.getAbsolutePath());
        } catch (Exception e) {
            mainWindow.showError("Erro", "Falha ao exportar: " + e.getMessage());
        }
    }

    private void updateInfo() {
        atualizarInfoBanco();
    }
}
