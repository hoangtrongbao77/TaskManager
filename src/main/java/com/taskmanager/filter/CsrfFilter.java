package com.taskmanager.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Chống CSRF: mỗi session có 1 token, mọi form POST phải gửi kèm field "_csrf".
 * Trong JSP: <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
 */
public class CsrfFilter implements Filter {

    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (path.startsWith("/assets/")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession();
        String token = (String) session.getAttribute("csrfToken");
        if (token == null) {
            byte[] b = new byte[24];
            RANDOM.nextBytes(b);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
            session.setAttribute("csrfToken", token);
        }

        if ("POST".equalsIgnoreCase(req.getMethod()) && !token.equals(req.getParameter("_csrf"))) {
            session.setAttribute("flashType", "error");
            session.setAttribute("flash", "Phiên làm việc đã hết hạn, vui lòng thử lại.");
            String back = path.isEmpty() || "/".equals(path) ? "/dashboard" : path;
            resp.sendRedirect(req.getContextPath() + back);
            return;
        }
        chain.doFilter(request, response);
    }
}
