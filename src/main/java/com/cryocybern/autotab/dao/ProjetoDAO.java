package com.cryocybern.autotab.dao;

import com.cryocybern.autotab.db.DatabaseManager;
import com.cryocybern.autotab.model.Projeto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object para Projetos
 */
public class ProjetoDAO {

    private static final Logger log = LoggerFactory.getLogger(ProjetoDAO.class);

    private static final String INSERT_SQL = """
        INSERT INTO projetos (lead_id, pacote, valor_venda, valor_entrada, valor_entrega,
                              manutencao_mensal, data_fechamento, data_entrega_prevista,
                              data_entrega_real, entrada_recebida, entrega_recebida,
                              depoimento_coletado, indicacao_gerada, status, observacoes)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

    private static final String UPDATE_SQL = """
        UPDATE projetos SET lead_id=?, pacote=?, valor_venda=?, valor_entrada=?, valor_entrega=?,
                            manutencao_mensal=?, data_fechamento=?, data_entrega_prevista=?,
                            data_entrega_real=?, entrada_recebida=?, entrega_recebida=?,
                            depoimento_coletado=?, indicacao_gerada=?, status=?, observacoes=?,
                            atualizado_em=CURRENT_TIMESTAMP
        WHERE id=?
        """;

    private static final String DELETE_SQL = "DELETE FROM projetos WHERE id=?";
    private static final String SELECT_BY_ID = "SELECT * FROM projetos WHERE id=?";
    private static final String SELECT_ALL = "SELECT * FROM projetos ORDER BY criado_em DESC";
    private static final String SELECT_BY_LEAD = "SELECT * FROM projetos WHERE lead_id=? ORDER BY criado_em DESC";
    private static final String SELECT_BY_STATUS = "SELECT * FROM projetos WHERE status=? ORDER BY criado_em DESC";

    public int insert(Projeto projeto) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            setProjetoParams(ps, projeto);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    projeto.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Falha ao inserir projeto");
    }

    public void update(Projeto projeto) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {

            setProjetoParams(ps, projeto);
            ps.setInt(16, projeto.getId());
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

    public Optional<Projeto> findById(int id) throws SQLException {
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

    public List<Projeto> findAll() throws SQLException {
        List<Projeto> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Projeto> findByLeadId(int leadId) throws SQLException {
        List<Projeto> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_LEAD)) {
            ps.setInt(1, leadId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Projeto> findByStatus(String status) throws SQLException {
        List<Projeto> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_STATUS)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private void setProjetoParams(PreparedStatement ps, Projeto p) throws SQLException {
        ps.setInt(1, p.getLeadId());
        ps.setString(2, p.getPacote());
        ps.setDouble(3, p.getValorVenda());
        ps.setDouble(4, p.getValorEntrada());
        ps.setDouble(5, p.getValorEntrega());
        ps.setDouble(6, p.getManutencaoMensal());
        ps.setObject(7, p.getDataFechamento());
        ps.setObject(8, p.getDataEntregaPrevista());
        ps.setObject(9, p.getDataEntregaReal());
        ps.setBoolean(10, p.isEntradaRecebida());
        ps.setBoolean(11, p.isEntregaRecebida());
        ps.setBoolean(12, p.isDepoimentoColetado());
        ps.setBoolean(13, p.isIndicacaoGerada());
        ps.setString(14, p.getStatus());
        ps.setString(15, p.getObservacoes());
    }

    private Projeto mapRow(ResultSet rs) throws SQLException {
        Projeto p = new Projeto();
        p.setId(rs.getInt("id"));
        p.setLeadId(rs.getInt("lead_id"));
        p.setPacote(rs.getString("pacote"));
        p.setValorVenda(rs.getDouble("valor_venda"));
        p.setValorEntrada(rs.getDouble("valor_entrada"));
        p.setValorEntrega(rs.getDouble("valor_entrega"));
        p.setManutencaoMensal(rs.getDouble("manutencao_mensal"));
        p.setDataFechamento(rs.getObject("data_fechamento", LocalDate.class));
        p.setDataEntregaPrevista(rs.getObject("data_entrega_prevista", LocalDate.class));
        p.setDataEntregaReal(rs.getObject("data_entrega_real", LocalDate.class));
        p.setEntradaRecebida(rs.getBoolean("entrada_recebida"));
        p.setEntregaRecebida(rs.getBoolean("entrega_recebida"));
        p.setDepoimentoColetado(rs.getBoolean("depoimento_coletado"));
        p.setIndicacaoGerada(rs.getBoolean("indicacao_gerada"));
        p.setStatus(rs.getString("status"));
        p.setObservacoes(rs.getString("observacoes"));
        p.setCriadoEm(rs.getObject("criado_em", LocalDateTime.class));
        p.setAtualizadoEm(rs.getObject("atualizado_em", LocalDateTime.class));
        return p;
    }
}