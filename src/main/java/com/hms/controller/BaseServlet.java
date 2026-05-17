package com.hms.controller;

import com.hms.model.Role;
import com.hms.model.User;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/** Shared controller helpers for forwarding, redirects, and flash messages. */
public abstract class BaseServlet extends HttpServlet {
    protected void forward(HttpServletRequest request, HttpServletResponse response, String page) throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/pages/" + page + ".jsp");
        dispatcher.forward(request, response);
    }

    protected void redirect(HttpServletRequest request, HttpServletResponse response, String path) throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }

    protected User currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (User) session.getAttribute("authUser");
    }

    protected boolean requireRole(HttpServletRequest request, HttpServletResponse response, Role... roles) throws IOException {
        User user = currentUser(request);
        if (user == null) {
            redirect(request, response, "/login");
            return false;
        }
        for (Role role : roles) {
            if (user.getRole() == role) return true;
        }
        response.sendError(HttpServletResponse.SC_FORBIDDEN);
        return false;
    }

    protected void flash(HttpServletRequest request, String type, String message) {
        request.getSession().setAttribute("flashType", type);
        request.getSession().setAttribute("flashMessage", message);
    }
}
