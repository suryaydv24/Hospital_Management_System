package com.hms.controller;

import com.hms.dao.AppointmentDao;
import com.hms.dao.BillDao;
import com.hms.dao.PatientDao;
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

/** Generates printable patient profile, appointment, and billing reports. */
@WebServlet({"/staff/patient-report", "/user/patient-report"})
public class PatientReportServlet extends BaseServlet {
    private final PatientDao patientDao = new PatientDao();
    private final AppointmentDao appointmentDao = new AppointmentDao();
    private final BillDao billDao = new BillDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        boolean userArea = req.getServletPath().startsWith("/user");
        if (userArea && !requireRole(req, res, Role.USER)) return;
        if (!userArea && !requireRole(req, res, Role.STAFF)) return;

        int patientId = ValidationUtil.parseInt(req.getParameter("id"), 0);
        if (patientId < 1) {
            redirect(req, res, userArea ? "/user/patients" : "/staff/patients");
            return;
        }

        try {
            if (userArea && !patientDao.belongsToUser(patientId, currentUser(req).getId())) {
                res.sendError(403);
                return;
            }

            Patient patient = patientDao.findById(patientId);
            if (patient == null) {
                res.sendError(404);
                return;
            }

            req.setAttribute("patient", patient);
            req.setAttribute("appointments", appointmentDao.findByPatient(patientId));
            req.setAttribute("bills", billDao.findByPatient(patientId));
            req.setAttribute("generatedAt", LocalDateTime.now());
            req.setAttribute("backPath", userArea ? "/user/patients" : "/staff/patients");
            forward(req, res, "patient-report");
        } catch (SQLException e) {
            throw new ServletException("Unable to generate patient report.", e);
        }
    }
}
