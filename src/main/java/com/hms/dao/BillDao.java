package com.hms.dao;

import com.hms.model.Bill;
import com.hms.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO for billing CRUD operations. */
public class BillDao {
    private String baseSql() { return "SELECT b.*, p.name patient_name FROM bills b JOIN patients p ON p.id=b.patient_id"; }
    public List<Bill> findAll(String keyword) throws SQLException {
        List<Bill> list = new ArrayList<>();
        Integer searchId = parseSearchId(keyword);
        if (searchId != null) {
            Bill bill = findById(searchId);
            if (bill != null) list.add(bill);
            return list;
        }
        String sql = baseSql() + " WHERE (? IS NULL OR CAST(b.id AS CHAR) LIKE ? OR CAST(p.id AS CHAR) LIKE ? OR p.name LIKE ? OR b.status LIKE ? OR b.description LIKE ? OR b.payment_method LIKE ? OR b.payment_reference LIKE ?) ORDER BY b.bill_date DESC";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            String term = keyword == null || keyword.isBlank() ? null : "%" + keyword.trim() + "%";
            ps.setString(1, term); ps.setString(2, term); ps.setString(3, term); ps.setString(4, term); ps.setString(5, term); ps.setString(6, term); ps.setString(7, term); ps.setString(8, term);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }
    public List<Bill> findByUser(int userId) throws SQLException {
        List<Bill> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(baseSql() + " WHERE p.user_id=? ORDER BY b.bill_date DESC")) {
            ps.setInt(1, userId); try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }
    public List<Bill> findByUser(int userId, String keyword) throws SQLException {
        List<Bill> list = new ArrayList<>();
        Integer searchId = parseSearchId(keyword);
        if (searchId != null) {
            Bill bill = findById(searchId);
            if (bill != null && belongsToUser(bill.getPatientId(), userId)) list.add(bill);
            return list;
        }
        String sql = baseSql() + " WHERE p.user_id=? AND (? IS NULL OR CAST(b.id AS CHAR) LIKE ? OR CAST(p.id AS CHAR) LIKE ? OR p.name LIKE ? OR b.status LIKE ? OR b.description LIKE ? OR b.payment_method LIKE ? OR b.payment_reference LIKE ?) ORDER BY b.bill_date DESC";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            String term = keyword == null || keyword.isBlank() ? null : "%" + keyword.trim() + "%";
            ps.setInt(1, userId); ps.setString(2, term); ps.setString(3, term); ps.setString(4, term); ps.setString(5, term); ps.setString(6, term); ps.setString(7, term); ps.setString(8, term); ps.setString(9, term);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }
    public List<Bill> findByPatient(int patientId) throws SQLException {
        List<Bill> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(baseSql() + " WHERE b.patient_id=? ORDER BY b.bill_date DESC")) {
            ps.setInt(1, patientId); try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }
    public Bill findById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(baseSql() + " WHERE b.id=?")) {
            ps.setInt(1, id); try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }
    public void create(Bill b) throws SQLException { try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("INSERT INTO bills(patient_id,description,amount,status,bill_date) VALUES(?,?,?,?,?)")) { fill(ps, b); ps.executeUpdate(); } }
    public void update(Bill b) throws SQLException { try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("UPDATE bills SET patient_id=?,description=?,amount=?,status=?,bill_date=? WHERE id=?")) { fill(ps, b); ps.setInt(6, b.getId()); ps.executeUpdate(); } }
    public void delete(int id) throws SQLException { try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("DELETE FROM bills WHERE id=?")) { ps.setInt(1, id); ps.executeUpdate(); } }
    public boolean markPaid(int id, String paymentMethod, String paymentReference) throws SQLException {
        String sql = "UPDATE bills SET status='PAID', payment_method=?, payment_reference=?, paid_at=CURRENT_TIMESTAMP WHERE id=?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, paymentMethod);
            ps.setString(2, paymentReference);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        }
    }
    public boolean markPaidForUser(int id, int userId, String paymentMethod, String paymentReference) throws SQLException {
        String sql = "UPDATE bills b JOIN patients p ON p.id=b.patient_id SET b.status='PAID', b.payment_method=?, b.payment_reference=?, b.paid_at=CURRENT_TIMESTAMP WHERE b.id=? AND p.user_id=? AND b.status='UNPAID'";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, paymentMethod);
            ps.setString(2, paymentReference);
            ps.setInt(3, id);
            ps.setInt(4, userId);
            return ps.executeUpdate() > 0;
        }
    }
    private void fill(PreparedStatement ps, Bill b) throws SQLException { ps.setInt(1, b.getPatientId()); ps.setString(2, b.getDescription()); ps.setBigDecimal(3, b.getAmount()); ps.setString(4, b.getStatus()); ps.setDate(5, Date.valueOf(b.getBillDate())); }
    private Bill map(ResultSet rs) throws SQLException {
        Bill b = new Bill(); b.setId(rs.getInt("id")); b.setPatientId(rs.getInt("patient_id")); b.setPatientName(rs.getString("patient_name")); b.setDescription(rs.getString("description")); b.setAmount(rs.getBigDecimal("amount")); b.setStatus(rs.getString("status")); b.setBillDate(rs.getDate("bill_date").toLocalDate());
        b.setPaymentMethod(rs.getString("payment_method"));
        b.setPaymentReference(rs.getString("payment_reference"));
        Timestamp paidAt = rs.getTimestamp("paid_at");
        b.setPaidAt(paidAt == null ? null : paidAt.toLocalDateTime());
        return b;
    }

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
