package com.omnichannel.crm.service.statistics;

import java.util.List;
import java.util.Map;

public interface ReportService {

    Map<String, Object> getCrossDimensionReport(String reportType, List<String> dimensions, List<String> metrics, Map<String, Object> filters);

    Map<String, Object> getDataDrillDown(String reportType, String dimension, Map<String, Object> filters);

    byte[] exportReport(String reportType, Map<String, Object> params);

    Map<String, Object> getDashboardData();

    Map<String, Object> getCustomerReport(Map<String, Object> params);

    Map<String, Object> getMarketingReport(Map<String, Object> params);
}
