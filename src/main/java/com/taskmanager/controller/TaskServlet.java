package com.taskmanager.controller;

import com.taskmanager.dao.CategoryDAO;
import com.taskmanager.dao.TaskDAO;
import com.taskmanager.model.Task;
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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Set;

/**
 * Quản lý công việc (Task).
 * GET  /tasks                 danh sách + lọc (category, status, q)
 * GET  /tasks?action=new      form thêm
 * GET  /tasks?action=edit&id= form sửa
 * POST /tasks action=save | delete | status
 */
@WebServlet("/tasks")
public class TaskServlet extends HttpServlet {

    private static final Set<String> STATUSES = Set.of("TODO", "IN_PROGRESS", "DONE");
    private static final Set<String> PRIORITIES = Set.of("LOW", "MEDIUM", "HIGH");

    private final TaskDAO taskDAO = new TaskDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = WebUtil.currentUser(req);
        String action = WebUtil.trim(req.getParameter("action"));
        try {
            req.setAttribute("categories", categoryDAO.findByUser(u.getId()));
            if ("new".equals(action) || "edit".equals(action)) {
                Task t;
                if ("edit".equals(action)) {
                    t = taskDAO.findById(WebUtil.parseInt(req.getParameter("id"), 0), u.getId());
                    if (t == null) {
                        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                        return;
                    }
                } else {
                    t = new Task();
                    t.setPriority("MEDIUM");
                    t.setStatus("TODO");
                    int cid = WebUtil.parseInt(req.getParameter("categoryId"), 0);
                    t.setCategoryId(cid > 0 ? cid : null);
                }
                req.setAttribute("task", t);
                WebUtil.forward(req, resp, "task/form.jsp");
                return;
            }

            String catParam = req.getParameter("category");
            Integer categoryId = (catParam == null || catParam.isEmpty()) ? null : WebUtil.parseInt(catParam, -1);
            String status = WebUtil.trim(req.getParameter("status"));
            if (!STATUSES.contains(status)) {
                status = "";
            }
            String q = WebUtil.trim(req.getParameter("q"));

            req.setAttribute("tasks", taskDAO.search(u.getId(), categoryId, status, q));
            req.setAttribute("taskCount", taskDAO.countByUser(u.getId()));
            req.setAttribute("maxTasks", PlanLimits.FREE_MAX_TASKS);
            req.setAttribute("fCategory", catParam == null ? "" : catParam);
            req.setAttribute("fStatus", status);
            req.setAttribute("fQ", q);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        WebUtil.forward(req, resp, "task/list.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = WebUtil.currentUser(req);
        String action = WebUtil.trim(req.getParameter("action"));
        int id = WebUtil.parseInt(req.getParameter("id"), 0);
        try {
            switch (action) {
                case "save":
                    if (!save(req, resp, u, id)) {
                        return; // đã forward lại form kèm lỗi
                    }
                    break;
                case "delete":
                    if (taskDAO.delete(id, u.getId())) {
                        WebUtil.flash(req, "success", "Đã xóa công việc.");
                    }
                    break;
                case "status":
                    String st = WebUtil.trim(req.getParameter("status"));
                    if (STATUSES.contains(st)) {
                        taskDAO.updateStatus(id, u.getId(), st);
                    }
                    break;
                default:
                    break;
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        String back = WebUtil.trim(req.getParameter("back"));
        WebUtil.redirect(req, resp, back.startsWith("/") && !back.startsWith("//") ? back : "/tasks");
    }

    /** @return true nếu lưu thành công */
    private boolean save(HttpServletRequest req, HttpServletResponse resp, User u, int id)
            throws SQLException, ServletException, IOException {
        Task t = new Task();
        t.setId(id);
        t.setUserId(u.getId());
        t.setTitle(WebUtil.trim(req.getParameter("title")));
        String desc = WebUtil.trim(req.getParameter("description"));
        t.setDescription(desc.isEmpty() ? null : desc);
        String pr = WebUtil.trim(req.getParameter("priority"));
        t.setPriority(PRIORITIES.contains(pr) ? pr : "MEDIUM");
        String st = WebUtil.trim(req.getParameter("status"));
        t.setStatus(STATUSES.contains(st) ? st : "TODO");

        int cid = WebUtil.parseInt(req.getParameter("categoryId"), 0);
        // Chỉ chấp nhận category thuộc về chính người dùng
        t.setCategoryId(cid > 0 && categoryDAO.findById(cid, u.getId()) != null ? cid : null);

        String error = null;
        String due = WebUtil.trim(req.getParameter("dueDate"));
        if (!due.isEmpty()) {
            try {
                t.setDueDate(LocalDate.parse(due));
            } catch (DateTimeParseException e) {
                error = "Ngày hết hạn không hợp lệ.";
            }
        }
        if (t.getTitle().isEmpty() || t.getTitle().length() > 200) {
            error = "Tiêu đề không được để trống (tối đa 200 ký tự).";
        }
        if (error == null && id == 0 && !u.isPremium()
                && taskDAO.countByUser(u.getId()) >= PlanLimits.FREE_MAX_TASKS) {
            error = "Gói Free chỉ lưu được tối đa " + PlanLimits.FREE_MAX_TASKS
                    + " công việc. Hãy xóa bớt hoặc nâng cấp Premium.";
        }
        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("task", t);
            req.setAttribute("categories", categoryDAO.findByUser(u.getId()));
            WebUtil.forward(req, resp, "task/form.jsp");
            return false;
        }

        if (id == 0) {
            taskDAO.insert(t);
            WebUtil.flash(req, "success", "Đã thêm công việc.");
        } else if (taskDAO.update(t)) {
            WebUtil.flash(req, "success", "Đã cập nhật công việc.");
        }
        return true;
    }
}
