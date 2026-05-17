package com.hms.controller;

import com.hms.dao.UserDao;
import com.hms.model.*;
import com.hms.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/** Admin controller for staff and customer accounts. */
@WebServlet("/admin/users")
public class AdminUserServlet extends BaseServlet {
    private final UserDao dao = new UserDao();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!requireRole(req, res, Role.ADMIN)) return;
        try {
            req.setAttribute("users", dao.findAll(req.getParameter("q"), null));
            if (req.getParameter("editId") != null) req.setAttribute("editUser", dao.findById(ValidationUtil.parseInt(req.getParameter("editId"), 0)));
            forward(req, res, "admin/users");
        } catch (SQLException e) { throw new ServletException("Unable to load users.", e); }
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!requireRole(req, res, Role.ADMIN)) return;
        try {
            String action = req.getParameter("action");
            if ("delete".equals(action)) {
                int id = ValidationUtil.parseInt(req.getParameter("id"), 0);
                if (currentUser(req).getId() == id) flash(req, "error", "You cannot delete your own account.");
                else { dao.delete(id); flash(req, "success", "User deleted successfully."); }
                redirect(req, res, "/admin/users"); return;
            }
            User u = new User();
            u.setId(ValidationUtil.parseInt(req.getParameter("id"), 0));
            u.setName(req.getParameter("name")); u.setEmail(req.getParameter("email"));
            u.setRole(Role.valueOf(req.getParameter("role"))); u.setPhone(req.getParameter("phone"));
            u.setAddress(req.getParameter("address")); u.setActive(req.getParameter("active") != null);
            String password = req.getParameter("password");
            boolean updatePassword = !ValidationUtil.isBlank(password);
            if (ValidationUtil.isBlank(u.getName()) || !ValidationUtil.isEmail(u.getEmail()) || !ValidationUtil.isPhone(u.getPhone()) || ("create".equals(action) && !updatePassword)) {
                flash(req, "error", "Please enter valid user details. Phone must be 10 digits starting with 97 or 98, and email must be valid.");
            } else if ("update".equals(action)) {
                if (updatePassword) u.setPasswordHash(PasswordUtil.hash(password));
                dao.update(u, updatePassword); flash(req, "success", "User updated successfully.");
            } else {
                u.setPasswordHash(PasswordUtil.hash(password)); dao.create(u); flash(req, "success", "User created successfully.");
            }
            redirect(req, res, "/admin/users");
        } catch (SQLException e) { throw new ServletException("Unable to save user.", e); }
    }
}
