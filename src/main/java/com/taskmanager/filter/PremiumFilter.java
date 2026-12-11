package com.taskmanager.filter;

import com.taskmanager.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Chặn các chức năng chỉ dành cho Premium (thống kê, xuất CSV). */
public class PremiumFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        User u = (User) req.getAttribute("currentUser");
        if (u == null || !u.isPremium()) {
            req.getSession().setAttribute("flashType", "info");
            req.getSession().setAttribute("flash", "Chức năng này chỉ dành cho tài khoản Premium. Nâng cấp ngay để sử dụng!");
            ((HttpServletResponse) response).sendRedirect(req.getContextPath() + "/premium");
            return;
        }
        chain.doFilter(request, response);
    }
}
