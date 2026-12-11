package com.taskmanager.controller;

import com.taskmanager.dao.CategoryDAO;
import com.taskmanager.dao.TaskDAO;
import com.taskmanager.model.User;
import com.taskmanager.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.Map;

/** [PREMIUM] Thống kê năng suất. Được bảo vệ bởi PremiumFilter. */
@WebServlet("/statistics")
public class StatisticsServlet extends HttpServlet {

    private final TaskDAO taskDAO = new TaskDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = WebUtil.currentUser(req);
        try {
            Map<String, Integer> counts = taskDAO.countByStatus(u.getId());
            int total = counts.get("TOTAL");
            req.setAttribute("counts", counts);
            req.setAttribute("completionRate", total == 0 ? 0 : counts.get("DONE") * 100 / total);
            req.setAttribute("byPriority", taskDAO.countByPriority(u.getId()));
            Map<String, Integer> week = taskDAO.doneLast7Days(u.getId());
            req.setAttribute("week", week);
            req.setAttribute("weekMax", Math.max(1, Collections.max(week.values())));
            req.setAttribute("categories", categoryDAO.findByUser(u.getId()));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        WebUtil.forward(req, resp, "premium/statistics.jsp");
    }
}
