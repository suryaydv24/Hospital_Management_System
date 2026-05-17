package com.hms.dao;

import com.hms.model.Patient;
import com.hms.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO for patient CRUD operations. */
public class PatientDao {
    public List<Patient> findAll(String keyword) throws SQLException {
        List<Patient> list = new ArrayList<>();
        Integer searchId = parseSearchId(keyword);
        if (searchId != null) {
            Patient patient = findById(searchId);
            if (patient != null) list.add(patient);
            return list;
        }
        String sql = "SELECT * FROM patients WHERE (? IS NULL OR CAST(id AS CHAR) LIKE ? OR name LIKE ? OR email LIKE ? OR phone LIKE ?) ORDER BY id DESC";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            String term = keyword == null || keyword.isBlank() ? null : "%" + keyword.trim() + "%";
            ps.setString(1, term); ps.setString(2, term); ps.setString(3, term); ps.setString(4, term); ps.setString(5, term);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }
    public List<Patient> findByUserId(int userId) throws SQLException {
        List<Patient> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("SELECT * FROM patients WHERE user_id=? ORDER BY id DESC")) {
            ps.setInt(1, userId); try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }
    public List<Patient> findByUserId(int userId, String keyword) throws SQLException {
        List<Patient> list = new ArrayList<>();
        Integer searchId = parseSearchId(keyword);
        if (searchId != null) {
            Patient patient = findById(searchId);
            if (patient != null && belongsToUser(searchId, userId)) list.add(patient);
            return list;
        }
        String sql = "SELECT * FROM patients WHERE user_id=? AND (? IS NULL OR CAST(id AS CHAR) LIKE ? OR name LIKE ? OR email LIKE ? OR phone LIKE ?) ORDER BY id DESC";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            String term = keyword == null || keyword.isBlank() ? null : "%" + keyword.trim() + "%";
            ps.setInt(1, userId); ps.setString(2, term); ps.setString(3, term); ps.setString(4, term); ps.setString(5, term); ps.setString(6, term);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }
    public Patient findById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("SELECT * FROM patients WHERE id=?")) {
            ps.setInt(1, id); try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }
    public boolean belongsToUser(int patientId, int userId) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM patients WHERE id=? AND user_id=?")) {
            ps.setInt(1, patientId); ps.setInt(2, userId); try (ResultSet rs = ps.executeQuery()) { return rs.next() && rs.getInt(1) > 0; }
        }
    }
    public void create(Patient p) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("INSERT INTO patients(user_id,name,gender,dob,blood_group,phone,email,address,medical_history) VALUES(?,?,?,?,?,?,?,?,?)")) {
            fill(ps, p); ps.executeUpdate();
        }
    }
    public void update(Patient p) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("UPDATE patients SET user_id=?,name=?,gender=?,dob=?,blood_group=?,phone=?,email=?,address=?,medical_history=? WHERE id=?")) {
            fill(ps, p); ps.setInt(10, p.getId()); ps.executeUpdate();
        }
    }
    public void delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("DELETE FROM patients WHERE id=?")) { ps.setInt(1, id); ps.executeUpdate(); }
    }
    private void fill(PreparedStatement ps, Patient p) throws SQLException {
        if (p.getUserId() == null) ps.setNull(1, Types.INTEGER); else ps.setInt(1, p.getUserId());
        ps.setString(2, p.getName()); ps.setString(3, p.getGender());
        if (p.getDob() == null) ps.setNull(4, Types.DATE); else ps.setDate(4, Date.valueOf(p.getDob()));
        ps.setString(5, p.getBloodGroup()); ps.setString(6, p.getPhone()); ps.setString(7, p.getEmail()); ps.setString(8, p.getAddress()); ps.setString(9, p.getMedicalHistory());
    }
    private Patient map(ResultSet rs) throws SQLException {
        Patient p = new Patient(); p.setId(rs.getInt("id")); int userId = rs.getInt("user_id"); p.setUserId(rs.wasNull() ? null : userId); p.setName(rs.getString("name")); p.setGender(rs.getString("gender")); Date dob = rs.getDate("dob"); p.setDob(dob == null ? null : dob.toLocalDate()); p.setBloodGroup(rs.getString("blood_group")); p.setPhone(rs.getString("phone")); p.setEmail(rs.getString("email")); p.setAddress(rs.getString("address")); p.setMedicalHistory(rs.getString("medical_history")); return p;
    }

    private Integer parseSearchId(String keyword) {
        if (keyword == null || !keyword.trim().matches("\\d+")) return null;
        try { return Integer.parseInt(keyword.trim()); } catch (NumberFormatException e) { return null; }
    }
}
