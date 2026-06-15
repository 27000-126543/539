package com.omnichannel.crm.service.statistics.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.entity.statistics.StatAgentDaily;
import com.omnichannel.crm.mapper.statistics.StatAgentDailyMapper;
import com.omnichannel.crm.service.statistics.StatAgentDailyService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatAgentDailyServiceImpl extends ServiceImpl<StatAgentDailyMapper, StatAgentDaily>
        implements StatAgentDailyService {

    @Override
    public List<Map<String, Object>> getRanking(Map<String, Object> params) {
        LocalDate startDate = params != null && params.get("startDate") != null ?
                LocalDate.parse(params.get("startDate").toString()) : null;
        LocalDate endDate = params != null && params.get("endDate") != null ?
                LocalDate.parse(params.get("endDate").toString()) : null;
        String sortBy = params != null && params.get("sortBy") != null ?
                params.get("sortBy").toString() : "handledSessions";

        LambdaQueryWrapper<StatAgentDaily> wrapper = new LambdaQueryWrapper<>();
        if (startDate != null) {
            wrapper.ge(StatAgentDaily::getStatDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(StatAgentDaily::getStatDate, endDate);
        }
        if (params != null && params.get("deptId") != null) {
            wrapper.eq(StatAgentDaily::getDeptId, Long.parseLong(params.get("deptId").toString()));
        }
        List<StatAgentDaily> list = this.list(wrapper);

        Map<Long, Map<String, Object>> agentStats = new LinkedHashMap<>();
        for (StatAgentDaily s : list) {
            Long userId = s.getUserId();
            if (!agentStats.containsKey(userId)) {
                Map<String, Object> as = new LinkedHashMap<>();
                as.put("userId", userId);
                as.put("handledSessions", 0);
                as.put("handledMessages", 0);
                as.put("satisfactionSum", BigDecimal.ZERO);
                as.put("satisfactionCount", 0);
                as.put("avgFirstResponseSum", 0);
                as.put("avgFirstResponseCount", 0);
                as.put("resolutionCount", 0);
                as.put("loginDuration", 0);
                as.put("busyDuration", 0);
                agentStats.put(userId, as);
            }
            Map<String, Object> as = agentStats.get(userId);
            as.put("handledSessions", (int) as.get("handledSessions") + (s.getHandledSessions() != null ? s.getHandledSessions() : 0));
            as.put("handledMessages", (int) as.get("handledMessages") + (s.getHandledMessages() != null ? s.getHandledMessages() : 0));
            as.put("satisfactionSum", ((BigDecimal) as.get("satisfactionSum")).add(s.getSatisfactionScore() != null ? s.getSatisfactionScore() : BigDecimal.ZERO));
            as.put("satisfactionCount", (int) as.get("satisfactionCount") + (s.getEvaluationCount() != null ? s.getEvaluationCount() : 0));
            as.put("avgFirstResponseSum", (int) as.get("avgFirstResponseSum") + (s.getAvgFirstResponse() != null ? s.getAvgFirstResponse() : 0));
            as.put("avgFirstResponseCount", (int) as.get("avgFirstResponseCount") + 1);
            as.put("resolutionCount", (int) as.get("resolutionCount") + (s.getResolutionCount() != null ? s.getResolutionCount() : 0));
            as.put("loginDuration", (int) as.get("loginDuration") + (s.getLoginDuration() != null ? s.getLoginDuration() : 0));
            as.put("busyDuration", (int) as.get("busyDuration") + (s.getBusyDuration() != null ? s.getBusyDuration() : 0));
        }

        List<Map<String, Object>> ranking = new ArrayList<>();
        for (Map<String, Object> as : agentStats.values()) {
            int satCount = (int) as.get("satisfactionCount");
            int firstRespCount = (int) as.get("avgFirstResponseCount");
            int handled = (int) as.get("handledSessions");
            BigDecimal satSum = (BigDecimal) as.get("satisfactionSum");
            as.put("avgSatisfaction", satCount > 0 ? satSum.divide(new BigDecimal(satCount), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
            as.put("avgFirstResponse", firstRespCount > 0 ? (int) as.get("avgFirstResponseSum") / firstRespCount : 0);
            int loginDur = (int) as.get("loginDuration");
            as.put("occupancyRate", loginDur > 0 ? new BigDecimal(((int) as.get("busyDuration")) * 100.0 / loginDur).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
            as.put("resolutionRate", handled > 0 ? new BigDecimal(((int) as.get("resolutionCount")) * 100.0 / handled).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
            as.remove("satisfactionSum");
            as.remove("satisfactionCount");
            as.remove("avgFirstResponseSum");
            as.remove("avgFirstResponseCount");
            as.remove("resolutionCount");
            as.remove("loginDuration");
            as.remove("busyDuration");
            ranking.add(as);
        }

        ranking.sort((a, b) -> {
            Comparable va = (Comparable) a.get(sortBy);
            Comparable vb = (Comparable) b.get(sortBy);
            if (va == null) return 1;
            if (vb == null) return -1;
            return vb.compareTo(va);
        });

        for (int i = 0; i < ranking.size(); i++) {
            ranking.get(i).put("rank", i + 1);
        }

        return ranking;
    }

    @Override
    public Map<String, Object> getWorkStatusDistribution(Long userId, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<StatAgentDaily> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(StatAgentDaily::getUserId, userId);
        }
        if (startDate != null) {
            wrapper.ge(StatAgentDaily::getStatDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(StatAgentDaily::getStatDate, endDate);
        }
        List<StatAgentDaily> list = this.list(wrapper);

        int loginDuration = list.stream().mapToInt(s -> s.getLoginDuration() != null ? s.getLoginDuration() : 0).sum();
        int busyDuration = list.stream().mapToInt(s -> s.getBusyDuration() != null ? s.getBusyDuration() : 0).sum();
        int idleDuration = list.stream().mapToInt(s -> s.getIdleDuration() != null ? s.getIdleDuration() : 0).sum();
        int restDuration = list.stream().mapToInt(s -> s.getRestDuration() != null ? s.getRestDuration() : 0).sum();

        List<Map<String, Object>> pieData = new ArrayList<>();
        pieData.add(buildPieItem("忙碌", busyDuration));
        pieData.add(buildPieItem("空闲", idleDuration));
        pieData.add(buildPieItem("小休", restDuration));
        pieData.add(buildPieItem("其他", Math.max(0, loginDuration - busyDuration - idleDuration - restDuration)));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalLoginDuration", loginDuration);
        result.put("busyDuration", busyDuration);
        result.put("idleDuration", idleDuration);
        result.put("restDuration", restDuration);
        result.put("series", Collections.singletonList(buildPieSeries("工作状态分布", pieData)));
        result.put("legend", Arrays.asList("忙碌", "空闲", "小休", "其他"));
        return result;
    }

    private Map<String, Object> buildPieItem(String name, Object value) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("name", name);
        item.put("value", value);
        return item;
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
    public Map<String, Object> getEfficiencyComparison(List<Long> userIds, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<StatAgentDaily> wrapper = new LambdaQueryWrapper<>();
        if (userIds != null && !userIds.isEmpty()) {
            wrapper.in(StatAgentDaily::getUserId, userIds);
        }
        if (startDate != null) {
            wrapper.ge(StatAgentDaily::getStatDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(StatAgentDaily::getStatDate, endDate);
        }
        List<StatAgentDaily> list = this.list(wrapper);

        Map<Long, String> userNameMap = new HashMap<>();
        List<String> xAxis = Arrays.asList("会话数", "消息数", "平均响应(s)", "满意度");

        List<Map<String, Object>> series = new ArrayList<>();
        Map<Long, Map<String, Object>> agentMetric = list.stream()
                .collect(Collectors.groupingBy(StatAgentDaily::getUserId))
                .entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> {
                    List<StatAgentDaily> stats = e.getValue();
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("handledSessions", stats.stream().mapToInt(s -> s.getHandledSessions() != null ? s.getHandledSessions() : 0).sum());
                    m.put("handledMessages", stats.stream().mapToInt(s -> s.getHandledMessages() != null ? s.getHandledMessages() : 0).sum());
                    int avgCount = (int) stats.stream().filter(s -> s.getAvgResponseTime() != null).count();
                    m.put("avgResponseTime", avgCount > 0 ? stats.stream().mapToInt(s -> s.getAvgResponseTime() != null ? s.getAvgResponseTime() : 0).sum() / avgCount : 0);
                    int evalCount = (int) stats.stream().filter(s -> s.getSatisfactionScore() != null).count();
                    BigDecimal satSum = stats.stream()
                            .map(s -> s.getSatisfactionScore() != null ? s.getSatisfactionScore() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    m.put("avgSatisfaction", evalCount > 0 ? satSum.divide(new BigDecimal(evalCount), 1, RoundingMode.HALF_UP).doubleValue() : 0);
                    return m;
                }, (a, b) -> a, LinkedHashMap::new));

        for (Map.Entry<Long, Map<String, Object>> entry : agentMetric.entrySet()) {
            Map<String, Object> metric = entry.getValue();
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("name", "坐席" + entry.getKey());
            s.put("type", "radar");
            s.put("value", Arrays.asList(
                    metric.get("handledSessions"),
                    metric.get("handledMessages"),
                    metric.get("avgResponseTime"),
                    metric.get("avgSatisfaction")
            ));
            series.add(s);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("indicator", buildRadarIndicator(xAxis));
        result.put("series", Collections.singletonList(series));
        result.put("legend", agentMetric.keySet().stream().map(id -> "坐席" + id).collect(Collectors.toList()));
        return result;
    }

    private List<Map<String, Object>> buildRadarIndicator(List<String> names) {
        List<Map<String, Object>> indicators = new ArrayList<>();
        for (String name : names) {
            Map<String, Object> ind = new LinkedHashMap<>();
            ind.put("name", name);
            ind.put("max", 100);
            indicators.add(ind);
        }
        return indicators;
    }

    @Override
    public List<Map<String, Object>> getTrend(Long userId, String granularity, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<StatAgentDaily> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(StatAgentDaily::getUserId, userId);
        }
        if (startDate != null) {
            wrapper.ge(StatAgentDaily::getStatDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(StatAgentDaily::getStatDate, endDate);
        }
        wrapper.orderByAsc(StatAgentDaily::getStatDate);
        List<StatAgentDaily> list = this.list(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (StatAgentDaily s : list) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("date", s.getStatDate().toString());
            item.put("handledSessions", s.getHandledSessions());
            item.put("handledMessages", s.getHandledMessages());
            item.put("avgResponseTime", s.getAvgResponseTime());
            item.put("satisfactionScore", s.getSatisfactionScore());
            result.add(item);
        }
        return result;
    }

    @Override
    public byte[] export(Map<String, Object> params) {
        return new byte[0];
    }
}
