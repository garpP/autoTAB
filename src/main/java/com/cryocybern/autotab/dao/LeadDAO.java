package com.cryocybern.autotab.dao;

import com.cryocybern.autotab.db.DatabaseManager;
import com.cryocybern.autotab.model.Lead;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object para Leads
 */
public class LeadDAO {

    private static final Logger log = LoggerFactory.getLogger(LeadDAO.class);

    private static final String INSERT_SQL = """
        INSERT INTO leads (status, nome_negocio, niche, contato_nome, telefone, email,
                           instagram, endereco, cidade, fonte, primeiro_contato, ultimo_followup,
                           proximo_passo, valor_estimado, observacoes)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

    private static final String UPDATE_SQL = """
        UPDATE leads SET status=?, nome_negocio=?, niche=?, contato_nome=?, telefone=?,
                         email=?, instagram=?, endereco=?, cidade=?, fonte=?,
                         primeiro_contato=?, ultimo_followup=?, proximo_passo=?,
                         valor_estimado=?, observacoes=?, atualizado_em=CURRENT_TIMESTAMP
        WHERE id=?
        """;

    private static final String DELETE_SQL = "DELETE FROM leads WHERE id=?";
    private static final String SELECT_BY_ID = "SELECT * FROM leads WHERE id=?";
    private static final String SELECT_ALL = "SELECT * FROM leads ORDER BY criado_em DESC";
    private static final String SELECT_BY_STATUS = "SELECT * FROM leads WHERE status=? ORDER BY criado_em DESC";
    private static final String COUNT_BY_STATUS = "SELECT status, COUNT(*) as qtd FROM leads GROUP BY status";

    public int insert(Lead lead) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            setLeadParams(ps, lead);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    lead.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Falha ao inserir lead");
    }

    public void update(Lead lead) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {

            setLeadParams(ps, lead);
            ps.setInt(16, lead.getId());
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

    public Optional<Lead> findById(int id) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Lead> findAll() throws SQLException {
        List<Lead> leads = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                leads.add(mapRow(rs));
            }
        }
        return leads;
    }

    public List<Lead> findByStatus(String status) throws SQLException {
        List<Lead> leads = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_STATUS)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    leads.add(mapRow(rs));
                }
            }
        }
        return leads;
    }

    public List<Lead> search(String termo) throws SQLException {
        List<Lead> leads = new ArrayList<>();
        String sql = """
            SELECT * FROM leads
            WHERE nome_negocio LIKE ? OR contato_nome LIKE ? OR telefone LIKE ?
               OR email LIKE ? OR instagram LIKE ? OR cidade LIKE ?
               OR observacoes LIKE ?
            ORDER BY criado_em DESC
            """;
        String like = "%" + termo + "%";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 7; i++) ps.setString(i, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    leads.add(mapRow(rs));
                }
            }
        }
        return leads;
    }

    public java.util.Map<String, Integer> countByStatus() throws SQLException {
        java.util.Map<String, Integer> map = new java.util.HashMap<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_BY_STATUS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("status"), rs.getInt("qtd"));
            }
        }
        return map;
    }

    private void setLeadParams(PreparedStatement ps, Lead lead) throws SQLException {
        ps.setString(1, lead.getStatus());
        ps.setString(2, lead.getNomeNegocio());
        ps.setString(3, lead.getNiche());
        ps.setString(4, lead.getContatoNome());
        ps.setString(5, lead.getTelefone());
        ps.setString(6, lead.getEmail());
        ps.setString(7, lead.getInstagram());
        ps.setString(8, lead.getEndereco());
        ps.setString(9, lead.getCidade());
        ps.setString(10, lead.getFonte());
        ps.setObject(11, lead.getPrimeiroContato());
        ps.setObject(12, lead.getUltimoFollowup());
        ps.setString(13, lead.getProximoPasso());
        ps.setDouble(14, lead.getValorEstimado());
        ps.setString(15, lead.getObservacoes());
    }

    private Lead mapRow(ResultSet rs) throws SQLException {
        Lead lead = new Lead();
        lead.setId(rs.getInt("id"));
        lead.setStatus(rs.getString("status"));
        lead.setNomeNegocio(rs.getString("nome_negocio"));
        lead.setNiche(rs.getString("niche"));
        lead.setContatoNome(rs.getString("contato_nome"));
        lead.setTelefone(rs.getString("telefone"));
        lead.setEmail(rs.getString("email"));
        lead.setInstagram(rs.getString("instagram"));
        lead.setEndereco(rs.getString("endereco"));
        lead.setCidade(rs.getString("cidade"));
        lead.setFonte(rs.getString("fonte"));
        lead.setPrimeiroContato(rs.getObject("primeiro_contato", LocalDate.class));
        lead.setUltimoFollowup(rs.getObject("ultimo_followup", LocalDate.class));
        lead.setProximoPasso(rs.getString("proximo_passo"));
        lead.setValorEstimado(rs.getDouble("valor_estimado"));
        lead.setObservacoes(rs.getString("observacoes"));
        lead.setCriadoEm(rs.getObject("criado_em", LocalDateTime.class));
        lead.setAtualizadoEm(rs.getObject("atualizado_em", LocalDateTime.class));
        return lead;
    }
}