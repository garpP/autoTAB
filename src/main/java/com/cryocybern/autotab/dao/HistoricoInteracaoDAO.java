package com.cryocybern.autotab.dao;

import com.cryocybern.autotab.db.DatabaseManager;
import com.cryocybern.autotab.model.HistoricoInteracao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object para Histórico de Interações
 */
public class HistoricoInteracaoDAO {

    private static final Logger log = LoggerFactory.getLogger(HistoricoInteracaoDAO.class);

    private static final String INSERT_SQL = """
        INSERT INTO historico_interacoes (lead_id, tipo, descricao, resultado, proxima_acao, data_interacao)
        VALUES (?, ?, ?, ?, ?, ?)
        """;

    private static final String UPDATE_SQL = """
        UPDATE historico_interacoes SET lead_id=?, tipo=?, descricao=?, resultado=?, proxima_acao=?
        WHERE id=?
        """;

    private static final String DELETE_SQL = "DELETE FROM historico_interacoes WHERE id=?";
    private static final String SELECT_BY_ID = "SELECT * FROM historico_interacoes WHERE id=?";
    private static final String SELECT_BY_LEAD = "SELECT * FROM historico_interacoes WHERE lead_id=? ORDER BY data_interacao DESC";
    private static final String SELECT_RECENTES = "SELECT * FROM historico_interacoes ORDER BY data_interacao DESC LIMIT ?";

    public int insert(HistoricoInteracao h) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            setParams(ps, h);
            ps.setObject(6, h.getDataInteracao() != null ? h.getDataInteracao() : LocalDateTime.now());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) { h.setId(rs.getInt(1)); return h.getId(); }
            }
        }
        throw new SQLException("Falha ao inserir interação");
    }

    public void update(HistoricoInteracao h) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {
            setParams(ps, h);
            ps.setInt(6, h.getId());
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

    public Optional<HistoricoInteracao> findById(int id) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    public List<HistoricoInteracao> findByLeadId(int leadId) throws SQLException {
        List<HistoricoInteracao> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_LEAD)) {
            ps.setInt(1, leadId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<HistoricoInteracao> findRecent(int limit) throws SQLException {
        List<HistoricoInteracao> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_RECENTES)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    private void setParams(PreparedStatement ps, HistoricoInteracao h) throws SQLException {
        ps.setInt(1, h.getLeadId());
        ps.setString(2, h.getTipo());
        ps.setString(3, h.getDescricao());
        ps.setString(4, h.getResultado());
        ps.setString(5, h.getProximaAcao());
    }

    private HistoricoInteracao mapRow(ResultSet rs) throws SQLException {
        HistoricoInteracao h = new HistoricoInteracao();
        h.setId(rs.getInt("id"));
        h.setLeadId(rs.getInt("lead_id"));
        h.setTipo(rs.getString("tipo"));
        h.setDescricao(rs.getString("descricao"));
        h.setResultado(rs.getString("resultado"));
        h.setProximaAcao(rs.getString("proxima_acao"));
        h.setDataInteracao(rs.getObject("data_interacao", LocalDateTime.class));
        return h;
    }
}