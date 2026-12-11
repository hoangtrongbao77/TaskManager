package com.taskmanager.controller.admin;

import com.taskmanager.dao.WalletDAO;
import com.taskmanager.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** Admin duyệt / từ chối yêu cầu nạp tiền. */
@WebServlet("/admin/topups")
public class AdminTopUpServlet extends HttpServlet {

    private final WalletDAO walletDAO = new WalletDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("topups", walletDAO.findTopUps(null, null));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        WebUtil.forward(req, resp, "admin/topups.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = WebUtil.parseInt(req.getParameter("id"), 0);
        boolean approve = "approve".equals(req.getParameter("action"));
        try {
            if (walletDAO.processTopUp(id, WebUtil.currentUser(req).getId(), approve)) {
                WebUtil.flash(req, "success", (approve ? "Đã duyệt" : "Đã từ chối") + " yêu cầu #" + id + ".");
            } else {
                WebUtil.flash(req, "error", "Yêu cầu #" + id + " đã được xử lý trước đó.");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        WebUtil.redirect(req, resp, "/admin/topups");
    }
}
