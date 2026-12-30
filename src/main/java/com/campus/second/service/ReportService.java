package com.campus.second.service;

import com.campus.second.dao.ReportDao;
import com.campus.second.model.Report;

import java.util.List;

/** 举报服务：封装举报列表查询。 */
public class ReportService {

    public static final String STATUS_PENDING = "待处理";
    public static final String STATUS_PROCESSED = "已处理";

    private final ReportDao reportDao;

    public ReportService() {
        this(new ReportDao());
    }

    ReportService(ReportDao reportDao) {
        this.reportDao = reportDao;
    }

    public List<Report> listAll() {
        return reportDao.listAll();
    }
}