package com.hms.dao;

import com.hms.model.Doctor;
import com.hms.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO for doctor CRUD operations. */
public class DoctorDao {
    public List<Doctor> findAll(String keyword) throws SQLException {
        List<Doctor> list = new ArrayList<>();
        Integer searchId = parseSearchId(keyword);
        if (searchId != null) {
            Doctor doctor = findById(searchId);
            if (doctor != null) list.add(doctor);
            return list;
        }
        String sql = "SELECT d.*, dep.name department_name FROM doctors d JOIN departments dep ON dep.id=d.department_id WHERE (? IS NULL OR CAST(d.id AS CHAR) LIKE ? OR CAST(dep.id AS CHAR) LIKE ? OR d.name LIKE ? OR d.specialization LIKE ? OR d.email LIKE ? OR d.phone LIKE ? OR dep.name LIKE ?) ORDER BY d.name";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            String term = keyword == null || keyword.isBlank() ? null : "%" + keyword.trim() + "%";
            ps.setString(1, term); ps.setString(2, term); ps.setString(3, term); ps.setString(4, term); ps.setString(5, term); ps.setString(6, term); ps.setString(7, term); ps.setString(8, term);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }
    public Doctor findById(int id) throws SQLException {
        String sql = "SELECT d.*, dep.name department_name FROM doctors d JOIN departments dep ON dep.id=d.department_id WHERE d.id=?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id); try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }
    public void create(Doctor d) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("INSERT INTO doctors(department_id,name,specialization,email,phone,active) VALUES(?,?,?,?,?,?)")) {
            fill(ps, d); ps.executeUpdate();
        }
    }
    public void update(Doctor d) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("UPDATE doctors SET department_id=?,name=?,specialization=?,email=?,phone=?,active=? WHERE id=?")) {
            fill(ps, d); ps.setInt(7, d.getId()); ps.executeUpdate();
        }
    }
    public void delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("DELETE FROM doctors WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }
    private void fill(PreparedStatement ps, Doctor d) throws SQLException {
        ps.setInt(1, d.getDepartmentId()); ps.setString(2, d.getName()); ps.setString(3, d.getSpecialization()); ps.setString(4, d.getEmail()); ps.setString(5, d.getPhone()); ps.setBoolean(6, d.isActive());
    }
    private Doctor map(ResultSet rs) throws SQLException {
        Doctor d = new Doctor(); d.setId(rs.getInt("id")); d.setDepartmentId(rs.getInt("department_id")); d.setDepartmentName(rs.getString("department_name")); d.setName(rs.getString("name")); d.setSpecialization(rs.getString("specialization")); d.setEmail(rs.getString("email")); d.setPhone(rs.getString("phone")); d.setActive(rs.getBoolean("active")); return d;
    }

    private Integer parseSearchId(String keyword) {
        if (keyword == null || !keyword.trim().matches("\\d+")) return null;
        try { return Integer.parseInt(keyword.trim()); } catch (NumberFormatException e) { return null; }
    }
}
