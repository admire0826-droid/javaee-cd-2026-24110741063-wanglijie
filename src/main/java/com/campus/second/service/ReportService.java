package com.campus.second.service;

import com.campus.second.dao.ReportDao;
import com.campus.second.model.Report;

import java.util.List;

/** 举报服务：封装举报列表查询。 */
public class ReportService {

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