package com.campus.second.dao;

import com.campus.second.model.Product;
import com.campus.second.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ProductDao {

    public List<Product> listAll() throws Exception {
        String sql = "SELECT id, name, price, category, seller, status, created_at FROM products ORDER BY id";
        List<Product> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Product p = new Product();
                p.setId(rs.getLong("id"));
                p.setName(rs.getString("name"));
                p.setPrice(rs.getBigDecimal("price"));
                p.setCategory(rs.getString("category"));
                p.setSeller(rs.getString("seller"));
                p.setStatus(rs.getString("status"));
                p.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(p);
            }
        }
        return list;
    }

    public void insert(Product p) throws Exception {
        String sql = "INSERT INTO products(name, price, category, seller, status) VALUES(?,?,?,?,'在售')";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setBigDecimal(2, p.getPrice());
            ps.setString(3, p.getCategory());
            ps.setString(4, p.getSeller());
            ps.executeUpdate();
        }
    }

    /** 业务规则: 举报核实通过后自动将商品置为"已下架"（在调用方事务内执行） */
    public void markOffShelf(Connection conn, long productId) throws Exception {
        String sql = "UPDATE products SET status='已下架' WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            ps.executeUpdate();
        }
    }

    public void markOffShelf(long productId) throws Exception {
        try (Connection conn = DBUtil.getConnection()) {
            markOffShelf(conn, productId);
        }
    }
}