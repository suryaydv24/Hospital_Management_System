package com.hms.controller;

import com.hms.dao.*;
import com.hms.model.*;
import com.hms.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/** Controller for staff billing and user bill viewing. */
@WebServlet({"/staff/bills", "/user/bills"})
public class BillServlet extends BaseServlet {
    private final BillDao dao = new BillDao();
    private final PatientDao patientDao = new PatientDao();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            boolean userArea = req.getServletPath().startsWith("/user");
            if (userArea && !requireRole(req, res, Role.USER)) return;
            if (!userArea && !requireRole(req, res, Role.STAFF)) return;
            req.setAttribute("bills", userArea ? dao.findByUser(currentUser(req).getId(), req.getParameter("q")) : dao.findAll(req.getParameter("q")));
            req.setAttribute("patients", patientDao.findAll(null));
            if (req.getParameter("editId") != null) req.setAttribute("editBill", dao.findById(ValidationUtil.parseInt(req.getParameter("editId"), 0)));
            forward(req, res, userArea ? "user/bills" : "staff/bills");
        } catch (SQLException e) { throw new ServletException("Unable to load bills.", e); }
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        boolean userArea = req.getServletPath().startsWith("/user");
        if (userArea && !requireRole(req, res, Role.USER)) return;
        if (!userArea && !requireRole(req, res, Role.STAFF)) return;
        try {
            String action = req.getParameter("action");
            if ("pay".equals(action)) {
                payBill(req, res, userArea);
                return;
            }
            if (userArea) {
                res.sendError(403);
                return;
            }
            if ("delete".equals(action)) { dao.delete(ValidationUtil.parseInt(req.getParameter("id"), 0)); flash(req, "success", "Bill deleted successfully."); }
            else {
                Bill b = new Bill(); b.setId(ValidationUtil.parseInt(req.getParameter("id"), 0)); b.setPatientId(ValidationUtil.parseInt(req.getParameter("patientId"), 0)); b.setDescription(req.getParameter("description")); b.setAmount(ValidationUtil.parseMoney(req.getParameter("amount"))); b.setStatus(req.getParameter("status")); b.setBillDate(ValidationUtil.parseDate(req.getParameter("billDate")));
                if (b.getPatientId() < 1 || ValidationUtil.isBlank(b.getDescription()) || b.getAmount() == null || b.getBillDate() == null) flash(req, "error", "Please enter valid bill details.");
                else if ("update".equals(action)) { dao.update(b); flash(req, "success", "Bill updated successfully."); }
                else { dao.create(b); flash(req, "success", "Bill created successfully."); }
            }
            redirect(req, res, "/staff/bills");
        } catch (SQLException e) { throw new ServletException("Unable to save bill.", e); }
    }

    private void payBill(HttpServletRequest req, HttpServletResponse res, boolean userArea) throws SQLException, IOException {
        int billId = ValidationUtil.parseInt(req.getParameter("id"), 0);
        String method = req.getParameter("paymentMethod");
        String reference = req.getParameter("paymentReference");
        if (billId < 1 || !isPaymentMethod(method) || ValidationUtil.isBlank(reference)) {
            flash(req, "error", "Select a payment method and enter a transaction reference number.");
            redirect(req, res, userArea ? "/user/bills" : "/staff/bills");
            return;
        }
        boolean paid = userArea
                ? dao.markPaidForUser(billId, currentUser(req).getId(), method, reference.trim())
                : dao.markPaid(billId, method, reference.trim());
        flash(req, paid ? "success" : "error", paid ? "Payment recorded successfully." : "Unable to process this payment.");
        redirect(req, res, userArea ? "/user/bills" : "/staff/bills");
    }

    private boolean isPaymentMethod(String method) {
        return "ESEWA".equals(method) || "NMB_BANK".equals(method) || "KHALTI".equals(method) || "CONNECT_IPS".equals(method) || "CASH_COUNTER".equals(method);
    }
}
