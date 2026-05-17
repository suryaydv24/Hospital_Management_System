package com.hms.controller;

import com.hms.dao.PatientDao;
import com.hms.model.*;
import com.hms.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

/** Staff manage all patients; users manage only their profiles. */
@WebServlet({"/staff/patients", "/user/patients"})
public class PatientServlet extends BaseServlet {
    private final PatientDao dao = new PatientDao();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            boolean userArea = req.getServletPath().startsWith("/user");
            if (userArea && !requireRole(req, res, Role.USER)) return;
            if (!userArea && !requireRole(req, res, Role.STAFF)) return;
            req.setAttribute("patients", userArea ? dao.findByUserId(currentUser(req).getId(), req.getParameter("q")) : dao.findAll(req.getParameter("q")));
            if (req.getParameter("editId") != null) req.setAttribute("editPatient", dao.findById(ValidationUtil.parseInt(req.getParameter("editId"), 0)));
            forward(req, res, userArea ? "user/patients" : "staff/patients");
        } catch (SQLException e) { throw new ServletException("Unable to load patients.", e); }
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        boolean userArea = req.getServletPath().startsWith("/user");
        if (userArea && !requireRole(req, res, Role.USER)) return;
        if (!userArea && !requireRole(req, res, Role.STAFF)) return;
        try {
            String action = req.getParameter("action");
            int id = ValidationUtil.parseInt(req.getParameter("id"), 0);
            if (userArea && id > 0 && !dao.belongsToUser(id, currentUser(req).getId())) { res.sendError(403); return; }
            if ("delete".equals(action)) { dao.delete(id); flash(req, "success", "Patient deleted successfully."); }
            else {
                Patient p = new Patient(); p.setId(id); p.setUserId(userArea ? currentUser(req).getId() : null); p.setName(req.getParameter("name")); p.setGender(req.getParameter("gender")); p.setDob(ValidationUtil.parseDate(req.getParameter("dob"))); p.setBloodGroup(req.getParameter("bloodGroup")); p.setPhone(req.getParameter("phone")); p.setEmail(req.getParameter("email")); p.setAddress(req.getParameter("address")); p.setMedicalHistory(req.getParameter("medicalHistory"));
                if (ValidationUtil.isBlank(p.getName()) || ValidationUtil.isBlank(p.getGender()) || !ValidationUtil.isPhone(p.getPhone()) || !ValidationUtil.isEmail(p.getEmail())) flash(req, "error", "Please enter valid patient details. Phone must be 10 digits starting with 97 or 98, and email must be valid.");
                else if (p.getDob() != null && p.getDob().isAfter(LocalDate.now())) flash(req, "error", "Date of birth cannot be a future date.");
                else if ("update".equals(action)) { dao.update(p); flash(req, "success", "Patient updated successfully."); }
                else { dao.create(p); flash(req, "success", "Patient added successfully."); }
            }
            redirect(req, res, userArea ? "/user/patients" : "/staff/patients");
        } catch (SQLException e) { throw new ServletException("Unable to save patient.", e); }
    }
}
