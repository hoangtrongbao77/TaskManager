package com.taskmanager.dao;

import com.taskmanager.model.Category;
import com.taskmanager.util.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Mọi truy vấn đều lọc theo user_id để người dùng chỉ thấy dữ liệu của mình. */
public class CategoryDAO {

    private Category map(ResultSet rs) throws SQLException {
        Category c = new Category();
        c.setId(rs.getInt("id"));
        c.setUserId(rs.getInt("user_id"));
        c.setName(rs.getString("name"));
        c.setColor(rs.getString("color"));
        c.setDescription(rs.getString("description"));
        return c;
    }

    /** Danh sách danh mục kèm số task / số task đã xong */
    public List<Category> findByUser(int userId) throws SQLException {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT c.*, COUNT(t.id) AS task_count, "
                + "COALESCE(SUM(t.status = 'DONE'), 0) AS done_count "
                + "FROM categories c LEFT JOIN tasks t ON t.category_id = c.id "
                + "WHERE c.user_id = ? GROUP BY c.id ORDER BY c.name";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Category c = map(rs);
                    c.setTaskCount(rs.getInt("task_count"));
                    c.setDoneCount(rs.getInt("done_count"));
                    list.add(c);
                }
            }
        }
        return list;
    }

    public Category findById(int id, int userId) throws SQLException {
        String sql = "SELECT * FROM categories WHERE id = ? AND user_id = ?";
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
        String sql = "SELECT COUNT(*) FROM categories WHERE user_id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public boolean nameExists(int userId, String name, int excludeId) throws SQLException {
        String sql = "SELECT 1 FROM categories WHERE user_id = ? AND name = ? AND id <> ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, name);
            ps.setInt(3, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void insert(Category c) throws SQLException {
        String sql = "INSERT INTO categories (user_id, name, color, description) VALUES (?, ?, ?, ?)";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getUserId());
            ps.setString(2, c.getName());
            ps.setString(3, c.getColor());
            ps.setString(4, c.getDescription());
            ps.executeUpdate();
        }
    }

    public boolean update(Category c) throws SQLException {
        String sql = "UPDATE categories SET name = ?, color = ?, description = ? WHERE id = ? AND user_id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getColor());
            ps.setString(3, c.getDescription());
            ps.setInt(4, c.getId());
            ps.setInt(5, c.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

    /** Xóa danh mục: các task bên trong chuyển thành "Chưa phân loại" (ON DELETE SET NULL) */
    public boolean delete(int id, int userId) throws SQLException {
        String sql = "DELETE FROM categories WHERE id = ? AND user_id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }
}
