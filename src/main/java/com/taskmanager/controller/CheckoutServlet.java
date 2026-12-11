package com.taskmanager.controller;

import com.taskmanager.dao.PackageDAO;
import com.taskmanager.dao.WalletDAO;
import com.taskmanager.model.Fmt;
import com.taskmanager.model.PremiumPackage;
import com.taskmanager.model.User;
import com.taskmanager.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * THANH TOÁN gói Premium bằng số dư ví.
 * GET  /checkout?packageId=1  -> trang xác nhận đơn hàng
 * POST /checkout              -> trừ tiền, gia hạn Premium (WalletDAO.purchase)
 */
@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    private final PackageDAO packageDAO = new PackageDAO();
    private final WalletDAO walletDAO = new WalletDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = WebUtil.currentUser(req);
        try {
            PremiumPackage p = packageDAO.findById(WebUtil.parseInt(req.getParameter("packageId"), 0));
            if (p == null || !p.isActive()) {
                WebUtil.flash(req, "error", "Gói không tồn tại hoặc đã ngừng bán.");
                WebUtil.redirect(req, resp, "/premium");
                return;
            }
            LocalDateTime from = u.isPremium() ? u.getPremiumUntil() : LocalDateTime.now();
            req.setAttribute("pkg", p);
            req.setAttribute("newUntilText", Fmt.dateTime(from.plusDays(p.getDurationDays())));
            req.setAttribute("enough", u.getBalance() >= p.getPrice());
            req.setAttribute("balanceText", Fmt.money(u.getBalance()));
            req.setAttribute("afterText", Fmt.money(u.getBalance() - p.getPrice()));
            req.setAttribute("missingText", Fmt.money(p.getPrice() - u.getBalance()));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        WebUtil.forward(req, resp, "premium/checkout.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = WebUtil.currentUser(req);
        int packageId = WebUtil.parseInt(req.getParameter("packageId"), 0);
        try {
            switch (walletDAO.purchase(u.getId(), packageId)) {
                case SUCCESS:
                    WebUtil.flash(req, "success", "Thanh toán thành công! Tài khoản của bạn đã được nâng cấp Premium.");
                    WebUtil.redirect(req, resp, "/premium");
                    return;
                case INSUFFICIENT_BALANCE:
                    WebUtil.flash(req, "error", "Số dư không đủ. Vui lòng nạp thêm tiền vào ví.");
                    WebUtil.redirect(req, resp, "/wallet");
                    return;
                default:
                    WebUtil.flash(req, "error", "Gói không tồn tại hoặc đã ngừng bán.");
                    WebUtil.redirect(req, resp, "/premium");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
