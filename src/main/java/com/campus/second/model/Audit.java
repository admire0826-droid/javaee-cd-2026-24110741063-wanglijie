package com.campus.second.model;

import java.sql.Timestamp;

public class Audit {
    private Long id;
    private Long reportId;
    private String action;
    private String result;
    private String operator;
    private Timestamp createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getReportId() { return reportId; }
    public void setReportId(Long reportId) { this.reportId = reportId; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
