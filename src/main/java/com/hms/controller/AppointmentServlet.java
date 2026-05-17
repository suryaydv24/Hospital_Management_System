package com.hms.controller;

import com.hms.dao.*;
import com.hms.model.*;
import com.hms.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/** Controller for appointment booking and staff scheduling. */
@WebServlet({"/staff/appointments", "/user/appointments"})
public class AppointmentServlet extends BaseServlet {
    private final AppointmentDao dao = new AppointmentDao();
    private final PatientDao patientDao = new PatientDao();
    private final DoctorDao doctorDao = new DoctorDao();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            boolean userArea = req.getServletPath().startsWith("/user");
            if (userArea && !requireRole(req, res, Role.USER)) return;
            if (!userArea && !requireRole(req, res, Role.STAFF)) return;
            req.setAttribute("appointments", userArea ? dao.findByUser(currentUser(req).getId()) : dao.findAll(req.getParameter("q")));
            req.setAttribute("patients", userArea ? patientDao.findByUserId(currentUser(req).getId()) : patientDao.findAll(null));
            req.setAttribute("doctors", doctorDao.findAll(null));
            if (req.getParameter("editId") != null) {
                Appointment editAppointment = dao.findById(ValidationUtil.parseInt(req.getParameter("editId"), 0));
                if (userArea && editAppointment != null && !patientDao.belongsToUser(editAppointment.getPatientId(), currentUser(req).getId())) {
                    res.sendError(403);
                    return;
                }
                req.setAttribute("editAppointment", editAppointment);
            }
            forward(req, res, userArea ? "user/appointments" : "staff/appointments");
        } catch (SQLException e) { throw new ServletException("Unable to load appointments.", e); }
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        boolean userArea = req.getServletPath().startsWith("/user");
        if (userArea && !requireRole(req, res, Role.USER)) return;
        if (!userArea && !requireRole(req, res, Role.STAFF)) return;
        try {
            String action = req.getParameter("action");
            int id = ValidationUtil.parseInt(req.getParameter("id"), 0);
            if ("delete".equals(action)) {
                Appointment appointment = dao.findById(id);
                if (userArea && (appointment == null || !patientDao.belongsToUser(appointment.getPatientId(), currentUser(req).getId()))) { res.sendError(403); return; }
                dao.delete(id); flash(req, "success", "Appointment deleted successfully.");
            }
            else {
                Appointment a = new Appointment(); a.setId(id); a.setPatientId(ValidationUtil.parseInt(req.getParameter("patientId"), 0)); a.setDoctorId(ValidationUtil.parseInt(req.getParameter("doctorId"), 0)); a.setAppointmentTime(ValidationUtil.parseDateTime(req.getParameter("appointmentTime"))); a.setReason(req.getParameter("reason")); a.setStatus(userArea ? "PENDING" : req.getParameter("status")); a.setNotes(req.getParameter("notes"));
                if (userArea && !patientDao.belongsToUser(a.getPatientId(), currentUser(req).getId())) { res.sendError(403); return; }
                if (a.getPatientId() < 1 || a.getDoctorId() < 1 || a.getAppointmentTime() == null || ValidationUtil.isBlank(a.getReason())) flash(req, "error", "Please select patient, doctor, date/time, and reason.");
                else if ("update".equals(action)) { dao.update(a); flash(req, "success", "Appointment updated successfully."); }
                else { dao.create(a); flash(req, "success", userArea ? "Appointment request submitted." : "Appointment created successfully."); }
            }
            redirect(req, res, userArea ? "/user/appointments" : "/staff/appointments");
        } catch (SQLException e) { throw new ServletException("Unable to save appointment.", e); }
    }
}
