package com.campus.second.dao;

import com.campus.second.model.Audit;
import com.campus.second.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class AuditDao {

    public List<Audit> listAll() throws Exception {
        String sql = "SELECT id, report_id, action, result, operator, created_at FROM audits ORDER BY id DESC";
        List<Audit> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Audit a = new Audit();
                a.setId(rs.getLong("id"));
                a.setReportId(rs.getLong("report_id"));
                a.setAction(rs.getString("action"));
                a.setResult(rs.getString("result"));
                a.setOperator(rs.getString("operator"));
                a.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(a);
            }
        }
        return list;
    }

    /** 在调用方事务内插入审核流水（不关闭外部传入的连接） */
    public void insert(Connection conn, Audit a) throws Exception {
        String sql = "INSERT INTO audits(report_id, action, result, operator) VALUES(?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, a.getReportId());
            ps.setString(2, a.getAction());
            ps.setString(3, a.getResult());
            ps.setString(4, a.getOperator());
            ps.executeUpdate();
        }
    }

    public void insert(Audit a) throws Exception {
        try (Connection conn = DBUtil.getConnection()) {
            insert(conn, a);
        }
    }
}