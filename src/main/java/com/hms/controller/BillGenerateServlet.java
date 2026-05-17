package com.hms.controller;

import com.hms.dao.BillDao;
import com.hms.dao.PatientDao;
import com.hms.model.Bill;
import com.hms.model.Patient;
import com.hms.model.Role;
import com.hms.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;

/** Generates a printable bill/invoice with payment details. */
@WebServlet({"/staff/bill-generate", "/user/bill-generate"})
public class BillGenerateServlet extends BaseServlet {
    private final BillDao billDao = new BillDao();
    private final PatientDao patientDao = new PatientDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        boolean userArea = req.getServletPath().startsWith("/user");
        if (userArea && !requireRole(req, res, Role.USER)) return;
        if (!userArea && !requireRole(req, res, Role.STAFF)) return;

        int billId = ValidationUtil.parseInt(req.getParameter("id"), 0);
        if (billId < 1) {
            redirect(req, res, userArea ? "/user/bills" : "/staff/bills");
            return;
        }

        try {
            Bill bill = billDao.findById(billId);
            if (bill == null) {
                res.sendError(404);
                return;
            }
            if (userArea && !patientDao.belongsToUser(bill.getPatientId(), currentUser(req).getId())) {
                res.sendError(403);
                return;
            }

            Patient patient = patientDao.findById(bill.getPatientId());
            req.setAttribute("bill", bill);
            req.setAttribute("patient", patient);
            req.setAttribute("generatedAt", LocalDateTime.now());
            req.setAttribute("backPath", userArea ? "/user/bills" : "/staff/bills");
            forward(req, res, "bill-generate");
        } catch (SQLException e) {
            throw new ServletException("Unable to generate bill.", e);
        }
    }
}
