package com.hms.controller;

import com.hms.dao.DepartmentDao;
import com.hms.model.*;
import com.hms.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/** Admin controller for department management. */
@WebServlet("/admin/departments")
public class DepartmentServlet extends BaseServlet {
    private final DepartmentDao dao = new DepartmentDao();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!requireRole(req, res, Role.ADMIN)) return;
        try {
            req.setAttribute("departments", dao.findAll(req.getParameter("q")));
            if (req.getParameter("editId") != null) req.setAttribute("editDepartment", dao.findById(ValidationUtil.parseInt(req.getParameter("editId"), 0)));
            forward(req, res, "admin/departments");
        } catch (SQLException e) { throw new ServletException("Unable to load departments.", e); }
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!requireRole(req, res, Role.ADMIN)) return;
        try {
            String action = req.getParameter("action");
            if ("delete".equals(action)) { dao.delete(ValidationUtil.parseInt(req.getParameter("id"), 0)); flash(req, "success", "Department deleted successfully."); }
            else {
                Department d = new Department(); d.setId(ValidationUtil.parseInt(req.getParameter("id"), 0)); d.setName(req.getParameter("name")); d.setDescription(req.getParameter("description"));
                if (ValidationUtil.isBlank(d.getName())) flash(req, "error", "Department name is required.");
                else if ("update".equals(action)) { dao.update(d); flash(req, "success", "Department updated successfully."); }
                else { dao.create(d); flash(req, "success", "Department added successfully."); }
            }
            redirect(req, res, "/admin/departments");
        } catch (SQLException e) { throw new ServletException("Unable to save department.", e); }
    }
}
