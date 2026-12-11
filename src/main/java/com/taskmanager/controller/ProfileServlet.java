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

/** Hồ sơ cá nhân + đổi mật khẩu */
@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        WebUtil.forward(req, resp, "profile.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = WebUtil.currentUser(req);
        try {
            if ("password".equals(req.getParameter("action"))) {
                String oldPw = nz(req.getParameter("oldPassword"));
                String newPw = nz(req.getParameter("newPassword"));
                String confirm = nz(req.getParameter("confirm"));
                if (!PasswordUtil.verify(u.getSalt(), oldPw, u.getPasswordHash())) {
                    WebUtil.flash(req, "error", "Mật khẩu hiện tại không đúng.");
                } else if (!newPw.equals(confirm)) {
                    WebUtil.flash(req, "error", "Mật khẩu xác nhận không khớp.");
                } else {
                    String salt = PasswordUtil.newSalt();
                    userDAO.updatePassword(u.getId(), salt, PasswordUtil.hash(salt, newPw));
                    WebUtil.flash(req, "success", "Đã đổi mật khẩu.");
                }
            } else {
                String fullName = WebUtil.trim(req.getParameter("fullName"));
                String email = WebUtil.trim(req.getParameter("email"));
                if (fullName.isEmpty() || fullName.length() > 100) {
                    WebUtil.flash(req, "error", "Họ tên không hợp lệ.");
                } else if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
                    WebUtil.flash(req, "error", "Email không hợp lệ.");
                } else if (userDAO.emailUsedByOther(email, u.getId())) {
                    WebUtil.flash(req, "error", "Email đã được tài khoản khác sử dụng.");
                } else {
                    userDAO.updateProfile(u.getId(), fullName, email);
                    WebUtil.flash(req, "success", "Đã cập nhật hồ sơ.");
                }
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        WebUtil.redirect(req, resp, "/profile");
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}