package com.dogwalk.dao;

import com.dogwalk.db.ConnectionManager;
import com.dogwalk.model.Breed;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BreedDao {

    public List<Breed> findAll() throws SQLException {
        String sql = "SELECT title, size, wool_length FROM breeds ORDER BY title";
        List<Breed> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public Optional<Breed> findByTitle(String title) throws SQLException {
        String sql = "SELECT title, size, wool_length FROM breeds WHERE title = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public List<Breed> findBySize(String size) throws SQLException {
        String sql = "SELECT title, size, wool_length FROM breeds WHERE size = ? ORDER BY title";
        List<Breed> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, size);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public void insert(Breed breed) throws SQLException {
        String sql = "INSERT INTO breeds (title, size, wool_length) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, breed.getTitle());
            ps.setString(2, breed.getSize());
            ps.setString(3, breed.getWoolLength());
            ps.executeUpdate();
        }
    }

    public boolean update(Breed breed) throws SQLException {
        String sql = "UPDATE breeds SET size = ?, wool_length = ? WHERE title = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, breed.getSize());
            ps.setString(2, breed.getWoolLength());
            ps.setString(3, breed.getTitle());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String title) throws SQLException {
        String sql = "DELETE FROM breeds WHERE title = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            return ps.executeUpdate() > 0;
        }
    }

    private Breed mapRow(ResultSet rs) throws SQLException {
        return new Breed(
                rs.getString("title"),
                rs.getString("size"),
                rs.getString("wool_length")
        );
    }
}