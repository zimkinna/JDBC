package com.dogwalk.dao;

import com.dogwalk.db.ConnectionManager;
import com.dogwalk.model.Application;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ApplicationDao {

    public List<Application> findAll() throws SQLException {
        String sql = "SELECT record_number, registration_number, id_walker, application_date, application_time, duration_minutes, cost " +
                "FROM applications ORDER BY application_date, application_time";
        List<Application> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public Optional<Application> findByRecordNumber(int recordNumber) throws SQLException {
        String sql = "SELECT record_number, registration_number, id_walker, application_date, application_time, duration_minutes, cost " +
                "FROM applications WHERE record_number = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recordNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public List<Application> findByDog(int registrationNumber) throws SQLException {
        String sql = "SELECT record_number, registration_number, id_walker, application_date, application_time, duration_minutes, cost " +
                "FROM applications WHERE registration_number = ? ORDER BY application_date DESC";
        List<Application> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, registrationNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<Application> findByWalker(int walkerId) throws SQLException {
        String sql = "SELECT record_number, registration_number, id_walker, application_date, application_time, duration_minutes, cost " +
                "FROM applications WHERE id_walker = ? ORDER BY application_date, application_time";
        List<Application> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, walkerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<Application> findByDate(LocalDate date) throws SQLException {
        String sql = "SELECT record_number, registration_number, id_walker, application_date, application_time, duration_minutes, cost " +
                "FROM applications WHERE application_date = ? ORDER BY application_time";
        List<Application> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<Application> findByCostGreaterThan(BigDecimal minCost) throws SQLException {
        String sql = "SELECT record_number, registration_number, id_walker, application_date, application_time, duration_minutes, cost " +
                "FROM applications WHERE cost > ? ORDER BY cost DESC";
        List<Application> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, minCost);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public int insert(Application application) throws SQLException {
        String sql = "INSERT INTO applications (registration_number, id_walker, application_date, application_time, " +
                "duration_minutes, cost) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, application.getDogRegistrationNumber());
            ps.setInt(2, application.getWalkerId());
            ps.setDate(3, Date.valueOf(application.getApplicationDate()));
            ps.setTime(4, Time.valueOf(application.getApplicationTime()));
            ps.setInt(5, application.getDurationMinutes());
            ps.setBigDecimal(6, application.getCost());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    application.setRecordNumber(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить ключ");
        }
    }

    public boolean update(Application application) throws SQLException {
        String sql = "UPDATE applications SET registration_number = ?, id_walker = ?, application_date = ?, " +
                "application_time = ?, duration_minutes = ?, cost = ? WHERE record_number = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, application.getDogRegistrationNumber());
            ps.setInt(2, application.getWalkerId());
            ps.setDate(3, Date.valueOf(application.getApplicationDate()));
            ps.setTime(4, Time.valueOf(application.getApplicationTime()));
            ps.setInt(5, application.getDurationMinutes());
            ps.setBigDecimal(6, application.getCost());
            ps.setInt(7, application.getRecordNumber());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int recordNumber) throws SQLException {
        String sql = "DELETE FROM applications WHERE record_number = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recordNumber);
            return ps.executeUpdate() > 0;
        }
    }

    public int deleteByCostLessThan(BigDecimal maxCost) throws SQLException {
        String sql = "DELETE FROM applications WHERE cost < ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, maxCost);
            return ps.executeUpdate();
        }
    }

    public int createApplicationWithCheck(int dogRegNumber, int walkerId, LocalDate date,
                                          LocalTime time, int duration, BigDecimal cost) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM applications WHERE id_walker = ? AND application_date = ? " +
                "AND (application_time, application_time + (duration_minutes || ' minutes')::INTERVAL) OVERLAPS (?, ?::TIME + (? || ' minutes')::INTERVAL)";
        String insertSql = "INSERT INTO applications (registration_number, id_walker, application_date, application_time, " +
                "duration_minutes, cost) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                    ps.setInt(1, walkerId);
                    ps.setDate(2, Date.valueOf(date));
                    ps.setTime(3, Time.valueOf(time));
                    ps.setTime(4, Time.valueOf(time));
                    ps.setInt(5, duration);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) > 0) {
                            conn.rollback();
                            throw new SQLException("Выгульщик #" + walkerId + " уже занят в это время");
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, dogRegNumber);
                    ps.setInt(2, walkerId);
                    ps.setDate(3, Date.valueOf(date));
                    ps.setTime(4, Time.valueOf(time));
                    ps.setInt(5, duration);
                    ps.setBigDecimal(6, cost);
                    ps.executeUpdate();
                    conn.commit();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) return keys.getInt(1);
                    }
                    throw new SQLException("Не удалось получить ключ заявки");
                }
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private Application mapRow(ResultSet rs) throws SQLException {
        return new Application(
                rs.getInt("record_number"),
                rs.getInt("registration_number"),
                rs.getInt("id_walker"),
                rs.getDate("application_date").toLocalDate(),
                rs.getTime("application_time").toLocalTime(),
                rs.getInt("duration_minutes"),
                rs.getBigDecimal("cost")
        );
    }
}