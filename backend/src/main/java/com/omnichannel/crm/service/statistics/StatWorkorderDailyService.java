package com.omnichannel.crm.service.statistics;

import com.baomidou.mybatisplus.extension.service.IService;
import com.omnichannel.crm.entity.statistics.StatWorkorderDaily;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StatWorkorderDailyService extends IService<StatWorkorderDaily> {

    Map<String, Object> getWorkorderFunnel(Map<String, Object> params);

    Map<String, Object> getSlaCompliance(Map<String, Object> params);

    List<Map<String, Object>> getTypeDistribution(String dimension, LocalDate startDate, LocalDate endDate);

    Map<String, Object> getApprovalEfficiency(Map<String, Object> params);

    List<Map<String, Object>> getTrend(String granularity, LocalDate startDate, LocalDate endDate);
}
