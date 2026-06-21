package com.dogwalk.dao;

import com.dogwalk.db.ConnectionManager;
import com.dogwalk.model.Dog;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DogDao {

    public List<Dog> findAll() throws SQLException {
        String sql = "SELECT registration_number, mail, title, age, characteristics_features, medical_contraindications " +
                "FROM dogs ORDER BY registration_number";
        List<Dog> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public List<Dog> findByOwner(String ownerMail) throws SQLException {
        String sql = "SELECT registration_number, mail, title, age, characteristics_features, medical_contraindications " +
                "FROM dogs WHERE mail = ? ORDER BY title";
        List<Dog> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ownerMail);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<Dog> findByBreed(String breedTitle) throws SQLException {
        String sql = "SELECT registration_number, mail, title, age, characteristics_features, medical_contraindications " +
                "FROM dogs WHERE title = ? ORDER BY age";
        List<Dog> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, breedTitle);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<Dog> findOlderThan(int age) throws SQLException {
        String sql = "SELECT registration_number, mail, title, age, characteristics_features, medical_contraindications " +
                "FROM dogs WHERE age > ? ORDER BY age DESC";
        List<Dog> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, age);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Optional<Dog> findByRegistrationNumber(int regNumber) throws SQLException {
        String sql = "SELECT registration_number, mail, title, age, characteristics_features, medical_contraindications " +
                "FROM dogs WHERE registration_number = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, regNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public int insert(Dog dog) throws SQLException {
        String sql = "INSERT INTO dogs (mail, title, age, characteristics_features, medical_contraindications) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, dog.getOwnerMail());
            ps.setString(2, dog.getBreedTitle());
            ps.setShort(3, dog.getAge());
            ps.setString(4, dog.getCharacteristicsFeatures());
            ps.setString(5, dog.getMedicalContraindications());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    dog.setRegistrationNumber(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить ключ");
        }
    }

    public boolean update(Dog dog) throws SQLException {
        String sql = "UPDATE dogs SET mail = ?, title = ?, age = ?, characteristics_features = ?, medical_contraindications = ? " +
                "WHERE registration_number = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dog.getOwnerMail());
            ps.setString(2, dog.getBreedTitle());
            ps.setShort(3, dog.getAge());
            ps.setString(4, dog.getCharacteristicsFeatures());
            ps.setString(5, dog.getMedicalContraindications());
            ps.setInt(6, dog.getRegistrationNumber());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int registrationNumber) throws SQLException {
        String sql = "DELETE FROM dogs WHERE registration_number = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, registrationNumber);
            return ps.executeUpdate() > 0;
        }
    }

    public void deleteByOwner(String ownerMail) throws SQLException {
        String sql = "DELETE FROM dogs WHERE mail = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ownerMail);
            ps.executeUpdate();
        }
    }

    private Dog mapRow(ResultSet rs) throws SQLException {
        return new Dog(
                rs.getInt("registration_number"),
                rs.getString("mail"),
                rs.getString("title"),
                rs.getString("title"),
                rs.getShort("age"),
                rs.getString("characteristics_features"),
                rs.getString("medical_contraindications")
        );
    }
}