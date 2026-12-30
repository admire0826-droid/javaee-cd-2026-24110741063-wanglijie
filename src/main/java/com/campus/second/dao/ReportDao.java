package com.campus.second.dao;

import com.campus.second.exception.DataAccessException;
import com.campus.second.model.Report;
import com.campus.second.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReportDao {

    public List<Report> listAll() {
        String sql = "SELECT id, target_type, target_id, reason, reporter, status, created_at FROM reports ORDER BY id";
        List<Report> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Report r = new Report();
                r.setId(rs.getLong("id"));
                r.setTargetType(rs.getString("target_type"));
                r.setTargetId(rs.getLong("target_id"));
                r.setReason(rs.getString("reason"));
                r.setReporter(rs.getString("reporter"));
                r.setStatus(rs.getString("status"));
                r.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(r);
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询举报列表失败", e);
        }
        return list;
    }

    /** 在调用方事务内查询举报（不关闭外部传入的连接） */
    public Report findById(Connection conn, long id) {
        String sql = "SELECT id, target_type, target_id, reason, reporter, status FROM reports WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Report r = new Report();
                    r.setId(rs.getLong("id"));
                    r.setTargetType(rs.getString("target_type"));
                    r.setTargetId(rs.getLong("target_id"));
                    r.setReason(rs.getString("reason"));
                    r.setReporter(rs.getString("reporter"));
                    r.setStatus(rs.getString("status"));
                    return r;
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询举报失败(reportId=" + id + ")", e);
        }
        return null;
    }

    public Report findById(long id) {
        try (Connection conn = DBUtil.getConnection()) {
            return findById(conn, id);
        } catch (SQLException e) {
            throw new DataAccessException("查询举报失败(reportId=" + id + ")", e);
        }
    }

    /** 在调用方事务内把举报标记为已处理（不关闭外部传入的连接） */
    public void markProcessed(Connection conn, long reportId) {
        String sql = "UPDATE reports SET status='已处理' WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, reportId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("更新举报状态失败(reportId=" + reportId + ")", e);
        }
    }

    public void markProcessed(long reportId) {
        try (Connection conn = DBUtil.getConnection()) {
            markProcessed(conn, reportId);
        } catch (SQLException e) {
            throw new DataAccessException("更新举报状态失败(reportId=" + reportId + ")", e);
        }
    }
}