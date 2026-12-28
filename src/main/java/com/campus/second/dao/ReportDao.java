package com.campus.second.dao;

import com.campus.second.model.Report;
import com.campus.second.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ReportDao {

    public List<Report> listAll() throws Exception {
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
        }
        return list;
    }

    /** 在调用方事务内查询举报（不关闭外部传入的连接） */
    public Report findById(Connection conn, long id) throws Exception {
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
        }
        return null;
    }

    public Report findById(long id) throws Exception {
        try (Connection conn = DBUtil.getConnection()) {
            return findById(conn, id);
        }
    }

    /** 在调用方事务内把举报标记为已处理（不关闭外部传入的连接） */
    public void markProcessed(Connection conn, long reportId) throws Exception {
        String sql = "UPDATE reports SET status='已处理' WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, reportId);
            ps.executeUpdate();
        }
    }

    public void markProcessed(long reportId) throws Exception {
        try (Connection conn = DBUtil.getConnection()) {
            markProcessed(conn, reportId);
        }
    }
}