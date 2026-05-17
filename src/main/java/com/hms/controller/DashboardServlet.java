package com.hms.controller;

import com.hms.dao.*;
import com.hms.model.Role;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

/** Builds dashboard statistics for each role. */
@WebServlet({"/admin/dashboard", "/staff/dashboard", "/user/dashboard"})
public class DashboardServlet extends BaseServlet {
    private final UserDao userDao = new UserDao();
    private final PatientDao patientDao = new PatientDao();
    private final DoctorDao doctorDao = new DoctorDao();
    private final AppointmentDao appointmentDao = new AppointmentDao();
    private final BillDao billDao = new BillDao();

    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            String path = request.getServletPath();
            if (path.startsWith("/admin") && requireRole(request, response, Role.ADMIN)) {
                request.setAttribute("staffCount", userDao.findAll(null, Role.STAFF).size());
                request.setAttribute("userCount", userDao.findAll(null, Role.USER).size());
                request.setAttribute("doctorCount", doctorDao.findAll(null).size());
                request.setAttribute("patientCount", patientDao.findAll(null).size());
                request.setAttribute("appointments", appointmentDao.findAll(null));
                forward(request, response, "admin/dashboard");
            } else if (path.startsWith("/staff") && requireRole(request, response, Role.STAFF)) {
                request.setAttribute("patients", patientDao.findAll(null));
                request.setAttribute("appointments", appointmentDao.findAll(null));
                request.setAttribute("pendingCount", appointmentDao.countByStatus("PENDING"));
                forward(request, response, "staff/dashboard");
            } else if (path.startsWith("/user") && requireRole(request, response, Role.USER)) {
                int userId = currentUser(request).getId();
                request.setAttribute("patients", patientDao.findByUserId(userId));
                request.setAttribute("appointments", appointmentDao.findByUser(userId));
                request.setAttribute("bills", billDao.findByUser(userId));
                forward(request, response, "user/dashboard");
            }
        } catch (SQLException e) {
            throw new ServletException("Unable to load dashboard.", e);
        }
    }
}
