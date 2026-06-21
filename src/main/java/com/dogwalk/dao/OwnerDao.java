package com.dogwalk.dao;

import com.dogwalk.db.ConnectionManager;
import com.dogwalk.model.Owner;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OwnerDao {

    public List<Owner> findAll() throws SQLException {
        String sql = "SELECT mail, surname, name, patronymic, phone_number FROM owners ORDER BY surname, name";
        List<Owner> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public Optional<Owner> findByMail(String mail) throws SQLException {
        String sql = "SELECT mail, surname, name, patronymic, phone_number FROM owners WHERE mail = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mail);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public void insert(Owner owner) throws SQLException {
        String sql = "INSERT INTO owners (mail, surname, name, patronymic, phone_number) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, owner.getMail());
            ps.setString(2, owner.getSurname());
            ps.setString(3, owner.getName());
            ps.setString(4, owner.getPatronymic());
            ps.setString(5, owner.getPhoneNumber());
            ps.executeUpdate();
        }
    }

    public boolean update(Owner owner) throws SQLException {
        String sql = "UPDATE owners SET surname = ?, name = ?, patronymic = ?, phone_number = ? WHERE mail = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, owner.getSurname());
            ps.setString(2, owner.getName());
            ps.setString(3, owner.getPatronymic());
            ps.setString(4, owner.getPhoneNumber());
            ps.setString(5, owner.getMail());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String mail) throws SQLException {
        String sql = "DELETE FROM owners WHERE mail = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mail);
            return ps.executeUpdate() > 0;
        }
    }

    private Owner mapRow(ResultSet rs) throws SQLException {
        return new Owner(
                rs.getString("mail"),
                rs.getString("surname"),
                rs.getString("name"),
                rs.getString("patronymic"),
                rs.getString("phone_number")
        );
    }
}