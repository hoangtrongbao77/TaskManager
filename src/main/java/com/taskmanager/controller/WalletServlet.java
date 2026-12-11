package com.taskmanager.controller;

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

/** Ví: xem số dư, lịch sử giao dịch, gửi yêu cầu nạp tiền. */
@WebServlet("/wallet")
public class WalletServlet extends HttpServlet {

    public static final long MIN_TOPUP = 10_000;
    public static final long MAX_TOPUP = 10_000_000;
    private static final int MAX_PENDING = 3;

    private final WalletDAO walletDAO = new WalletDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = WebUtil.currentUser(req);
        try {
            req.setAttribute("balanceText", Fmt.money(u.getBalance()));
            req.setAttribute("topups", walletDAO.findTopUps(u.getId(), null));
            req.setAttribute("transactions", walletDAO.findTransactions(u.getId()));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        WebUtil.forward(req, resp, "wallet/wallet.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = WebUtil.currentUser(req);
        long amount = WebUtil.parseLong(req.getParameter("amount"), 0);
        String note = WebUtil.trim(req.getParameter("note"));
        if (note.length() > 255) {
            note = note.substring(0, 255);
        }
        try {
            if (amount < MIN_TOPUP || amount > MAX_TOPUP) {
                WebUtil.flash(req, "error", "Số tiền nạp phải từ " + Fmt.money(MIN_TOPUP) + " đến " + Fmt.money(MAX_TOPUP) + ".");
            } else if (walletDAO.countPendingTopUps(u.getId()) >= MAX_PENDING) {
                WebUtil.flash(req, "error", "Bạn đang có " + MAX_PENDING + " yêu cầu chờ duyệt, vui lòng đợi admin xử lý.");
            } else {
                walletDAO.createTopUp(u.getId(), amount, note.isEmpty() ? null : note);
                WebUtil.flash(req, "success", "Đã gửi yêu cầu nạp " + Fmt.money(amount) + ". Số dư sẽ được cộng khi admin duyệt.");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        WebUtil.redirect(req, resp, "/wallet");
    }
}
