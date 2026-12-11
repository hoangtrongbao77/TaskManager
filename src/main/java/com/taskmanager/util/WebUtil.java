package com.taskmanager.util;

import com.taskmanager.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Các hàm tiện ích dùng chung cho Servlet. */
public final class WebUtil {

    private WebUtil() {
    }

    public static User currentUser(HttpServletRequest req) {
        return (User) req.getAttribute("currentUser");
    }

    public static void forward(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + view).forward(req, resp);
    }

    public static void redirect(HttpServletRequest req, HttpServletResponse resp, String path)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    /** Thông báo hiển thị 1 lần sau redirect. type: success | error | info */
    public static void flash(HttpServletRequest req, String type, String message) {
        req.getSession().setAttribute("flashType", type);
        req.getSession().setAttribute("flash", message);
    }

    public static int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s == null ? "" : s.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public static long parseLong(String s, long def) {
        try {
            return Long.parseLong(s == null ? "" : s.trim().replace(".", "").replace(",", ""));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
