package com.taskmanager.controller;

import com.taskmanager.dao.UserDAO;
import com.taskmanager.model.User;
import com.taskmanager.util.PasswordUtil;
import com.taskmanager.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession s = req.getSession(false);
        if (s != null && s.getAttribute("userId") != null) {
            WebUtil.redirect(req, resp, "/dashboard");
            return;
        }
        WebUtil.forward(req, resp, "auth/login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = WebUtil.trim(req.getParameter("username"));
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");
        try {
            User u = userDAO.findByUsername(username);
            if (u == null || !PasswordUtil.verify(u.getSalt(), password, u.getPasswordHash())) {
                req.setAttribute("error", "Sai tên đăng nhập hoặc mật khẩu.");
                req.setAttribute("username", username);
                WebUtil.forward(req, resp, "auth/login.jsp");
                return;
            }
            // Đổi session mới sau khi đăng nhập (chống session fixation)
            req.getSession().invalidate();
            HttpSession session = req.getSession(true);
            session.setAttribute("userId", u.getId());
            session.setAttribute("csrfToken", java.util.UUID.randomUUID().toString());
            WebUtil.redirect(req, resp, u.isAdmin() ? "/admin" : "/dashboard");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
