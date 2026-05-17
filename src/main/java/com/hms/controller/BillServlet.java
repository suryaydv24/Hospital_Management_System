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
            req.setAttribute("bills", userArea ? dao.findByUser(currentUser(req).getId()) : dao.findAll(req.getParameter("q")));
            req.setAttribute("patients", patientDao.findAll(null));
            if (req.getParameter("editId") != null) req.setAttribute("editBill", dao.findById(ValidationUtil.parseInt(req.getParameter("editId"), 0)));
            forward(req, res, userArea ? "user/bills" : "staff/bills");
        } catch (SQLException e) { throw new ServletException("Unable to load bills.", e); }
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!requireRole(req, res, Role.STAFF)) return;
        try {
            String action = req.getParameter("action");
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
}
