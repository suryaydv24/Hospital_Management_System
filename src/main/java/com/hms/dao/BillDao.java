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
        String sql = baseSql() + " WHERE (? IS NULL OR p.name LIKE ? OR b.status LIKE ? OR b.description LIKE ?) ORDER BY b.bill_date DESC";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            String term = keyword == null || keyword.isBlank() ? null : "%" + keyword.trim() + "%";
            ps.setString(1, term); ps.setString(2, term); ps.setString(3, term); ps.setString(4, term);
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
    public Bill findById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(baseSql() + " WHERE b.id=?")) {
            ps.setInt(1, id); try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }
    public void create(Bill b) throws SQLException { try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("INSERT INTO bills(patient_id,description,amount,status,bill_date) VALUES(?,?,?,?,?)")) { fill(ps, b); ps.executeUpdate(); } }
    public void update(Bill b) throws SQLException { try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("UPDATE bills SET patient_id=?,description=?,amount=?,status=?,bill_date=? WHERE id=?")) { fill(ps, b); ps.setInt(6, b.getId()); ps.executeUpdate(); } }
    public void delete(int id) throws SQLException { try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("DELETE FROM bills WHERE id=?")) { ps.setInt(1, id); ps.executeUpdate(); } }
    private void fill(PreparedStatement ps, Bill b) throws SQLException { ps.setInt(1, b.getPatientId()); ps.setString(2, b.getDescription()); ps.setBigDecimal(3, b.getAmount()); ps.setString(4, b.getStatus()); ps.setDate(5, Date.valueOf(b.getBillDate())); }
    private Bill map(ResultSet rs) throws SQLException { Bill b = new Bill(); b.setId(rs.getInt("id")); b.setPatientId(rs.getInt("patient_id")); b.setPatientName(rs.getString("patient_name")); b.setDescription(rs.getString("description")); b.setAmount(rs.getBigDecimal("amount")); b.setStatus(rs.getString("status")); b.setBillDate(rs.getDate("bill_date").toLocalDate()); return b; }
}
