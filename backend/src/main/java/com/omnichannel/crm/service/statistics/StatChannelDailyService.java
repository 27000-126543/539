package com.omnichannel.crm.service.statistics;

import com.baomidou.mybatisplus.extension.service.IService;
import com.omnichannel.crm.entity.statistics.StatChannelDaily;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StatChannelDailyService extends IService<StatChannelDaily> {

    List<Map<String, Object>> getChannelTrend(String channelType, String granularity, LocalDate startDate, LocalDate endDate);

    List<Map<String, Object>> getChannelPieComparison(LocalDate startDate, LocalDate endDate, String metric);

    Map<String, Object> getChannelComparison(LocalDate startDate, LocalDate endDate);

    byte[] export(Map<String, Object> params);
}
