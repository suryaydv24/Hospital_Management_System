package com.hms.controller;

import com.hms.dao.*;
import com.hms.model.*;
import com.hms.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/** Admin manages doctors; staff and users can view the directory. */
@WebServlet({"/admin/doctors", "/staff/doctors", "/user/doctors"})
public class DoctorServlet extends BaseServlet {
    private final DoctorDao dao = new DoctorDao();
    private final DepartmentDao departmentDao = new DepartmentDao();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            String path = req.getServletPath();
            if (path.startsWith("/admin") && !requireRole(req, res, Role.ADMIN)) return;
            if (path.startsWith("/staff") && !requireRole(req, res, Role.STAFF)) return;
            if (path.startsWith("/user") && !requireRole(req, res, Role.USER)) return;
            req.setAttribute("doctors", dao.findAll(req.getParameter("q")));
            req.setAttribute("departments", departmentDao.findAll(null));
            if (req.getParameter("editId") != null) req.setAttribute("editDoctor", dao.findById(ValidationUtil.parseInt(req.getParameter("editId"), 0)));
            forward(req, res, path.startsWith("/admin") ? "admin/doctors" : path.startsWith("/staff") ? "staff/doctors" : "user/doctors");
        } catch (SQLException e) { throw new ServletException("Unable to load doctors.", e); }
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!requireRole(req, res, Role.ADMIN)) return;
        try {
            String action = req.getParameter("action");
            if ("delete".equals(action)) { dao.delete(ValidationUtil.parseInt(req.getParameter("id"), 0)); flash(req, "success", "Doctor deleted successfully."); }
            else {
                Doctor d = new Doctor(); d.setId(ValidationUtil.parseInt(req.getParameter("id"), 0)); d.setDepartmentId(ValidationUtil.parseInt(req.getParameter("departmentId"), 0)); d.setName(req.getParameter("name")); d.setSpecialization(req.getParameter("specialization")); d.setEmail(req.getParameter("email")); d.setPhone(req.getParameter("phone")); d.setActive(req.getParameter("active") != null);
                if (d.getDepartmentId() < 1 || ValidationUtil.isBlank(d.getName()) || ValidationUtil.isBlank(d.getSpecialization()) || !ValidationUtil.isEmail(d.getEmail()) || !ValidationUtil.isPhone(d.getPhone())) flash(req, "error", "Please enter valid doctor details. Phone must be 10 digits starting with 97 or 98, and email must be valid.");
                else if ("update".equals(action)) { dao.update(d); flash(req, "success", "Doctor updated successfully."); }
                else { dao.create(d); flash(req, "success", "Doctor added successfully."); }
            }
            redirect(req, res, "/admin/doctors");
        } catch (SQLException e) { throw new ServletException("Unable to save doctor.", e); }
    }
}
