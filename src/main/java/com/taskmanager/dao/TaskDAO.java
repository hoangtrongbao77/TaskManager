package com.taskmanager.dao;

import com.taskmanager.model.Task;
import com.taskmanager.util.DBContext;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TaskDAO {

    private static final String SELECT = "SELECT t.*, c.name AS category_name, c.color AS category_color "
            + "FROM tasks t LEFT JOIN categories c ON c.id = t.category_id ";

    /** Giữ nguyên thời điểm hoàn thành cũ; xóa nếu task bị mở lại */
    private static final String COMPLETED_AT =
            "CASE WHEN status = 'DONE' THEN COALESCE(completed_at, NOW()) ELSE NULL END";

    private Task map(ResultSet rs) throws SQLException {
        Task t = new Task();
        t.setId(rs.getInt("id"));
        t.setUserId(rs.getInt("user_id"));
        int cid = rs.getInt("category_id");
        t.setCategoryId(rs.wasNull() ? null : cid);
        t.setCategoryName(rs.getString("category_name"));
        t.setCategoryColor(rs.getString("category_color"));
        t.setTitle(rs.getString("title"));
        t.setDescription(rs.getString("description"));
        t.setPriority(rs.getString("priority"));
        t.setStatus(rs.getString("status"));
        Date d = rs.getDate("due_date");
        t.setDueDate(d == null ? null : d.toLocalDate());
        Timestamp c = rs.getTimestamp("created_at");
        t.setCreatedAt(c == null ? null : c.toLocalDateTime());
        Timestamp u = rs.getTimestamp("updated_at");
        t.setUpdatedAt(u == null ? null : u.toLocalDateTime());
        return t;
    }

    /**
     * Tìm kiếm / lọc task.
     * @param categoryId null = tất cả, 0 = chưa phân loại
     * @param status     null/"" = tất cả
     * @param keyword    tìm trong tiêu đề, mô tả
     */
    public List<Task> search(int userId, Integer categoryId, String status, String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE t.user_id = ? ");
        List<Object> params = new ArrayList<>();
        params.add(userId);
        if (categoryId != null) {
            if (categoryId == 0) {
                sql.append("AND t.category_id IS NULL ");
            } else {
                sql.append("AND t.category_id = ? ");
                params.add(categoryId);
            }
        }
        if (status != null && !status.isEmpty()) {
            sql.append("AND t.status = ? ");
            params.add(status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            sql.append("AND (t.title LIKE ? OR t.description LIKE ?) ");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        sql.append("ORDER BY FIELD(t.status,'IN_PROGRESS','TODO','DONE'), ")
           .append("t.due_date IS NULL, t.due_date, FIELD(t.priority,'HIGH','MEDIUM','LOW'), t.id DESC");

        List<Task> list = new ArrayList<>();
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    /** Task chưa xong có hạn trong N ngày tới (kể cả đã quá hạn) */
    public List<Task> findUpcoming(int userId, int days) throws SQLException {
        String sql = SELECT + "WHERE t.user_id = ? AND t.status <> 'DONE' AND t.due_date IS NOT NULL "
                + "AND t.due_date <= DATE_ADD(CURDATE(), INTERVAL ? DAY) ORDER BY t.due_date LIMIT 10";
        List<Task> list = new ArrayList<>();
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, days);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    public Task findById(int id, int userId) throws SQLException {
        String sql = SELECT + "WHERE t.id = ? AND t.user_id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int countByUser(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM tasks WHERE user_id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Đếm theo trạng thái: TODO, IN_PROGRESS, DONE, OVERDUE, TOTAL */
    public Map<String, Integer> countByStatus(int userId) throws SQLException {
        Map<String, Integer> m = new LinkedHashMap<>();
        String sql = "SELECT COUNT(*) AS total, "
                + "COALESCE(SUM(status='TODO'),0) AS todo, "
                + "COALESCE(SUM(status='IN_PROGRESS'),0) AS in_progress, "
                + "COALESCE(SUM(status='DONE'),0) AS done, "
                + "COALESCE(SUM(status<>'DONE' AND due_date < CURDATE()),0) AS overdue "
                + "FROM tasks WHERE user_id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                m.put("TOTAL", rs.getInt("total"));
                m.put("TODO", rs.getInt("todo"));
                m.put("IN_PROGRESS", rs.getInt("in_progress"));
                m.put("DONE", rs.getInt("done"));
                m.put("OVERDUE", rs.getInt("overdue"));
            }
        }
        return m;
    }

    /** Thống kê theo độ ưu tiên (dùng cho trang Premium) */
    public Map<String, Integer> countByPriority(int userId) throws SQLException {
        Map<String, Integer> m = new LinkedHashMap<>();
        m.put("HIGH", 0);
        m.put("MEDIUM", 0);
        m.put("LOW", 0);
        String sql = "SELECT priority, COUNT(*) FROM tasks WHERE user_id = ? GROUP BY priority";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    m.put(rs.getString(1), rs.getInt(2));
                }
            }
        }
        return m;
    }

    /** Số task hoàn thành trong 7 ngày gần nhất, key = dd/MM */
    public Map<String, Integer> doneLast7Days(int userId) throws SQLException {
        Map<String, Integer> m = new LinkedHashMap<>();
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.format.DateTimeFormatter f = java.time.format.DateTimeFormatter.ofPattern("dd/MM");
        for (int i = 6; i >= 0; i--) {
            m.put(today.minusDays(i).format(f), 0);
        }
        String sql = "SELECT DATE(completed_at) d, COUNT(*) FROM tasks WHERE user_id = ? AND status = 'DONE' "
                + "AND completed_at >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) GROUP BY DATE(completed_at)";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String key = rs.getDate(1).toLocalDate().format(f);
                    if (m.containsKey(key)) {
                        m.put(key, rs.getInt(2));
                    }
                }
            }
        }
        return m;
    }

    public void insert(Task t) throws SQLException {
        String sql = "INSERT INTO tasks (user_id, category_id, title, description, priority, status, due_date, completed_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, CASE WHEN ? = 'DONE' THEN NOW() END)";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, t.getUserId());
            fill(ps, t, 2);
            ps.setString(8, t.getStatus());
            ps.executeUpdate();
        }
    }

    public boolean update(Task t) throws SQLException {
        String sql = "UPDATE tasks SET category_id = ?, title = ?, description = ?, priority = ?, "
                + "status = ?, due_date = ?, completed_at = " + COMPLETED_AT + " WHERE id = ? AND user_id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, t, 1);
            ps.setInt(7, t.getId());
            ps.setInt(8, t.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

    private void fill(PreparedStatement ps, Task t, int i) throws SQLException {
        if (t.getCategoryId() == null) {
            ps.setNull(i, Types.INTEGER);
        } else {
            ps.setInt(i, t.getCategoryId());
        }
        ps.setString(i + 1, t.getTitle());
        ps.setString(i + 2, t.getDescription());
        ps.setString(i + 3, t.getPriority());
        ps.setString(i + 4, t.getStatus());
        if (t.getDueDate() == null) {
            ps.setNull(i + 5, Types.DATE);
        } else {
            ps.setDate(i + 5, Date.valueOf(t.getDueDate()));
        }
    }

    public boolean updateStatus(int id, int userId, String status) throws SQLException {
        // MySQL gán từ trái sang phải: status đã mang giá trị mới khi tính completed_at
        String sql = "UPDATE tasks SET status = ?, completed_at = " + COMPLETED_AT + " WHERE id = ? AND user_id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.setInt(3, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id, int userId) throws SQLException {
        String sql = "DELETE FROM tasks WHERE id = ? AND user_id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }
}
