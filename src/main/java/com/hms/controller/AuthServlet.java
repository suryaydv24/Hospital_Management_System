package com.hms.controller;

import com.hms.dao.UserDao;
import com.hms.model.Role;
import com.hms.model.User;
import com.hms.util.PasswordUtil;
import com.hms.util.ValidationUtil;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/** Handles login, registration, and logout. */
public class AuthServlet extends BaseServlet {
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getServletPath();
        if ("/logout".equals(path)) {
            HttpSession session = request.getSession(false);
            if (session != null) session.invalidate();
            redirect(request, response, "/login?loggedOut=1");
        } else if ("/register".equals(path)) {
            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/pages/register.jsp");
            dispatcher.forward(request, response);
        } else if ("/forgot-password".equals(path)) {
            forward(request, response, "forgot-password");
        } else if ("/reset-password".equals(path)) {
            if (!canResetPassword(request)) {
                redirect(request, response, "/forgot-password");
                return;
            }
            request.setAttribute("resetEmail", request.getSession().getAttribute("resetEmail"));
            forward(request, response, "reset-password");
        } else {
            User user = currentUser(request);
            if (user != null && "/home".equals(path)) {
                if (user.getRole() == Role.ADMIN) redirect(request, response, "/admin/dashboard");
                else if (user.getRole() == Role.STAFF) redirect(request, response, "/staff/dashboard");
                else redirect(request, response, "/user/dashboard");
                return;
            }
            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/pages/login.jsp");
            dispatcher.forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getServletPath();
        if ("/register".equals(path)) register(request, response);
        else if ("/forgot-password".equals(path)) forgotPassword(request, response);
        else if ("/reset-password".equals(path)) resetPassword(request, response);
        else login(request, response);
    }

    private void login(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        if (!ValidationUtil.isEmail(email) || ValidationUtil.isBlank(password)) {
            request.setAttribute("error", "Enter a valid email and password.");
            forward(request, response, "login");
            return;
        }
        try {
            Optional<User> user = userDao.findByEmail(email.trim().toLowerCase());
            if (user.isPresent() && PasswordUtil.verify(password, user.get().getPasswordHash())) {
                HttpSession old = request.getSession(false);
                if (old != null) old.invalidate();
                HttpSession session = request.getSession(true);
                session.setAttribute("authUser", user.get());
                session.setMaxInactiveInterval(30 * 60);
                if (user.get().getRole() == Role.ADMIN) redirect(request, response, "/admin/dashboard");
                else if (user.get().getRole() == Role.STAFF) redirect(request, response, "/staff/dashboard");
                else redirect(request, response, "/user/dashboard");
                return;
            }
            request.setAttribute("error", "Invalid email or password.");
            forward(request, response, "login");
        } catch (SQLException e) {
            throw new ServletException("Unable to log in. Please try again later.", e);
        }
    }

    private void register(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String phone = request.getParameter("phone");
        if (ValidationUtil.isBlank(name) || !ValidationUtil.isEmail(email) || ValidationUtil.isBlank(password) || password.length() < 6 || !ValidationUtil.isPhone(phone)) {
            request.setAttribute("error", "Please complete all fields with a valid email, a 10 digit phone starting with 97 or 98, and a password of at least 6 characters.");
            forward(request, response, "register");
            return;
        }
        try {
            if (userDao.findByEmail(email.trim().toLowerCase()).isPresent()) {
                request.setAttribute("error", "An account already exists with that email.");
                forward(request, response, "register");
                return;
            }
            User user = new User();
            user.setName(name.trim());
            user.setEmail(email.trim().toLowerCase());
            user.setPasswordHash(PasswordUtil.hash(password));
            user.setRole(Role.USER);
            user.setPhone(phone.trim());
            user.setAddress(request.getParameter("address"));
            user.setActive(true);
            userDao.create(user);
            flash(request, "success", "Registration successful. Please log in.");
            redirect(request, response, "/login");
        } catch (SQLException e) {
            throw new ServletException("Unable to register account.", e);
        }
    }

    /** Verifies email and phone, then allows user to set a new password. */
    private void forgotPassword(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        request.setAttribute("email", email);
        request.setAttribute("phone", phone);
        if (!ValidationUtil.isEmail(email) || !ValidationUtil.isPhone(phone)) {
            request.setAttribute("error", "Enter a valid registered email and a 10 digit phone number starting with 97 or 98.");
            forward(request, response, "forgot-password");
            return;
        }
        try {
            Optional<User> user = userDao.findByEmail(email.trim().toLowerCase());
            String requestedPhone = ValidationUtil.phoneDigits(phone);
            String registeredPhone = user.map(User::getPhone).map(ValidationUtil::phoneDigits).orElse("");
            if (user.isEmpty() || !requestedPhone.equals(registeredPhone)) {
                request.setAttribute("error", "No account matches that email and phone number.");
                forward(request, response, "forgot-password");
                return;
            }
            HttpSession session = request.getSession(true);
            session.setAttribute("resetUserId", user.get().getId());
            session.setAttribute("resetEmail", user.get().getEmail());
            session.setMaxInactiveInterval(15 * 60);
            redirect(request, response, "/reset-password");
        } catch (SQLException e) {
            throw new ServletException("Unable to verify account.", e);
        }
    }

    /** Saves a new password after successful verification. */
    private void resetPassword(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!canResetPassword(request)) {
            redirect(request, response, "/forgot-password");
            return;
        }
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        if (ValidationUtil.isBlank(password) || password.length() < 6) {
            request.setAttribute("error", "Password must be at least 6 characters.");
            request.setAttribute("resetEmail", request.getSession().getAttribute("resetEmail"));
            forward(request, response, "reset-password");
            return;
        }
        if (!password.equals(confirmPassword)) {
            request.setAttribute("error", "Passwords do not match.");
            request.setAttribute("resetEmail", request.getSession().getAttribute("resetEmail"));
            forward(request, response, "reset-password");
            return;
        }
        try {
            int userId = (Integer) request.getSession().getAttribute("resetUserId");
            userDao.updatePassword(userId, PasswordUtil.hash(password));
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.removeAttribute("resetUserId");
                session.removeAttribute("resetEmail");
                session.setMaxInactiveInterval(30 * 60);
            }
            flash(request, "success", "Password updated successfully. Please log in.");
            redirect(request, response, "/login");
        } catch (SQLException e) {
            throw new ServletException("Unable to reset password.", e);
        }
    }

    private boolean canResetPassword(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("resetUserId") != null;
    }
}
