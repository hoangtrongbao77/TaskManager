package com.taskmanager.filter;

import com.taskmanager.dao.UserDAO;
import com.taskmanager.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Bắt buộc đăng nhập với mọi trang (trừ login/register/forgot-password/assets).
 * Mỗi request đọc lại user từ DB để số dư & hạn Premium luôn chính xác,
 * rồi đặt vào request attribute "currentUser".
 */
public class AuthFilter implements Filter {

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (path.equals("/login") || path.equals("/register") || path.equals("/forgot-password") || path.startsWith("/assets/")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        Integer userId = session == null ? null : (Integer) session.getAttribute("userId");
        User user = null;
        if (userId != null) {
            try {
                user = userDAO.findById(userId);
            } catch (SQLException e) {
                throw new ServletException(e);
            }
        }
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        req.setAttribute("currentUser", user);
        chain.doFilter(request, response);
    }
}