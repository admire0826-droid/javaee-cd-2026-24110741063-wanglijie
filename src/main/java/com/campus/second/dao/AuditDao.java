package com.campus.second.dao;

import com.campus.second.exception.DataAccessException;
import com.campus.second.model.Audit;
import com.campus.second.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AuditDao {

    public List<Audit> listAll() {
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
        } catch (SQLException e) {
            throw new DataAccessException("查询审核流水列表失败", e);
        }
        return list;
    }

    /** 在调用方事务内插入审核流水（不关闭外部传入的连接，异常交由 Service 层统一回滚） */
    public void insert(Connection conn, Audit a) {
        String sql = "INSERT INTO audits(report_id, action, result, operator) VALUES(?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, a.getReportId());
            ps.setString(2, a.getAction());
            ps.setString(3, a.getResult());
            ps.setString(4, a.getOperator());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("写入审核流水失败(reportId=" + a.getReportId() + ")", e);
        }
    }

    public void insert(Audit a) {
        try (Connection conn = DBUtil.getConnection()) {
            insert(conn, a);
        } catch (SQLException e) {
            throw new DataAccessException("写入审核流水失败(reportId=" + a.getReportId() + ")", e);
        }
    }
}