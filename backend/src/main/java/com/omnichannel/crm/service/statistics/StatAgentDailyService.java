package com.omnichannel.crm.service.statistics;

import com.baomidou.mybatisplus.extension.service.IService;
import com.omnichannel.crm.entity.statistics.StatAgentDaily;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StatAgentDailyService extends IService<StatAgentDaily> {

    List<Map<String, Object>> getRanking(Map<String, Object> params);

    Map<String, Object> getWorkStatusDistribution(Long userId, LocalDate startDate, LocalDate endDate);

    Map<String, Object> getEfficiencyComparison(List<Long> userIds, LocalDate startDate, LocalDate endDate);

    List<Map<String, Object>> getTrend(Long userId, String granularity, LocalDate startDate, LocalDate endDate);

    byte[] export(Map<String, Object> params);
}
