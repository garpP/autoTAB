package com.cryocybern.autotab.dao;

import com.cryocybern.autotab.db.DatabaseManager;
import com.cryocybern.autotab.model.Despesa;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object para Despesas
 */
public class DespesaDAO {

    private static final Logger log = LoggerFactory.getLogger(DespesaDAO.class);

    private static final String INSERT_SQL = """
        INSERT INTO despesas (categoria, descricao, valor, data_despesa, recorrente, observacoes)
        VALUES (?, ?, ?, ?, ?, ?)
        """;

    private static final String UPDATE_SQL = """
        UPDATE despesas SET categoria=?, descricao=?, valor=?, data_despesa=?, recorrente=?, observacoes=?
        WHERE id=?
        """;

    private static final String DELETE_SQL = "DELETE FROM despesas WHERE id=?";
    private static final String SELECT_BY_ID = "SELECT * FROM despesas WHERE id=?";
    private static final String SELECT_ALL = "SELECT * FROM despesas ORDER BY data_despesa DESC";
    private static final String SELECT_BY_PERIODO = "SELECT * FROM despesas WHERE data_despesa BETWEEN ? AND ? ORDER BY data_despesa DESC";
    private static final String SUM_BY_PERIODO = "SELECT COALESCE(SUM(valor), 0) FROM despesas WHERE data_despesa BETWEEN ? AND ?";
    private static final String SUM_BY_CATEGORIA_PERIODO = "SELECT categoria, COALESCE(SUM(valor), 0) FROM despesas WHERE data_despesa BETWEEN ? AND ? GROUP BY categoria";
    private static final String SELECT_RECORRENTES = "SELECT * FROM despesas WHERE recorrente=TRUE ORDER BY data_despesa";

    public int insert(Despesa d) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            setParams(ps, d);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) { d.setId(rs.getInt(1)); return d.getId(); }
            }
        }
        throw new SQLException("Falha ao inserir despesa");
    }

    public void update(Despesa d) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {
            setParams(ps, d);
            ps.setInt(7, d.getId());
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

    public Optional<Despesa> findById(int id) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    public List<Despesa> findAll() throws SQLException {
        List<Despesa> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Despesa> findByPeriodo(LocalDate inicio, LocalDate fim) throws SQLException {
        List<Despesa> list = new ArrayList<>();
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

    public List<Despesa> findRecorrentes() throws SQLException {
        List<Despesa> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_RECORRENTES);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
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

    public java.util.Map<String, Double> sumByCategoriaPeriodo(LocalDate inicio, LocalDate fim) throws SQLException {
        java.util.Map<String, Double> map = new java.util.LinkedHashMap<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(SUM_BY_CATEGORIA_PERIODO)) {
            ps.setObject(1, inicio);
            ps.setObject(2, fim);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getString(1), rs.getDouble(2));
            }
        }
        return map;
    }

    private void setParams(PreparedStatement ps, Despesa d) throws SQLException {
        ps.setString(1, d.getCategoria());
        ps.setString(2, d.getDescricao());
        ps.setDouble(3, d.getValor());
        ps.setObject(4, d.getDataDespesa());
        ps.setBoolean(5, d.isRecorrente());
        ps.setString(6, d.getObservacoes());
    }

    private Despesa mapRow(ResultSet rs) throws SQLException {
        Despesa d = new Despesa();
        d.setId(rs.getInt("id"));
        d.setCategoria(rs.getString("categoria"));
        d.setDescricao(rs.getString("descricao"));
        d.setValor(rs.getDouble("valor"));
        d.setDataDespesa(rs.getObject("data_despesa", LocalDate.class));
        d.setRecorrente(rs.getBoolean("recorrente"));
        d.setObservacoes(rs.getString("observacoes"));
        d.setCriadoEm(rs.getObject("criado_em", LocalDateTime.class));
        return d;
    }
}