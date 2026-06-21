package com.dogwalk.dao;

import com.dogwalk.db.ConnectionManager;
import com.dogwalk.model.Walker;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class WalkerDao {

    public List<Walker> findAll() throws SQLException {
        String sql = "SELECT id_walker, work_experience, rate, free_hours FROM walkers ORDER BY id_walker";
        List<Walker> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public Optional<Walker> findById(int id) throws SQLException {
        String sql = "SELECT id_walker, work_experience, rate, free_hours FROM walkers WHERE id_walker = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public List<Walker> findAvailable(String dayOfWeek) throws SQLException {
        String sql = "SELECT id_walker, work_experience, rate, free_hours FROM walkers " +
                "WHERE free_hours LIKE ? ORDER BY rate";
        List<Walker> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + dayOfWeek + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public int insert(Walker walker) throws SQLException {
        String sql = "INSERT INTO walkers (work_experience, rate, free_hours) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, walker.getWorkExperience());
            ps.setBigDecimal(2, walker.getRate());
            ps.setString(3, walker.getFreeHours());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    walker.setId(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить ключ");
        }
    }

    public boolean update(Walker walker) throws SQLException {
        String sql = "UPDATE walkers SET work_experience = ?, rate = ?, free_hours = ? WHERE id_walker = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, walker.getWorkExperience());
            ps.setBigDecimal(2, walker.getRate());
            ps.setString(3, walker.getFreeHours());
            ps.setInt(4, walker.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateRate(int id, BigDecimal newRate) throws SQLException {
        String sql = "UPDATE walkers SET rate = ? WHERE id_walker = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, newRate);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM walkers WHERE id_walker = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Walker mapRow(ResultSet rs) throws SQLException {
        return new Walker(
                rs.getInt("id_walker"),
                rs.getString("work_experience"),
                rs.getBigDecimal("rate"),
                rs.getString("free_hours")
        );
    }
}