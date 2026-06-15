package com.omnichannel.crm.service.statistics.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.entity.statistics.StatOverview;
import com.omnichannel.crm.mapper.statistics.StatOverviewMapper;
import com.omnichannel.crm.service.statistics.StatOverviewService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatOverviewServiceImpl extends ServiceImpl<StatOverviewMapper, StatOverview>
        implements StatOverviewService {

    @Resource
    private com.omnichannel.crm.mapper.statistics.StatChannelDailyMapper statChannelDailyMapper;
    @Resource
    private com.omnichannel.crm.mapper.statistics.StatAgentDailyMapper statAgentDailyMapper;
    @Resource
    private com.omnichannel.crm.mapper.statistics.StatWorkorderDailyMapper statWorkorderDailyMapper;

    @Override
    public Map<String, Object> getOverview(Map<String, Object> params) {
        LocalDate startDate = (params != null && params.get("startDate") != null) ?
                LocalDate.parse(params.get("startDate").toString()) : null;
        LocalDate endDate = (params != null && params.get("endDate") != null) ?
                LocalDate.parse(params.get("endDate").toString()) : null;

        LambdaQueryWrapper<StatOverview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StatOverview::getStatDimension, "TOTAL");
        if (startDate != null) {
            wrapper.ge(StatOverview::getStatDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(StatOverview::getStatDate, endDate);
        }
        wrapper.orderByDesc(StatOverview::getStatDate);
        List<StatOverview> list = this.list(wrapper);

        int totalCustomers = 0;
        int totalSessions = 0;
        int totalWorkorders = 0;
        int totalMessages = 0;
        int newCustomers = 0;
        int churnCount = 0;
        BigDecimal totalSatisfaction = BigDecimal.ZERO;
        int satisfactionCount = 0;
        int totalResponseTime = 0;
        int responseTimeCount = 0;

        for (StatOverview s : list) {
            totalCustomers += s.getTotalCustomers() != null ? s.getTotalCustomers() : 0;
            totalSessions += s.getTotalSessions() != null ? s.getTotalSessions() : 0;
            totalWorkorders += s.getTotalWorkorders() != null ? s.getTotalWorkorders() : 0;
            totalMessages += s.getTotalMessages() != null ? s.getTotalMessages() : 0;
            newCustomers += s.getNewCustomers() != null ? s.getNewCustomers() : 0;
            churnCount += s.getChurnCount() != null ? s.getChurnCount() : 0;
            if (s.getSatisfactionScore() != null) {
                totalSatisfaction = totalSatisfaction.add(s.getSatisfactionScore());
                satisfactionCount++;
            }
            if (s.getAvgResponseTime() != null) {
                totalResponseTime += s.getAvgResponseTime();
                responseTimeCount++;
            }
        }

        Map<String, Object> kpis = new LinkedHashMap<>();
        kpis.put("totalCustomers", totalCustomers);
        kpis.put("totalSessions", totalSessions);
        kpis.put("totalWorkorders", totalWorkorders);
        kpis.put("totalMessages", totalMessages);
        kpis.put("newCustomers", newCustomers);
        kpis.put("churnCount", churnCount);
        kpis.put("churnRate", totalCustomers > 0 ? new BigDecimal(churnCount * 100.0 / totalCustomers) : BigDecimal.ZERO);
        kpis.put("avgSatisfaction", satisfactionCount > 0 ?
                totalSatisfaction.divide(new BigDecimal(satisfactionCount), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        kpis.put("avgResponseTime", responseTimeCount > 0 ? totalResponseTime / responseTimeCount : 0);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("kpis", kpis);

        return result;
    }

    @Override
    public Map<String, Object> getTrendComparison(String granularity, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<StatOverview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StatOverview::getStatDimension, "TOTAL");
        if (startDate != null) {
            wrapper.ge(StatOverview::getStatDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(StatOverview::getStatDate, endDate);
        }
        wrapper.orderByAsc(StatOverview::getStatDate);
        List<StatOverview> list = this.list(wrapper);

        List<String> dates = new ArrayList<>();
        List<Integer> sessionData = new ArrayList<>();
        List<Integer> customerData = new ArrayList<>();
        List<Integer> workorderData = new ArrayList<>();
        List<Integer> messageData = new ArrayList<>();

        for (StatOverview s : list) {
            dates.add(s.getStatDate().toString());
            sessionData.add(s.getTotalSessions() != null ? s.getTotalSessions() : 0);
            customerData.add(s.getNewCustomers() != null ? s.getNewCustomers() : 0);
            workorderData.add(s.getTotalWorkorders() != null ? s.getTotalWorkorders() : 0);
            messageData.add(s.getTotalMessages() != null ? s.getTotalMessages() : 0);
        }

        Map<String, Object> xAxis = new LinkedHashMap<>();
        xAxis.put("type", "category");
        xAxis.put("data", dates);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("xAxis", xAxis);
        result.put("series", Arrays.asList(
                buildSeries("会话数", "line", sessionData),
                buildSeries("新增客户", "line", customerData),
                buildSeries("工单数", "line", workorderData),
                buildSeries("消息数", "bar", messageData)
        ));
        result.put("legend", Arrays.asList("会话数", "新增客户", "工单数", "消息数"));

        return result;
    }

    private Map<String, Object> buildSeries(String name, String type, List<?> data) {
        Map<String, Object> series = new LinkedHashMap<>();
        series.put("name", name);
        series.put("type", type);
        series.put("data", data);
        series.put("smooth", true);
        return series;
    }

    @Override
    public Map<String, Object> getYoYMoM(LocalDate currentDate, String granularity) {
        LocalDate current = currentDate != null ? currentDate : LocalDate.now();
        LocalDate lastPeriod;
        LocalDate lastYear;

        switch (granularity != null ? granularity : "DAY") {
            case "MONTH":
                lastPeriod = current.minus(1, ChronoUnit.MONTHS);
                lastYear = current.minus(1, ChronoUnit.YEARS);
                break;
            case "WEEK":
                lastPeriod = current.minus(1, ChronoUnit.WEEKS);
                lastYear = current.minus(1, ChronoUnit.YEARS);
                break;
            case "HOUR":
                lastPeriod = current.minus(1, ChronoUnit.HOURS);
                lastYear = current.minus(1, ChronoUnit.YEARS);
                break;
            default:
                lastPeriod = current.minus(1, ChronoUnit.DAYS);
                lastYear = current.minus(1, ChronoUnit.YEARS);
        }

        StatOverview currentStat = getStatByDate(current);
        StatOverview lastPeriodStat = getStatByDate(lastPeriod);
        StatOverview lastYearStat = getStatByDate(lastYear);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("currentDate", current.toString());
        result.put("lastPeriodDate", lastPeriod.toString());
        result.put("lastYearDate", lastYear.toString());

        result.put("sessions", buildYoYMoMItem(
                currentStat != null ? currentStat.getTotalSessions() : 0,
                lastPeriodStat != null ? lastPeriodStat.getTotalSessions() : 0,
                lastYearStat != null ? lastYearStat.getTotalSessions() : 0));

        result.put("customers", buildYoYMoMItem(
                currentStat != null ? currentStat.getNewCustomers() : 0,
                lastPeriodStat != null ? lastPeriodStat.getNewCustomers() : 0,
                lastYearStat != null ? lastYearStat.getNewCustomers() : 0));

        result.put("workorders", buildYoYMoMItem(
                currentStat != null ? currentStat.getTotalWorkorders() : 0,
                lastPeriodStat != null ? lastPeriodStat.getTotalWorkorders() : 0,
                lastYearStat != null ? lastYearStat.getTotalWorkorders() : 0));

        result.put("satisfaction", buildYoYMoMItem(
                currentStat != null && currentStat.getSatisfactionScore() != null ?
                        currentStat.getSatisfactionScore().intValue() : 0,
                lastPeriodStat != null && lastPeriodStat.getSatisfactionScore() != null ?
                        lastPeriodStat.getSatisfactionScore().intValue() : 0,
                lastYearStat != null && lastYearStat.getSatisfactionScore() != null ?
                        lastYearStat.getSatisfactionScore().intValue() : 0));

        return result;
    }

    private Map<String, Object> buildYoYMoMItem(int current, int lastPeriod, int lastYear) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("current", current);
        item.put("lastPeriod", lastPeriod);
        item.put("lastYear", lastYear);
        item.put("momRate", lastPeriod > 0 ? new BigDecimal((current - lastPeriod) * 100.0 / lastPeriod) : BigDecimal.ZERO);
        item.put("yoyRate", lastYear > 0 ? new BigDecimal((current - lastYear) * 100.0 / lastYear) : BigDecimal.ZERO);
        return item;
    }

    private StatOverview getStatByDate(LocalDate date) {
        LambdaQueryWrapper<StatOverview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StatOverview::getStatDate, date);
        wrapper.eq(StatOverview::getStatDimension, "TOTAL");
        return this.getOne(wrapper, false);
    }

    @Override
    public Map<String, Object> getRealTimeDashboard() {
        Map<String, Object> result = new LinkedHashMap<>();

        LocalDate today = LocalDate.now();
        Map<String, Object> todayOverview = getOverview(Collections.singletonMap("startDate", today.toString()));
        result.put("todayStats", todayOverview);

        Map<String, Object> kpis = new LinkedHashMap<>();
        kpis.put("onlineAgents", 0);
        kpis.put("busyAgents", 0);
        kpis.put("idleAgents", 0);
        kpis.put("queuingSessions", 0);
        kpis.put("todaySessions", 0);
        result.put("realtimeKpis", kpis);

        result.put("updatedAt", System.currentTimeMillis());
        return result;
    }
}
