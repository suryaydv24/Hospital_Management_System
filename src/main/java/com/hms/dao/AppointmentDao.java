package com.hms.dao;

import com.hms.model.Appointment;
import com.hms.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO for appointment CRUD and status updates. */
public class AppointmentDao {
    private String baseSql() { return "SELECT a.*, p.name patient_name, d.name doctor_name FROM appointments a JOIN patients p ON p.id=a.patient_id JOIN doctors d ON d.id=a.doctor_id"; }
    public List<Appointment> findAll(String keyword) throws SQLException {
        List<Appointment> list = new ArrayList<>();
        Integer searchId = parseSearchId(keyword);
        if (searchId != null) {
            Appointment appointment = findById(searchId);
            if (appointment != null) list.add(appointment);
            return list;
        }
        String sql = baseSql() + " WHERE (? IS NULL OR CAST(a.id AS CHAR) LIKE ? OR CAST(p.id AS CHAR) LIKE ? OR CAST(d.id AS CHAR) LIKE ? OR p.name LIKE ? OR d.name LIKE ? OR a.status LIKE ?) ORDER BY a.appointment_time DESC";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            String term = keyword == null || keyword.isBlank() ? null : "%" + keyword.trim() + "%";
            ps.setString(1, term); ps.setString(2, term); ps.setString(3, term); ps.setString(4, term); ps.setString(5, term); ps.setString(6, term); ps.setString(7, term);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }
    public List<Appointment> findByUser(int userId) throws SQLException {
        List<Appointment> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(baseSql() + " WHERE p.user_id=? ORDER BY a.appointment_time DESC")) {
            ps.setInt(1, userId); try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }
    public List<Appointment> findByUser(int userId, String keyword) throws SQLException {
        List<Appointment> list = new ArrayList<>();
        Integer searchId = parseSearchId(keyword);
        if (searchId != null) {
            Appointment appointment = findById(searchId);
            if (appointment != null && belongsToUser(appointment.getPatientId(), userId)) list.add(appointment);
            return list;
        }
        String sql = baseSql() + " WHERE p.user_id=? AND (? IS NULL OR CAST(a.id AS CHAR) LIKE ? OR CAST(p.id AS CHAR) LIKE ? OR CAST(d.id AS CHAR) LIKE ? OR p.name LIKE ? OR d.name LIKE ? OR a.status LIKE ?) ORDER BY a.appointment_time DESC";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            String term = keyword == null || keyword.isBlank() ? null : "%" + keyword.trim() + "%";
            ps.setInt(1, userId); ps.setString(2, term); ps.setString(3, term); ps.setString(4, term); ps.setString(5, term); ps.setString(6, term); ps.setString(7, term); ps.setString(8, term);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }
    public List<Appointment> findByPatient(int patientId) throws SQLException {
        List<Appointment> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(baseSql() + " WHERE a.patient_id=? ORDER BY a.appointment_time DESC")) {
            ps.setInt(1, patientId); try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }
    public Appointment findById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(baseSql() + " WHERE a.id=?")) {
            ps.setInt(1, id); try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }
    public void create(Appointment a) throws SQLException { try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("INSERT INTO appointments(patient_id,doctor_id,appointment_time,reason,status,notes) VALUES(?,?,?,?,?,?)")) { fill(ps, a); ps.executeUpdate(); } }
    public void update(Appointment a) throws SQLException { try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("UPDATE appointments SET patient_id=?,doctor_id=?,appointment_time=?,reason=?,status=?,notes=? WHERE id=?")) { fill(ps, a); ps.setInt(7, a.getId()); ps.executeUpdate(); } }
    public void updateStatus(int id, String status) throws SQLException { try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("UPDATE appointments SET status=? WHERE id=?")) { ps.setString(1, status); ps.setInt(2, id); ps.executeUpdate(); } }
    public void delete(int id) throws SQLException { try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("DELETE FROM appointments WHERE id=?")) { ps.setInt(1, id); ps.executeUpdate(); } }
    public boolean isTimeSlotBooked(int doctorId, java.time.LocalDateTime appointmentTime, int excludedId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments WHERE doctor_id=? AND appointment_time=? AND status<>'CANCELLED' AND id<>?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, doctorId); ps.setTimestamp(2, Timestamp.valueOf(appointmentTime)); ps.setInt(3, excludedId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() && rs.getInt(1) > 0; }
        }
    }
    public int countByStatus(String status) throws SQLException { try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM appointments WHERE status=?")) { ps.setString(1, status); try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; } } }
    private void fill(PreparedStatement ps, Appointment a) throws SQLException { ps.setInt(1, a.getPatientId()); ps.setInt(2, a.getDoctorId()); ps.setTimestamp(3, Timestamp.valueOf(a.getAppointmentTime())); ps.setString(4, a.getReason()); ps.setString(5, a.getStatus()); ps.setString(6, a.getNotes()); }
    private Appointment map(ResultSet rs) throws SQLException { Appointment a = new Appointment(); a.setId(rs.getInt("id")); a.setPatientId(rs.getInt("patient_id")); a.setDoctorId(rs.getInt("doctor_id")); a.setPatientName(rs.getString("patient_name")); a.setDoctorName(rs.getString("doctor_name")); a.setAppointmentTime(rs.getTimestamp("appointment_time").toLocalDateTime()); a.setReason(rs.getString("reason")); a.setStatus(rs.getString("status")); a.setNotes(rs.getString("notes")); return a; }

    private boolean belongsToUser(int patientId, int userId) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM patients WHERE id=? AND user_id=?")) {
            ps.setInt(1, patientId); ps.setInt(2, userId); try (ResultSet rs = ps.executeQuery()) { return rs.next() && rs.getInt(1) > 0; }
        }
    }

    private Integer parseSearchId(String keyword) {
        if (keyword == null || !keyword.trim().matches("\\d+")) return null;
        try { return Integer.parseInt(keyword.trim()); } catch (NumberFormatException e) { return null; }
    }
}
