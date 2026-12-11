package com.taskmanager.controller.admin;

import com.taskmanager.dao.PackageDAO;
import com.taskmanager.model.PremiumPackage;
import com.taskmanager.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** Admin CRUD "Product" = gói Premium. */
@WebServlet("/admin/packages")
public class AdminPackageServlet extends HttpServlet {

    private final PackageDAO packageDAO = new PackageDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            int editId = WebUtil.parseInt(req.getParameter("edit"), 0);
            if (editId > 0) {
                req.setAttribute("editing", packageDAO.findById(editId));
            }
            req.setAttribute("packages", packageDAO.findAll(false));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        WebUtil.forward(req, resp, "admin/packages.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = WebUtil.trim(req.getParameter("action"));
        try {
            if ("delete".equals(action)) {
                packageDAO.delete(WebUtil.parseInt(req.getParameter("id"), 0));
                WebUtil.flash(req, "success", "Đã xóa gói.");
            } else {
                PremiumPackage p = new PremiumPackage();
                p.setId(WebUtil.parseInt(req.getParameter("id"), 0));
                p.setName(WebUtil.trim(req.getParameter("name")));
                String desc = WebUtil.trim(req.getParameter("description"));
                p.setDescription(desc.isEmpty() ? null : desc);
                p.setPrice(WebUtil.parseLong(req.getParameter("price"), -1));
                p.setDurationDays(WebUtil.parseInt(req.getParameter("durationDays"), 0));
                p.setActive(req.getParameter("active") != null);

                if (p.getName().isEmpty() || p.getName().length() > 100) {
                    WebUtil.flash(req, "error", "Tên gói không hợp lệ.");
                } else if (desc.length() > 255) {
                    WebUtil.flash(req, "error", "Mô tả tối đa 255 ký tự.");
                } else if (p.getPrice() < 0 || p.getDurationDays() <= 0 || p.getDurationDays() > 3650) {
                    WebUtil.flash(req, "error", "Giá phải ≥ 0 và thời hạn từ 1 đến 3650 ngày.");
                } else if (p.getId() > 0) {
                    packageDAO.update(p);
                    WebUtil.flash(req, "success", "Đã cập nhật gói.");
                } else {
                    packageDAO.insert(p);
                    WebUtil.flash(req, "success", "Đã thêm gói mới.");
                }
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        WebUtil.redirect(req, resp, "/admin/packages");
    }
}
