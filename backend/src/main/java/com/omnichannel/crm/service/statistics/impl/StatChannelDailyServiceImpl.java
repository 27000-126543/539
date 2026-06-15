package com.omnichannel.crm.service.statistics.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.entity.statistics.StatChannelDaily;
import com.omnichannel.crm.mapper.statistics.StatChannelDailyMapper;
import com.omnichannel.crm.service.statistics.StatChannelDailyService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatChannelDailyServiceImpl extends ServiceImpl<StatChannelDailyMapper, StatChannelDaily>
        implements StatChannelDailyService {

    @Override
    public List<Map<String, Object>> getChannelTrend(String channelType, String granularity, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<StatChannelDaily> wrapper = new LambdaQueryWrapper<>();
        if (channelType != null) {
            wrapper.eq(StatChannelDaily::getChannelType, channelType);
        }
        if (startDate != null) {
            wrapper.ge(StatChannelDaily::getStatDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(StatChannelDaily::getStatDate, endDate);
        }
        wrapper.orderByAsc(StatChannelDaily::getStatDate);
        List<StatChannelDaily> list = this.list(wrapper);

        Map<String, List<StatChannelDaily>> groupedByChannel = list.stream()
                .collect(Collectors.groupingBy(StatChannelDaily::getChannelType));

        List<Map<String, Object>> result = new ArrayList<>();
        Set<String> allDates = list.stream()
                .map(s -> s.getStatDate().toString())
                .collect(Collectors.toCollection(LinkedHashSet::new));

        List<String> xAxisData = new ArrayList<>(allDates);

        for (Map.Entry<String, List<StatChannelDaily>> entry : groupedByChannel.entrySet()) {
            Map<String, StatChannelDaily> dateMap = entry.getValue().stream()
                    .collect(Collectors.toMap(s -> s.getStatDate().toString(), s -> s, (a, b) -> a));

            Map<String, Object> channelSeries = new LinkedHashMap<>();
            channelSeries.put("name", entry.getKey());
            channelSeries.put("type", "line");
            channelSeries.put("smooth", true);

            List<Integer> inboundData = new ArrayList<>();
            List<Integer> outboundData = new ArrayList<>();
            List<Integer> completedData = new ArrayList<>();

            for (String date : xAxisData) {
                StatChannelDaily stat = dateMap.get(date);
                inboundData.add(stat != null && stat.getInboundCount() != null ? stat.getInboundCount() : 0);
                outboundData.add(stat != null && stat.getOutboundCount() != null ? stat.getOutboundCount() : 0);
                completedData.add(stat != null && stat.getCompletedCount() != null ? stat.getCompletedCount() : 0);
            }

            channelSeries.put("inboundData", inboundData);
            channelSeries.put("outboundData", outboundData);
            channelSeries.put("completedData", completedData);
            result.add(channelSeries);
        }

        Map<String, Object> echartsOption = new LinkedHashMap<>();
        echartsOption.put("xAxis", buildXAxis(xAxisData));
        echartsOption.put("series", result);
        echartsOption.put("seriesTypes", Arrays.asList("呼入数", "呼出数", "完成数"));

        List<Map<String, Object>> trend = new ArrayList<>();
        trend.add(echartsOption);
        return trend;
    }

    @Override
    public List<Map<String, Object>> getChannelPieComparison(LocalDate startDate, LocalDate endDate, String metric) {
        LambdaQueryWrapper<StatChannelDaily> wrapper = new LambdaQueryWrapper<>();
        if (startDate != null) {
            wrapper.ge(StatChannelDaily::getStatDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(StatChannelDaily::getStatDate, endDate);
        }
        List<StatChannelDaily> list = this.list(wrapper);

        Map<String, Integer> channelMetricMap = new LinkedHashMap<>();
        for (StatChannelDaily s : list) {
            int value;
            switch (metric != null ? metric : "completedCount") {
                case "inboundCount":
                    value = s.getInboundCount() != null ? s.getInboundCount() : 0;
                    break;
                case "outboundCount":
                    value = s.getOutboundCount() != null ? s.getOutboundCount() : 0;
                    break;
                case "queuingCount":
                    value = s.getQueuingCount() != null ? s.getQueuingCount() : 0;
                    break;
                default:
                    value = s.getCompletedCount() != null ? s.getCompletedCount() : 0;
            }
            channelMetricMap.merge(s.getChannelType(), channelMetricMap.getOrDefault(s.getChannelType(), 0) + value);
        }

        List<Map<String, Object>> pieData = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : channelMetricMap.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", entry.getKey());
            item.put("value", entry.getValue());
            pieData.add(item);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("series", Collections.singletonList(buildPieSeries(metric, pieData)));
        result.put("legend", new ArrayList<>(channelMetricMap.keySet()));
        result.put("tooltip", buildPieTooltip());
        List<Map<String, Object>> resultList = new ArrayList<>();
        resultList.add(result);
        return resultList;
    }

    private Map<String, Object> buildPieSeries(String name, List<Map<String, Object>> data) {
        Map<String, Object> series = new LinkedHashMap<>();
        series.put("name", name);
        series.put("type", "pie");
        series.put("radius", Arrays.asList("40%", "70%"));
        series.put("data", data);
        series.put("roseType", "area");
        return series;
    }

    private Map<String, Object> buildPieTooltip() {
        Map<String, Object> tooltip = new LinkedHashMap<>();
        tooltip.put("trigger", "item");
        tooltip.put("formatter", "{a} <br/>{b}: {c} ({d}%)");
        return tooltip;
    }

    @Override
    public Map<String, Object> getChannelComparison(LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<StatChannelDaily> wrapper = new LambdaQueryWrapper<>();
        if (startDate != null) {
            wrapper.ge(StatChannelDaily::getStatDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(StatChannelDaily::getStatDate, endDate);
        }
        List<StatChannelDaily> list = this.list(wrapper);

        Map<String, Map<String, Object>> channelStats = new LinkedHashMap<>();
        for (StatChannelDaily s : list) {
            String key = s.getChannelType();
            if (!channelStats.containsKey(key)) {
                Map<String, Object> cs = new LinkedHashMap<>();
                cs.put("channelType", key);
                cs.put("inboundCount", 0);
                cs.put("outboundCount", 0);
                cs.put("queuingCount", 0);
                cs.put("completedCount", 0);
                cs.put("timeoutCount", 0);
                cs.put("avgResponseTime", 0);
                cs.put("avgHandleTime", 0);
                cs.put("count", 0);
                cs.put("totalSatisfaction", java.math.BigDecimal.ZERO);
                channelStats.put(key, cs);
            }
            Map<String, Object> cs = channelStats.get(key);
            cs.put("inboundCount", (int) cs.get("inboundCount") + (s.getInboundCount() != null ? s.getInboundCount() : 0));
            cs.put("outboundCount", (int) cs.get("outboundCount") + (s.getOutboundCount() != null ? s.getOutboundCount() : 0));
            cs.put("queuingCount", (int) cs.get("queuingCount") + (s.getQueuingCount() != null ? s.getQueuingCount() : 0));
            cs.put("completedCount", (int) cs.get("completedCount") + (s.getCompletedCount() != null ? s.getCompletedCount() : 0));
            cs.put("timeoutCount", (int) cs.get("timeoutCount") + (s.getTimeoutCount() != null ? s.getTimeoutCount() : 0));
            cs.put("avgResponseTime", (int) cs.get("avgResponseTime") + (s.getAvgResponseTime() != null ? s.getAvgResponseTime() : 0));
            cs.put("avgHandleTime", (int) cs.get("avgHandleTime") + (s.getAvgHandleTime() != null ? s.getAvgHandleTime() : 0));
            cs.put("count", (int) cs.get("count") + 1);
            if (s.getSatisfactionScore() != null) {
                cs.put("totalSatisfaction", ((java.math.BigDecimal) cs.get("totalSatisfaction")).add(s.getSatisfactionScore()));
            }
        }

        List<Map<String, Object>> comparisonList = new ArrayList<>();
        for (Map<String, Object> cs : channelStats.values()) {
            int count = (int) cs.get("count");
            if (count > 0) {
                cs.put("avgResponseTime", (int) cs.get("avgResponseTime") / count);
                cs.put("avgHandleTime", (int) cs.get("avgHandleTime") / count);
                java.math.BigDecimal totalSat = (java.math.BigDecimal) cs.get("totalSatisfaction");
                cs.put("avgSatisfaction", count > 0 ? totalSat.divide(new java.math.BigDecimal(count), 2, java.math.RoundingMode.HALF_UP) : java.math.BigDecimal.ZERO);
            }
            cs.remove("count");
            cs.remove("totalSatisfaction");
            comparisonList.add(cs);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("comparison", comparisonList);
        result.put("columns", Arrays.asList("渠道类型", "呼入数", "呼出数", "排队数", "完成数", "超时数", "平均响应", "平均处理", "满意度"));
        return result;
    }

    private Map<String, Object> buildXAxis(List<String> data) {
        Map<String, Object> xAxis = new LinkedHashMap<>();
        xAxis.put("type", "category");
        xAxis.put("data", data);
        return xAxis;
    }

    @Override
    public byte[] export(Map<String, Object> params) {
        return new byte[0];
    }
}
