package com.hms.dao;

import com.hms.model.Role;
import com.hms.model.User;
import com.hms.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** DAO for users and staff accounts. */
public class UserDao {
    public Optional<User> findByEmail(String email) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE email=? AND active=TRUE")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public User findById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<User> findAll(String keyword, Role role) throws SQLException {
        List<User> users = new ArrayList<>();
        Integer searchId = parseSearchId(keyword);
        if (searchId != null) {
            User user = findById(searchId);
            if (user != null && (role == null || user.getRole() == role)) users.add(user);
            return users;
        }
        String sql = "SELECT * FROM users WHERE (? IS NULL OR CAST(id AS CHAR) LIKE ? OR name LIKE ? OR email LIKE ? OR phone LIKE ?) AND (? IS NULL OR role=?) ORDER BY created_at DESC";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            String term = keyword == null || keyword.isBlank() ? null : "%" + keyword.trim() + "%";
            ps.setString(1, term); ps.setString(2, term); ps.setString(3, term); ps.setString(4, term); ps.setString(5, term);
            ps.setString(6, role == null ? null : role.name()); ps.setString(7, role == null ? null : role.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) users.add(map(rs));
            }
        }
        return users;
    }

    public void create(User user) throws SQLException {
        String sql = "INSERT INTO users(name,email,password_hash,role,phone,address,active) VALUES(?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            fillCreate(ps, user);
            ps.executeUpdate();
        }
    }

    public void update(User user, boolean updatePassword) throws SQLException {
        String sql = updatePassword
                ? "UPDATE users SET name=?,email=?,password_hash=?,role=?,phone=?,address=?,active=? WHERE id=?"
                : "UPDATE users SET name=?,email=?,role=?,phone=?,address=?,active=? WHERE id=?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            int i = 3;
            if (updatePassword) ps.setString(i++, user.getPasswordHash());
            ps.setString(i++, user.getRole().name());
            ps.setString(i++, user.getPhone());
            ps.setString(i++, user.getAddress());
            ps.setBoolean(i++, user.isActive());
            ps.setInt(i, user.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("DELETE FROM users WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Updates only the password hash for password reset flow. */
    public void updatePassword(int userId, String passwordHash) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE users SET password_hash=? WHERE id=? AND active=TRUE")) {
            ps.setString(1, passwordHash);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    private void fillCreate(PreparedStatement ps, User user) throws SQLException {
        ps.setString(1, user.getName());
        ps.setString(2, user.getEmail());
        ps.setString(3, user.getPasswordHash());
        ps.setString(4, user.getRole().name());
        ps.setString(5, user.getPhone());
        ps.setString(6, user.getAddress());
        ps.setBoolean(7, user.isActive());
    }

    private User map(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(Role.valueOf(rs.getString("role")));
        user.setPhone(rs.getString("phone"));
        user.setAddress(rs.getString("address"));
        user.setActive(rs.getBoolean("active"));
        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return user;
    }

    private Integer parseSearchId(String keyword) {
        if (keyword == null || !keyword.trim().matches("\\d+")) return null;
        try { return Integer.parseInt(keyword.trim()); } catch (NumberFormatException e) { return null; }
    }
}
