package com.dogwalk.dao;

import com.dogwalk.db.ConnectionManager;
import com.dogwalk.model.Upload;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UploadDao {

    public List<Upload> findAll() throws SQLException {
        String sql = "SELECT upload_id, record_number, route_track, text_description, release_status " +
                "FROM uploads ORDER BY upload_id";
        List<Upload> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public Optional<Upload> findById(int uploadId) throws SQLException {
        String sql = "SELECT upload_id, record_number, route_track, text_description, release_status " +
                "FROM uploads WHERE upload_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, uploadId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public List<Upload> findByApplication(int recordNumber) throws SQLException {
        String sql = "SELECT upload_id, record_number, route_track, text_description, release_status " +
                "FROM uploads WHERE record_number = ? ORDER BY upload_id";
        List<Upload> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recordNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<Upload> findByStatus(String status) throws SQLException {
        String sql = "SELECT upload_id, record_number, route_track, text_description, release_status " +
                "FROM uploads WHERE release_status = ? ORDER BY record_number";
        List<Upload> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<Upload> findCompleted() throws SQLException {
        return findByStatus("завершено");
    }

    public int insert(Upload upload) throws SQLException {
        String sql = "INSERT INTO uploads (record_number, route_track, text_description, release_status) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, upload.getRecordNumber());
            ps.setString(2, upload.getRouteTrack());
            ps.setString(3, upload.getTextDescription());
            ps.setString(4, upload.getReleaseStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    upload.setUploadId(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить ключ");
        }
    }

    public boolean update(Upload upload) throws SQLException {
        String sql = "UPDATE uploads SET route_track = ?, text_description = ?, release_status = ? WHERE upload_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, upload.getRouteTrack());
            ps.setString(2, upload.getTextDescription());
            ps.setString(3, upload.getReleaseStatus());
            ps.setInt(4, upload.getUploadId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int uploadId, String newStatus) throws SQLException {
        String sql = "UPDATE uploads SET release_status = ? WHERE upload_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, uploadId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int uploadId) throws SQLException {
        String sql = "DELETE FROM uploads WHERE upload_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, uploadId);
            return ps.executeUpdate() > 0;
        }
    }

    public void truncate() throws SQLException {
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("TRUNCATE TABLE uploads RESTART IDENTITY");
        }
    }

    private Upload mapRow(ResultSet rs) throws SQLException {
        return new Upload(
                rs.getInt("upload_id"),
                rs.getInt("record_number"),
                rs.getString("route_track"),
                rs.getString("text_description"),
                rs.getString("release_status")
        );
    }
}