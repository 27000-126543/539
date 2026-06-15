package com.omnichannel.crm.service.statistics.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.entity.statistics.StatWorkorderDaily;
import com.omnichannel.crm.mapper.statistics.StatWorkorderDailyMapper;
import com.omnichannel.crm.service.statistics.StatWorkorderDailyService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
public class StatWorkorderDailyServiceImpl extends ServiceImpl<StatWorkorderDailyMapper, StatWorkorderDaily>
        implements StatWorkorderDailyService {

    @Override
    public Map<String, Object> getWorkorderFunnel(Map<String, Object> params) {
        LocalDate startDate = params != null && params.get("startDate") != null ?
                LocalDate.parse(params.get("startDate").toString()) : null;
        LocalDate endDate = params != null && params.get("endDate") != null ?
                LocalDate.parse(params.get("endDate").toString()) : null;

        LambdaQueryWrapper<StatWorkorderDaily> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StatWorkorderDaily::getStatDimension, "TOTAL");
        if (startDate != null) {
            wrapper.ge(StatWorkorderDaily::getStatDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(StatWorkorderDaily::getStatDate, endDate);
        }
        List<StatWorkorderDaily> list = this.list(wrapper);

        int createdCount = list.stream().mapToInt(s -> s.getCreatedCount() != null ? s.getCreatedCount() : 0).sum();
        int processingCount = list.stream().mapToInt(s -> s.getProcessingCount() != null ? s.getProcessingCount() : 0).sum();
        int completedCount = list.stream().mapToInt(s -> s.getCompletedCount() != null ? s.getCompletedCount() : 0).sum();
        int closedCount = list.stream().mapToInt(s -> s.getClosedCount() != null ? s.getClosedCount() : 0).sum();
        int rejectedCount = list.stream().mapToInt(s -> s.getRejectedCount() != null ? s.getRejectedCount() : 0).sum();

        List<Map<String, Object>> funnelData = new ArrayList<>();
        addFunnelNode(funnelData, "新增工单", createdCount, 100.0);
        addFunnelNode(funnelData, "处理中", processingCount, createdCount > 0 ? processingCount * 100.0 / createdCount : 0);
        addFunnelNode(funnelData, "已完成", completedCount, createdCount > 0 ? completedCount * 100.0 / createdCount : 0);
        addFunnelNode(funnelData, "已关闭", closedCount, createdCount > 0 ? closedCount * 100.0 / createdCount : 0);
        addFunnelNode(funnelData, "已驳回", rejectedCount, createdCount > 0 ? rejectedCount * 100.0 / createdCount : 0);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("funnelData", funnelData);
        result.put("completionRate", createdCount > 0 ? new BigDecimal(completedCount * 100.0 / createdCount).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        result.put("closeRate", completedCount > 0 ? new BigDecimal(closedCount * 100.0 / completedCount).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        return result;
    }

    private void addFunnelNode(List<Map<String, Object>> list, String name, int value, double rate) {
        Map<String, Object> node = new LinkedHashMap<>();
        node.put("name", name);
        node.put("value", value);
        node.put("rate", Math.round(rate * 100.0) / 100.0);
        list.add(node);
    }

    @Override
    public Map<String, Object> getSlaCompliance(Map<String, Object> params) {
        LocalDate startDate = params != null && params.get("startDate") != null ?
                LocalDate.parse(params.get("startDate").toString()) : null;
        LocalDate endDate = params != null && params.get("endDate") != null ?
                LocalDate.parse(params.get("endDate").toString()) : null;

        LambdaQueryWrapper<StatWorkorderDaily> wrapper = new LambdaQueryWrapper<>();
        if (startDate != null) {
            wrapper.ge(StatWorkorderDaily::getStatDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(StatWorkorderDaily::getStatDate, endDate);
        }
        List<StatWorkorderDaily> list = this.list(wrapper);

        int totalCompleted = list.stream().mapToInt(s -> s.getCompletedCount() != null ? s.getCompletedCount() : 0).sum();
        int overdueCount = list.stream().mapToInt(s -> s.getOverdueCount() != null ? s.getOverdueCount() : 0).sum();
        int onTimeCount = Math.max(0, totalCompleted - overdueCount);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalCompleted", totalCompleted);
        result.put("overdueCount", overdueCount);
        result.put("onTimeCount", onTimeCount);
        result.put("slaComplianceRate", totalCompleted > 0 ? new BigDecimal(onTimeCount * 100.0 / totalCompleted).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        result.put("overdueRate", totalCompleted > 0 ? new BigDecimal(overdueCount * 100.0 / totalCompleted).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);

        List<Map<String, Object>> gaugeData = new ArrayList<>();
        Map<String, Object> gauge = new LinkedHashMap<>();
        gauge.put("value", totalCompleted > 0 ? (onTimeCount * 100.0 / totalCompleted) : 0);
        gauge.put("name", "SLA达标率");
        gaugeData.add(gauge);
        result.put("gaugeData", gaugeData);
        return result;
    }

    @Override
    public List<Map<String, Object>> getTypeDistribution(String dimension, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<StatWorkorderDaily> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StatWorkorderDaily::getStatDimension, dimension != null ? dimension : "TYPE");
        if (startDate != null) {
            wrapper.ge(StatWorkorderDaily::getStatDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(StatWorkorderDaily::getStatDate, endDate);
        }
        List<StatWorkorderDaily> list = this.list(wrapper);

        Map<String, Integer> typeCount = new LinkedHashMap<>();
        for (StatWorkorderDaily s : list) {
            String type = s.getDimensionValue() != null ? s.getDimensionValue() : "未知";
            int count = s.getCreatedCount() != null ? s.getCreatedCount() : 0;
            typeCount.merge(type, count, Integer::sum);
        }

        List<Map<String, Object>> pieData = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : typeCount.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", entry.getKey());
            item.put("value", entry.getValue());
            pieData.add(item);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("series", Collections.singletonList(buildPieSeries("工单类型分布", pieData)));
        result.put("legend", new ArrayList<>(typeCount.keySet()));
        List<Map<String, Object>> resultList = new ArrayList<>();
        resultList.add(result);
        return resultList;
    }

    private Map<String, Object> buildPieSeries(String name, List<Map<String, Object>> data) {
        Map<String, Object> series = new LinkedHashMap<>();
        series.put("name", name);
        series.put("type", "pie");
        series.put("radius", "60%");
        series.put("data", data);
        return series;
    }

    @Override
    public Map<String, Object> getApprovalEfficiency(Map<String, Object> params) {
        LocalDate startDate = params != null && params.get("startDate") != null ?
                LocalDate.parse(params.get("startDate").toString()) : null;
        LocalDate endDate = params != null && params.get("endDate") != null ?
                LocalDate.parse(params.get("endDate").toString()) : null;

        LambdaQueryWrapper<StatWorkorderDaily> wrapper = new LambdaQueryWrapper<>();
        if (startDate != null) {
            wrapper.ge(StatWorkorderDaily::getStatDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(StatWorkorderDaily::getStatDate, endDate);
        }
        List<StatWorkorderDaily> list = this.list(wrapper);

        int totalApproval = 0;
        int totalApprovalHours = 0;
        int totalHandle = 0;
        int totalHandleHours = 0;
        BigDecimal totalSatisfaction = BigDecimal.ZERO;
        int satCount = 0;
        int firstResolutionSum = 0;
        int firstResolutionCount = 0;

        for (StatWorkorderDaily s : list) {
            int completed = s.getCompletedCount() != null ? s.getCompletedCount() : 0;
            int closed = s.getClosedCount() != null ? s.getClosedCount() : 0;
            totalApproval += closed;
            totalHandle += completed;
            if (s.getAvgApprovalDuration() != null) {
                totalApprovalHours += s.getAvgApprovalDuration() * closed;
            }
            if (s.getAvgHandleDuration() != null) {
                totalHandleHours += s.getAvgHandleDuration() * completed;
            }
            if (s.getSatisfactionScore() != null) {
                totalSatisfaction = totalSatisfaction.add(s.getSatisfactionScore());
                satCount++;
            }
            if (s.getFirstResolutionRate() != null && completed > 0) {
                firstResolutionSum += s.getFirstResolutionRate().intValue() * completed;
                firstResolutionCount += completed;
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("avgApprovalDuration", totalApproval > 0 ? totalApprovalHours / totalApproval : 0);
        result.put("avgHandleDuration", totalHandle > 0 ? totalHandleHours / totalHandle : 0);
        result.put("avgSatisfaction", satCount > 0 ? totalSatisfaction.divide(new BigDecimal(satCount), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        result.put("firstResolutionRate", firstResolutionCount > 0 ? new BigDecimal(firstResolutionSum * 1.0 / firstResolutionCount).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);

        List<String> categories = Arrays.asList("平均审批时长(h)", "平均处理时长(h)", "满意度(分)", "一次性解决率(%)");
        List<Object> values = Arrays.asList(
                result.get("avgApprovalDuration"),
                result.get("avgHandleDuration"),
                result.get("avgSatisfaction"),
                result.get("firstResolutionRate")
        );

        result.put("barCategories", categories);
        result.put("barValues", values);
        return result;
    }

    @Override
    public List<Map<String, Object>> getTrend(String granularity, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<StatWorkorderDaily> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StatWorkorderDaily::getStatDimension, "TOTAL");
        if (startDate != null) {
            wrapper.ge(StatWorkorderDaily::getStatDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(StatWorkorderDaily::getStatDate, endDate);
        }
        wrapper.orderByAsc(StatWorkorderDaily::getStatDate);
        List<StatWorkorderDaily> list = this.list(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (StatWorkorderDaily s : list) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("date", s.getStatDate().toString());
            item.put("createdCount", s.getCreatedCount());
            item.put("completedCount", s.getCompletedCount());
            item.put("closedCount", s.getClosedCount());
            item.put("overdueCount", s.getOverdueCount());
            item.put("processingCount", s.getProcessingCount());
            result.add(item);
        }
        return result;
    }
}
