package com.cryocybern.autotab.dao;

import com.cryocybern.autotab.db.DatabaseManager;
import com.cryocybern.autotab.model.Tarefa;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object para Tarefas
 */
public class TarefaDAO {

    private static final Logger log = LoggerFactory.getLogger(TarefaDAO.class);

    private static final String INSERT_SQL = """
        INSERT INTO tarefas (lead_id, projeto_id, titulo, descricao, prioridade, status, data_vencimento)
        VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

    private static final String UPDATE_SQL = """
        UPDATE tarefas SET lead_id=?, projeto_id=?, titulo=?, descricao=?, prioridade=?, status=?, data_vencimento=?, data_conclusao=?
        WHERE id=?
        """;

    private static final String DELETE_SQL = "DELETE FROM tarefas WHERE id=?";
    private static final String SELECT_BY_ID = "SELECT * FROM tarefas WHERE id=?";
    private static final String SELECT_ALL = "SELECT * FROM tarefas ORDER BY data_vencimento ASC NULLS LAST, prioridade DESC";
    private static final String SELECT_BY_LEAD = "SELECT * FROM tarefas WHERE lead_id=? ORDER BY data_vencimento ASC NULLS LAST";
    private static final String SELECT_BY_PROJETO = "SELECT * FROM tarefas WHERE projeto_id=? ORDER BY data_vencimento ASC NULLS LAST";
    private static final String SELECT_PENDENTES = "SELECT * FROM tarefas WHERE status IN ('Pendente','Em Andamento') ORDER BY data_vencimento ASC NULLS LAST";
    private static final String SELECT_VENCIDAS = "SELECT * FROM tarefas WHERE status IN ('Pendente','Em Andamento') AND data_vencimento < ? ORDER BY data_vencimento ASC";
    private static final String SELECT_HOJE = "SELECT * FROM tarefas WHERE status IN ('Pendente','Em Andamento') AND data_vencimento = ? ORDER BY prioridade DESC";

    public int insert(Tarefa t) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            setParams(ps, t);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) { t.setId(rs.getInt(1)); return t.getId(); }
            }
        }
        throw new SQLException("Falha ao inserir tarefa");
    }

    public void update(Tarefa t) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {
            setParams(ps, t);
            ps.setObject(8, t.getDataConclusao());
            ps.setInt(9, t.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_SQL)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Optional<Tarefa> findById(int id) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    public List<Tarefa> findAll() throws SQLException {
        List<Tarefa> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Tarefa> findByLeadId(int leadId) throws SQLException {
        List<Tarefa> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_LEAD)) {
            ps.setInt(1, leadId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Tarefa> findByProjetoId(int projetoId) throws SQLException {
        List<Tarefa> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_PROJETO)) {
            ps.setInt(1, projetoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Tarefa> findPendentes() throws SQLException {
        List<Tarefa> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_PENDENTES);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Tarefa> findVencidas(LocalDate hoje) throws SQLException {
        List<Tarefa> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_VENCIDAS)) {
            ps.setObject(1, hoje);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Tarefa> findParaHoje(LocalDate hoje) throws SQLException {
        List<Tarefa> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_HOJE)) {
            ps.setObject(1, hoje);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    private void setParams(PreparedStatement ps, Tarefa t) throws SQLException {
        ps.setObject(1, t.getLeadId() > 0 ? t.getLeadId() : null);
        ps.setObject(2, t.getProjetoId() > 0 ? t.getProjetoId() : null);
        ps.setString(3, t.getTitulo());
        ps.setString(4, t.getDescricao());
        ps.setString(5, t.getPrioridade());
        ps.setString(6, t.getStatus());
        ps.setObject(7, t.getDataVencimento());
    }

    private Tarefa mapRow(ResultSet rs) throws SQLException {
        Tarefa t = new Tarefa();
        t.setId(rs.getInt("id"));
        t.setLeadId(rs.getInt("lead_id"));
        t.setProjetoId(rs.getInt("projeto_id"));
        t.setTitulo(rs.getString("titulo"));
        t.setDescricao(rs.getString("descricao"));
        t.setPrioridade(rs.getString("prioridade"));
        t.setStatus(rs.getString("status"));
        t.setDataVencimento(rs.getObject("data_vencimento", LocalDate.class));
        t.setDataConclusao(rs.getObject("data_conclusao", LocalDate.class));
        t.setCriadoEm(rs.getObject("criado_em", LocalDateTime.class));
        return t;
    }
}