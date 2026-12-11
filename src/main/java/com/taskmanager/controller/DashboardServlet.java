package com.taskmanager.controller;

import com.taskmanager.dao.CategoryDAO;
import com.taskmanager.dao.TaskDAO;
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

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final TaskDAO taskDAO = new TaskDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = WebUtil.currentUser(req);
        try {
            req.setAttribute("counts", taskDAO.countByStatus(u.getId()));
            req.setAttribute("upcoming", taskDAO.findUpcoming(u.getId(), 7));
            req.setAttribute("categories", categoryDAO.findByUser(u.getId()));
            req.setAttribute("maxTasks", PlanLimits.FREE_MAX_TASKS);
            req.setAttribute("maxCategories", PlanLimits.FREE_MAX_CATEGORIES);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        WebUtil.forward(req, resp, "dashboard.jsp");
    }
}
