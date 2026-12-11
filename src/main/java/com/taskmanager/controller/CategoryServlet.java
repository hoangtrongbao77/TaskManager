package com.taskmanager.controller;

import com.taskmanager.dao.CategoryDAO;
import com.taskmanager.model.Category;
import com.taskmanager.model.User;
import com.taskmanager.util.PlanLimits;
import com.taskmanager.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** CRUD Category (danh mục công việc). */
@WebServlet("/categories")
public class CategoryServlet extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = WebUtil.currentUser(req);
        try {
            int editId = WebUtil.parseInt(req.getParameter("edit"), 0);
            if (editId > 0) {
                req.setAttribute("editing", categoryDAO.findById(editId, u.getId()));
            }
            req.setAttribute("categories", categoryDAO.findByUser(u.getId()));
            req.setAttribute("maxCategories", PlanLimits.FREE_MAX_CATEGORIES);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        WebUtil.forward(req, resp, "category/list.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = WebUtil.currentUser(req);
        String action = WebUtil.trim(req.getParameter("action"));
        try {
            switch (action) {
                case "create":
                case "update":
                    save(req, u, "update".equals(action));
                    break;
                case "delete":
                    if (categoryDAO.delete(WebUtil.parseInt(req.getParameter("id"), 0), u.getId())) {
                        WebUtil.flash(req, "success", "Đã xóa danh mục. Các công việc bên trong chuyển sang \"Chưa phân loại\".");
                    }
                    break;
                default:
                    break;
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        WebUtil.redirect(req, resp, "/categories");
    }

    private void save(HttpServletRequest req, User u, boolean isUpdate) throws SQLException {
        Category c = new Category();
        c.setId(isUpdate ? WebUtil.parseInt(req.getParameter("id"), 0) : 0);
        c.setUserId(u.getId());
        c.setName(WebUtil.trim(req.getParameter("name")));
        String color = WebUtil.trim(req.getParameter("color"));
        c.setColor(color.matches("#[0-9a-fA-F]{6}") ? color : "#4f46e5");
        String desc = WebUtil.trim(req.getParameter("description"));
        c.setDescription(desc.isEmpty() ? null : desc);

        if (c.getName().isEmpty() || c.getName().length() > 100) {
            WebUtil.flash(req, "error", "Tên danh mục không được để trống (tối đa 100 ký tự).");
            return;
        }
        if (desc.length() > 255) {
            WebUtil.flash(req, "error", "Mô tả tối đa 255 ký tự.");
            return;
        }
        if (categoryDAO.nameExists(u.getId(), c.getName(), c.getId())) {
            WebUtil.flash(req, "error", "Bạn đã có danh mục tên \"" + c.getName() + "\".");
            return;
        }
        if (isUpdate) {
            categoryDAO.update(c);
            WebUtil.flash(req, "success", "Đã cập nhật danh mục.");
        } else {
            // Giới hạn gói Free
            if (!u.isPremium() && categoryDAO.countByUser(u.getId()) >= PlanLimits.FREE_MAX_CATEGORIES) {
                WebUtil.flash(req, "info", "Gói Free chỉ tạo được tối đa " + PlanLimits.FREE_MAX_CATEGORIES
                        + " danh mục. Nâng cấp Premium để không giới hạn!");
                return;
            }
            categoryDAO.insert(c);
            WebUtil.flash(req, "success", "Đã thêm danh mục.");
        }
    }
}
