package com.taskmanager.controller;

import com.taskmanager.dao.PackageDAO;
import com.taskmanager.dao.WalletDAO;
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

/** Trang bảng giá: liệt kê các "Product" (gói Premium) + lịch sử đơn hàng. */
@WebServlet("/premium")
public class PremiumServlet extends HttpServlet {

    private final PackageDAO packageDAO = new PackageDAO();
    private final WalletDAO walletDAO = new WalletDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = WebUtil.currentUser(req);
        try {
            req.setAttribute("packages", packageDAO.findAll(true));
            req.setAttribute("orders", walletDAO.findOrders(u.getId()));
            req.setAttribute("maxTasks", PlanLimits.FREE_MAX_TASKS);
            req.setAttribute("maxCategories", PlanLimits.FREE_MAX_CATEGORIES);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        WebUtil.forward(req, resp, "premium/pricing.jsp");
    }
}
