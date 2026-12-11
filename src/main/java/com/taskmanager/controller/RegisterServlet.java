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
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        WebUtil.forward(req, resp, "auth/register.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = WebUtil.trim(req.getParameter("username"));
        String fullName = WebUtil.trim(req.getParameter("fullName"));
        String email = WebUtil.trim(req.getParameter("email"));
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");
        String confirm = req.getParameter("confirm") == null ? "" : req.getParameter("confirm");

        String error = null;
        if (!username.matches("[A-Za-z0-9_]{4,30}")) {
            error = "Tên đăng nhập 4-30 ký tự, chỉ gồm chữ, số và dấu _.";
        } else if (fullName.isEmpty() || fullName.length() > 100) {
            error = "Vui lòng nhập họ tên (tối đa 100 ký tự).";
        } else if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$") || email.length() > 100) {
            error = "Email không hợp lệ.";
        } else if (!password.equals(confirm)) {
            error = "Mật khẩu xác nhận không khớp.";
        }

        try {
            if (error == null && userDAO.existsUsernameOrEmail(username, email)) {
                error = "Tên đăng nhập hoặc email đã được sử dụng.";
            }
            if (error != null) {
                req.setAttribute("error", error);
                req.setAttribute("username", username);
                req.setAttribute("fullName", fullName);
                req.setAttribute("email", email);
                WebUtil.forward(req, resp, "auth/register.jsp");
                return;
            }
            User u = new User();
            u.setUsername(username);
            u.setFullName(fullName);
            u.setEmail(email);
            u.setSalt(PasswordUtil.newSalt());
            u.setPasswordHash(PasswordUtil.hash(u.getSalt(), password));
            userDAO.insert(u);
            WebUtil.flash(req, "success", "Đăng ký thành công! Hãy đăng nhập.");
            WebUtil.redirect(req, resp, "/login");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}