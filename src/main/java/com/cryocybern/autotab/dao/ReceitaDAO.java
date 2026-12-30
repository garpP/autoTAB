package com.cryocybern.autotab.dao;

import com.cryocybern.autotab.db.DatabaseManager;
import com.cryocybern.autotab.model.Receita;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object para Receitas
 */
public class ReceitaDAO {

    private static final Logger log = LoggerFactory.getLogger(ReceitaDAO.class);

    private static final String INSERT_SQL = """
        INSERT INTO receitas (projeto_id, tipo, descricao, valor, data_recebimento, observacoes)
        VALUES (?, ?, ?, ?, ?, ?)
        """;

    private static final String UPDATE_SQL = """
        UPDATE receitas SET projeto_id=?, tipo=?, descricao=?, valor=?, data_recebimento=?, observacoes=?
        WHERE id=?
        """;

    private static final String DELETE_SQL = "DELETE FROM receitas WHERE id=?";
    private static final String SELECT_BY_ID = "SELECT * FROM receitas WHERE id=?";
    private static final String SELECT_ALL = "SELECT * FROM receitas ORDER BY data_recebimento DESC";
    private static final String SELECT_BY_PROJETO = "SELECT * FROM receitas WHERE projeto_id=? ORDER BY data_recebimento DESC";
    private static final String SELECT_BY_PERIODO = "SELECT * FROM receitas WHERE data_recebimento BETWEEN ? AND ? ORDER BY data_recebimento DESC";
    private static final String SUM_BY_PERIODO = "SELECT COALESCE(SUM(valor), 0) FROM receitas WHERE data_recebimento BETWEEN ? AND ?";
    private static final String SUM_BY_TIPO_PERIODO = "SELECT tipo, COALESCE(SUM(valor), 0) FROM receitas WHERE data_recebimento BETWEEN ? AND ? GROUP BY tipo";

    public int insert(Receita r) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            setParams(ps, r);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) { r.setId(rs.getInt(1)); return r.getId(); }
            }
        }
        throw new SQLException("Falha ao inserir receita");
    }

    public void update(Receita r) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {
            setParams(ps, r);
            ps.setInt(7, r.getId());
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

    public Optional<Receita> findById(int id) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    public List<Receita> findAll() throws SQLException {
        List<Receita> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Receita> findByProjetoId(int projetoId) throws SQLException {
        List<Receita> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_PROJETO)) {
            ps.setInt(1, projetoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Receita> findByPeriodo(LocalDate inicio, LocalDate fim) throws SQLException {
        List<Receita> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_PERIODO)) {
            ps.setObject(1, inicio);
            ps.setObject(2, fim);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public double sumByPeriodo(LocalDate inicio, LocalDate fim) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SUM_BY_PERIODO)) {
            ps.setObject(1, inicio);
            ps.setObject(2, fim);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        }
        return 0;
    }

    public java.util.Map<String, Double> sumByTipoPeriodo(LocalDate inicio, LocalDate fim) throws SQLException {
        java.util.Map<String, Double> map = new java.util.LinkedHashMap<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SUM_BY_TIPO_PERIODO)) {
            ps.setObject(1, inicio);
            ps.setObject(2, fim);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getString(1), rs.getDouble(2));
            }
        }
        return map;
    }

    private void setParams(PreparedStatement ps, Receita r) throws SQLException {
        ps.setObject(1, r.getProjetoId() > 0 ? r.getProjetoId() : null);
        ps.setString(2, r.getTipo());
        ps.setString(3, r.getDescricao());
        ps.setDouble(4, r.getValor());
        ps.setObject(5, r.getDataRecebimento());
        ps.setString(6, r.getObservacoes());
    }

    private Receita mapRow(ResultSet rs) throws SQLException {
        Receita r = new Receita();
        r.setId(rs.getInt("id"));
        r.setProjetoId(rs.getInt("projeto_id"));
        r.setTipo(rs.getString("tipo"));
        r.setDescricao(rs.getString("descricao"));
        r.setValor(rs.getDouble("valor"));
        r.setDataRecebimento(rs.getObject("data_recebimento", LocalDate.class));
        r.setObservacoes(rs.getString("observacoes"));
        r.setCriadoEm(rs.getObject("criado_em", LocalDateTime.class));
        return r;
    }
}