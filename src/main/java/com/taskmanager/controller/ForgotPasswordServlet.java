package com.taskmanager.controller;

import com.taskmanager.dao.UserDAO;
import com.taskmanager.util.PasswordUtil;
import com.taskmanager.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        WebUtil.forward(req, resp, "auth/forgot-password.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = WebUtil.trim(req.getParameter("username"));
        String email = WebUtil.trim(req.getParameter("email"));
        String newPassword = req.getParameter("newPassword") == null ? "" : req.getParameter("newPassword");
        String confirmPassword = req.getParameter("confirmPassword") == null ? "" : req.getParameter("confirmPassword");

        String error = null;
        if (username.isEmpty() || email.isEmpty()) {
            error = "Vui lòng nhập đầy đủ tên đăng nhập và email.";
        } else if (newPassword.length() < 6) {
            error = "Mật khẩu mới phải có tối thiểu 6 ký tự.";
        } else if (!newPassword.equals(confirmPassword)) {
            error = "Mật khẩu xác nhận không khớp.";
        }

        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("username", username);
            req.setAttribute("email", email);
            WebUtil.forward(req, resp, "auth/forgot-password.jsp");
            return;
        }

        try {
            String salt = PasswordUtil.newSalt();
            String hashed = PasswordUtil.hash(salt, newPassword);
            boolean updated = userDAO.resetPasswordByUsernameAndEmail(username, email, salt, hashed);

            if (updated) {
                WebUtil.flash(req, "success", "Đặt lại mật khẩu thành công! Hãy đăng nhập bằng mật khẩu mới.");
                WebUtil.redirect(req, resp, "/login");
            } else {
                req.setAttribute("error", "Tên đăng nhập hoặc email không chính xác.");
                req.setAttribute("username", username);
                req.setAttribute("email", email);
                WebUtil.forward(req, resp, "auth/forgot-password.jsp");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}