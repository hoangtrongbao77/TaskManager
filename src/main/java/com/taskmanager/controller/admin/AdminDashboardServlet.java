package com.taskmanager.controller.admin;

import com.taskmanager.dao.UserDAO;
import com.taskmanager.dao.WalletDAO;
import com.taskmanager.model.Fmt;
import com.taskmanager.model.User;
import com.taskmanager.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/** Tổng quan cho Admin: doanh thu, người dùng, đơn hàng gần đây. */
@WebServlet("/admin")
public class AdminDashboardServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final WalletDAO walletDAO = new WalletDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<User> users = userDAO.findAll();
            req.setAttribute("users", users);
            req.setAttribute("premiumCount", users.stream().filter(User::isPremium).count());
            req.setAttribute("revenueText", Fmt.money(walletDAO.totalRevenue()));
            req.setAttribute("pendingCount", walletDAO.findTopUps(null, "PENDING").size());
            req.setAttribute("orders", walletDAO.findOrders(null));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        WebUtil.forward(req, resp, "admin/dashboard.jsp");
    }
}
