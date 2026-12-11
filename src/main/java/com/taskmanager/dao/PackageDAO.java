package com.taskmanager.dao;

import com.taskmanager.model.PremiumPackage;
import com.taskmanager.util.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** CRUD cho "Product" = gói Premium */
public class PackageDAO {

    private PremiumPackage map(ResultSet rs) throws SQLException {
        PremiumPackage p = new PremiumPackage();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getLong("price"));
        p.setDurationDays(rs.getInt("duration_days"));
        p.setActive(rs.getBoolean("active"));
        return p;
    }

    public List<PremiumPackage> findAll(boolean onlyActive) throws SQLException {
        List<PremiumPackage> list = new ArrayList<>();
        String sql = "SELECT * FROM packages " + (onlyActive ? "WHERE active = 1 " : "")
                + "ORDER BY duration_days, price";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public PremiumPackage findById(int id) throws SQLException {
        String sql = "SELECT * FROM packages WHERE id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void insert(PremiumPackage p) throws SQLException {
        String sql = "INSERT INTO packages (name, description, price, duration_days, active) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            ps.setLong(3, p.getPrice());
            ps.setInt(4, p.getDurationDays());
            ps.setBoolean(5, p.isActive());
            ps.executeUpdate();
        }
    }

    public void update(PremiumPackage p) throws SQLException {
        String sql = "UPDATE packages SET name = ?, description = ?, price = ?, duration_days = ?, active = ? WHERE id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            ps.setLong(3, p.getPrice());
            ps.setInt(4, p.getDurationDays());
            ps.setBoolean(5, p.isActive());
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        }
    }

    /** Xóa gói. Đơn hàng cũ vẫn giữ tên/giá nhờ lưu bản sao trong bảng orders. */
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM packages WHERE id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
