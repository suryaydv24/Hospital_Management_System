package com.hms.dao;

import com.hms.model.Department;
import com.hms.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO for department CRUD operations. */
public class DepartmentDao {
    public List<Department> findAll(String keyword) throws SQLException {
        List<Department> list = new ArrayList<>();
        Integer searchId = parseSearchId(keyword);
        if (searchId != null) {
            Department department = findById(searchId);
            if (department != null) list.add(department);
            return list;
        }
        String sql = "SELECT * FROM departments WHERE (? IS NULL OR CAST(id AS CHAR) LIKE ? OR name LIKE ? OR description LIKE ?) ORDER BY name";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            String term = keyword == null || keyword.isBlank() ? null : "%" + keyword.trim() + "%";
            ps.setString(1, term); ps.setString(2, term); ps.setString(3, term); ps.setString(4, term);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }
    public Department findById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("SELECT * FROM departments WHERE id=?")) {
            ps.setInt(1, id); try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }
    public void create(Department d) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("INSERT INTO departments(name,description) VALUES(?,?)")) {
            ps.setString(1, d.getName()); ps.setString(2, d.getDescription()); ps.executeUpdate();
        }
    }
    public void update(Department d) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("UPDATE departments SET name=?,description=? WHERE id=?")) {
            ps.setString(1, d.getName()); ps.setString(2, d.getDescription()); ps.setInt(3, d.getId()); ps.executeUpdate();
        }
    }
    public void delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("DELETE FROM departments WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }
    private Department map(ResultSet rs) throws SQLException {
        Department d = new Department(); d.setId(rs.getInt("id")); d.setName(rs.getString("name")); d.setDescription(rs.getString("description")); return d;
    }

    private Integer parseSearchId(String keyword) {
        if (keyword == null || !keyword.trim().matches("\\d+")) return null;
        try { return Integer.parseInt(keyword.trim()); } catch (NumberFormatException e) { return null; }
    }
}
