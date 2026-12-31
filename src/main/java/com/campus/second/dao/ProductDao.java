package com.campus.second.dao;

import com.campus.second.exception.DataAccessException;
import com.campus.second.model.Product;
import com.campus.second.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDao {

    public List<Product> listAll() {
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
        } catch (SQLException e) {
            throw new DataAccessException("查询商品列表失败", e);
        }
        return list;
    }

    public void insert(Product p) {
        String sql = "INSERT INTO products(name, price, category, seller, status) VALUES(?,?,?,?,'在售')";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setBigDecimal(2, p.getPrice());
            ps.setString(3, p.getCategory());
            ps.setString(4, p.getSeller());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("新增商品失败(name=" + p.getName() + ")", e);
        }
    }

    /** 在调用方事务内按 id 查询商品（不关闭外部传入的连接）；不存在返回 null */
    public Product findById(Connection conn, long productId) {
        String sql = "SELECT id, name, price, category, seller, status, created_at FROM products WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Product p = new Product();
                    p.setId(rs.getLong("id"));
                    p.setName(rs.getString("name"));
                    p.setPrice(rs.getBigDecimal("price"));
                    p.setCategory(rs.getString("category"));
                    p.setSeller(rs.getString("seller"));
                    p.setStatus(rs.getString("status"));
                    p.setCreatedAt(rs.getTimestamp("created_at"));
                    return p;
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询商品失败(productId=" + productId + ")", e);
        }
        return null;
    }

    public Product findById(long productId) {
        try (Connection conn = DBUtil.getConnection()) {
            return findById(conn, productId);
        } catch (SQLException e) {
            throw new DataAccessException("查询商品失败(productId=" + productId + ")", e);
        }
    }

    /** 业务规则: 举报核实通过后自动将商品置为"已下架"（在调用方事务内执行，不关闭外部连接） */
    public void markOffShelf(Connection conn, long productId) {
        String sql = "UPDATE products SET status='已下架' WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("商品下架失败(productId=" + productId + ")", e);
        }
    }

    public void markOffShelf(long productId) {
        try (Connection conn = DBUtil.getConnection()) {
            markOffShelf(conn, productId);
        } catch (SQLException e) {
            throw new DataAccessException("商品下架失败(productId=" + productId + ")", e);
        }
    }
}