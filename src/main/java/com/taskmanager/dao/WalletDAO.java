package com.taskmanager.dao;

import com.taskmanager.model.Order;
import com.taskmanager.model.PremiumPackage;
import com.taskmanager.model.TopUpRequest;
import com.taskmanager.model.WalletTransaction;
import com.taskmanager.util.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Chức năng THANH TOÁN bằng ví ảo:
 *  1. Người dùng tạo yêu cầu nạp tiền  -> topup_requests (PENDING)
 *  2. Admin duyệt                      -> cộng số dư + ghi wallet_transactions
 *  3. Người dùng mua gói Premium       -> trừ số dư + tạo orders + gia hạn premium_until
 * Bước 2 và 3 chạy trong 1 transaction JDBC (commit/rollback) để không sai lệch tiền.
 */
public class WalletDAO {

    /** Kết quả mua gói */
    public enum PurchaseResult { SUCCESS, INSUFFICIENT_BALANCE, PACKAGE_NOT_FOUND }

    // ---------------------------------------------------------------- Nạp tiền

    public void createTopUp(int userId, long amount, String note) throws SQLException {
        String sql = "INSERT INTO topup_requests (user_id, amount, note) VALUES (?, ?, ?)";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setLong(2, amount);
            ps.setString(3, note);
            ps.executeUpdate();
        }
    }

    public int countPendingTopUps(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM topup_requests WHERE user_id = ? AND status = 'PENDING'";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** userId = null: lấy của tất cả (cho admin) ; status = null: mọi trạng thái */
    public List<TopUpRequest> findTopUps(Integer userId, String status) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT r.*, u.username FROM topup_requests r JOIN users u ON u.id = r.user_id WHERE 1=1 ");
        if (userId != null) {
            sql.append("AND r.user_id = ? ");
        }
        if (status != null) {
            sql.append("AND r.status = ? ");
        }
        sql.append("ORDER BY r.status = 'PENDING' DESC, r.created_at DESC LIMIT 100");
        List<TopUpRequest> list = new ArrayList<>();
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int i = 1;
            if (userId != null) {
                ps.setInt(i++, userId);
            }
            if (status != null) {
                ps.setString(i, status);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TopUpRequest r = new TopUpRequest();
                    r.setId(rs.getInt("id"));
                    r.setUserId(rs.getInt("user_id"));
                    r.setUsername(rs.getString("username"));
                    r.setAmount(rs.getLong("amount"));
                    r.setNote(rs.getString("note"));
                    r.setStatus(rs.getString("status"));
                    r.setCreatedAt(toLdt(rs.getTimestamp("created_at")));
                    r.setProcessedAt(toLdt(rs.getTimestamp("processed_at")));
                    list.add(r);
                }
            }
        }
        return list;
    }

    /** Admin duyệt / từ chối. Trả về false nếu yêu cầu không còn ở trạng thái PENDING. */
    public boolean processTopUp(int requestId, int adminId, boolean approve) throws SQLException {
        try (Connection con = DBContext.getConnection()) {
            con.setAutoCommit(false);
            try {
                // Khóa dòng yêu cầu để tránh duyệt 2 lần
                long amount;
                int userId;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT user_id, amount FROM topup_requests WHERE id = ? AND status = 'PENDING' FOR UPDATE")) {
                    ps.setInt(1, requestId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                        userId = rs.getInt(1);
                        amount = rs.getLong(2);
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE topup_requests SET status = ?, processed_at = NOW(), processed_by = ? WHERE id = ?")) {
                    ps.setString(1, approve ? "APPROVED" : "REJECTED");
                    ps.setInt(2, adminId);
                    ps.setInt(3, requestId);
                    ps.executeUpdate();
                }
                if (approve) {
                    long newBalance = lockBalance(con, userId) + amount;
                    setBalance(con, userId, newBalance);
                    addTransaction(con, userId, amount, "TOPUP", requestId, newBalance,
                            "Nạp tiền (yêu cầu #" + requestId + ")");
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // ---------------------------------------------------------------- Mua gói

    public PurchaseResult purchase(int userId, int packageId) throws SQLException {
        try (Connection con = DBContext.getConnection()) {
            con.setAutoCommit(false);
            try {
                PremiumPackage pkg = null;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT * FROM packages WHERE id = ? AND active = 1")) {
                    ps.setInt(1, packageId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            pkg = new PremiumPackage();
                            pkg.setId(rs.getInt("id"));
                            pkg.setName(rs.getString("name"));
                            pkg.setPrice(rs.getLong("price"));
                            pkg.setDurationDays(rs.getInt("duration_days"));
                        }
                    }
                }
                if (pkg == null) {
                    con.rollback();
                    return PurchaseResult.PACKAGE_NOT_FOUND;
                }

                // Khóa dòng user (SELECT ... FOR UPDATE) để tránh mua 2 lần cùng lúc
                LocalDateTime currentUntil;
                long balance;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT balance, premium_until FROM users WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        balance = rs.getLong(1);
                        currentUntil = toLdt(rs.getTimestamp(2));
                    }
                }
                if (balance < pkg.getPrice()) {
                    con.rollback();
                    return PurchaseResult.INSUFFICIENT_BALANCE;
                }

                // Nếu đang còn Premium thì cộng dồn thời hạn
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime from = (currentUntil != null && currentUntil.isAfter(now)) ? currentUntil : now;
                LocalDateTime until = from.plusDays(pkg.getDurationDays());
                long newBalance = balance - pkg.getPrice();

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE users SET balance = ?, premium_until = ? WHERE id = ?")) {
                    ps.setLong(1, newBalance);
                    ps.setTimestamp(2, Timestamp.valueOf(until));
                    ps.setInt(3, userId);
                    ps.executeUpdate();
                }

                int orderId;
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO orders (user_id, package_id, package_name, price, duration_days, premium_from, premium_until) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setInt(2, pkg.getId());
                    ps.setString(3, pkg.getName());
                    ps.setLong(4, pkg.getPrice());
                    ps.setInt(5, pkg.getDurationDays());
                    ps.setTimestamp(6, Timestamp.valueOf(from));
                    ps.setTimestamp(7, Timestamp.valueOf(until));
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        orderId = keys.getInt(1);
                    }
                }

                addTransaction(con, userId, -pkg.getPrice(), "PURCHASE", orderId, newBalance,
                        "Mua " + pkg.getName() + " (đơn #" + orderId + ")");
                con.commit();
                return PurchaseResult.SUCCESS;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public List<Order> findOrders(Integer userId) throws SQLException {
        String sql = "SELECT o.*, u.username FROM orders o JOIN users u ON u.id = o.user_id "
                + (userId != null ? "WHERE o.user_id = ? " : "") + "ORDER BY o.created_at DESC LIMIT 100";
        List<Order> list = new ArrayList<>();
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (userId != null) {
                ps.setInt(1, userId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = new Order();
                    o.setId(rs.getInt("id"));
                    o.setUserId(rs.getInt("user_id"));
                    o.setUsername(rs.getString("username"));
                    o.setPackageName(rs.getString("package_name"));
                    o.setPrice(rs.getLong("price"));
                    o.setDurationDays(rs.getInt("duration_days"));
                    o.setPremiumFrom(toLdt(rs.getTimestamp("premium_from")));
                    o.setPremiumUntil(toLdt(rs.getTimestamp("premium_until")));
                    o.setCreatedAt(toLdt(rs.getTimestamp("created_at")));
                    list.add(o);
                }
            }
        }
        return list;
    }

    public long totalRevenue() throws SQLException {
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COALESCE(SUM(price),0) FROM orders");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        }
    }

    public List<WalletTransaction> findTransactions(int userId) throws SQLException {
        String sql = "SELECT * FROM wallet_transactions WHERE user_id = ? ORDER BY created_at DESC, id DESC LIMIT 50";
        List<WalletTransaction> list = new ArrayList<>();
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    WalletTransaction w = new WalletTransaction();
                    w.setId(rs.getInt("id"));
                    w.setUserId(rs.getInt("user_id"));
                    w.setAmount(rs.getLong("amount"));
                    w.setType(rs.getString("type"));
                    w.setBalanceAfter(rs.getLong("balance_after"));
                    w.setDescription(rs.getString("description"));
                    w.setCreatedAt(toLdt(rs.getTimestamp("created_at")));
                    list.add(w);
                }
            }
        }
        return list;
    }

    // ---------------------------------------------------------------- helpers

    private long lockBalance(Connection con, int userId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT balance FROM users WHERE id = ? FOR UPDATE")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    private void setBalance(Connection con, int userId, long balance) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE users SET balance = ? WHERE id = ?")) {
            ps.setLong(1, balance);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    private void addTransaction(Connection con, int userId, long amount, String type, int refId,
            long balanceAfter, String desc) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO wallet_transactions (user_id, amount, type, ref_id, balance_after, description) "
                + "VALUES (?, ?, ?, ?, ?, ?)")) {
            ps.setInt(1, userId);
            ps.setLong(2, amount);
            ps.setString(3, type);
            ps.setInt(4, refId);
            ps.setLong(5, balanceAfter);
            ps.setString(6, desc);
            ps.executeUpdate();
        }
    }

    private static LocalDateTime toLdt(Timestamp t) {
        return t == null ? null : t.toLocalDateTime();
    }
}
