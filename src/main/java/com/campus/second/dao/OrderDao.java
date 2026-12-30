package com.campus.second.dao;

import com.campus.second.exception.DataAccessException;
import com.campus.second.model.Order;
import com.campus.second.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {

    public List<Order> listAll() {
        String sql = "SELECT o.id, o.product_id, p.name AS product_name, o.buyer, o.amount, o.status, o.created_at " +
                     "FROM orders o LEFT JOIN products p ON o.product_id = p.id ORDER BY o.id";
        List<Order> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Order o = new Order();
                o.setId(rs.getLong("id"));
                o.setProductId(rs.getLong("product_id"));
                o.setProductName(rs.getString("product_name"));
                o.setBuyer(rs.getString("buyer"));
                o.setAmount(rs.getBigDecimal("amount"));
                o.setStatus(rs.getString("status"));
                o.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(o);
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询订单列表失败", e);
        }
        return list;
    }
}