package com.omnichannel.crm.service.statistics.impl;

import com.omnichannel.crm.service.marketing.MarketingCampaignService;
import com.omnichannel.crm.service.marketing.MarketingCouponService;
import com.omnichannel.crm.service.statistics.*;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class ReportServiceImpl implements ReportService {

    @Resource
    private StatOverviewService statOverviewService;
    @Resource
    private StatChannelDailyService statChannelDailyService;
    @Resource
    private StatAgentDailyService statAgentDailyService;
    @Resource
    private StatWorkorderDailyService statWorkorderDailyService;
    @Resource
    private MarketingCampaignService marketingCampaignService;
    @Resource
    private MarketingCouponService marketingCouponService;

    @Override
    public Map<String, Object> getCrossDimensionReport(String reportType, List<String> dimensions, List<String> metrics, Map<String, Object> filters) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("reportType", reportType);
        result.put("dimensions", dimensions);
        result.put("metrics", metrics);
        result.put("filters", filters);

        List<Map<String, Object>> drillDownLevels = new ArrayList<>();
        if (dimensions != null) {
            for (String dim : dimensions) {
                Map<String, Object> level = new LinkedHashMap<>();
                level.put("dimension", dim);
                level.put("canDrillDown", true);
                drillDownLevels.add(level);
            }
        }
        result.put("drillDownLevels", drillDownLevels);

        List<Map<String, Object>> rawData = new ArrayList<>();
        Map<String, Object> sample = new LinkedHashMap<>();
        if (dimensions != null) {
            for (String dim : dimensions) {
                sample.put(dim, "示例值");
            }
        }
        if (metrics != null) {
            for (String met : metrics) {
                sample.put(met, 0);
            }
        }
        rawData.add(sample);
        result.put("rawData", rawData);

        Map<String, Object> pivotTable = new LinkedHashMap<>();
        pivotTable.put("rows", dimensions);
        pivotTable.put("columns", metrics);
        pivotTable.put("data", rawData);
        result.put("pivotTable", pivotTable);

        return result;
    }

    @Override
    public Map<String, Object> getDataDrillDown(String reportType, String dimension, Map<String, Object> filters) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("reportType", reportType);
        result.put("drillDimension", dimension);
        result.put("filters", filters);
        result.put("parentPath", filters != null ? filters.get("parentPath") : null);

        List<String> subDimensions = Arrays.asList(dimension + "_明细1", dimension + "_明细2");
        result.put("subDimensions", subDimensions);

        List<Map<String, Object>> details = new ArrayList<>();
        for (String sub : subDimensions) {
            Map<String, Object> detail = new LinkedHashMap<>();
            detail.put("dimensionValue", sub);
            detail.put("count", (int) (Math.random() * 1000));
            detail.put("amount", Math.random() * 10000);
            details.add(detail);
        }
        result.put("details", details);
        result.put("totalRecords", details.size());
        return result;
    }

    @Override
    public byte[] exportReport(String reportType, Map<String, Object> params) {
        return new byte[0];
    }

    @Override
    public Map<String, Object> getDashboardData() {
        Map<String, Object> result = new LinkedHashMap<>();

        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(30);

        Map<String, Object> overview = statOverviewService.getOverview(Collections.singletonMap("startDate", today.toString()));
        result.put("overview", overview);

        Map<String, Object> trend = statOverviewService.getTrendComparison("DAY", startDate, today);
        result.put("trend", trend);

        Map<String, Object> yoymom = statOverviewService.getYoYMoM(today, "DAY");
        result.put("yoymom", yoymom);

        Map<String, Object> workorderFunnel = statWorkorderDailyService.getWorkorderFunnel(Collections.emptyMap());
        result.put("workorderFunnel", workorderFunnel);

        Map<String, Object> slaCompliance = statWorkorderDailyService.getSlaCompliance(Collections.emptyMap());
        result.put("slaCompliance", slaCompliance);

        List<Map<String, Object>> agentRanking = statAgentDailyService.getRanking(Collections.singletonMap("startDate", today.toString()));
        result.put("agentRanking", agentRanking);

        List<Map<String, Object>> channelPie = statChannelDailyService.getChannelPieComparison(startDate, today, "completedCount");
        result.put("channelDistribution", channelPie);

        Map<String, Object> realtime = statOverviewService.getRealTimeDashboard();
        result.put("realtime", realtime);

        return result;
    }

    @Override
    public Map<String, Object> getCustomerReport(Map<String, Object> params) {
        Map<String, Object> result = new LinkedHashMap<>();
        LocalDate startDate = params != null && params.get("startDate") != null ?
                LocalDate.parse(params.get("startDate").toString()) : LocalDate.now().minusDays(30);
        LocalDate endDate = params != null && params.get("endDate") != null ?
                LocalDate.parse(params.get("endDate").toString()) : LocalDate.now();

        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("totalCustomers", 0);
        overview.put("newCustomers", 0);
        overview.put("activeCustomers", 0);
        overview.put("churnCustomers", 0);
        overview.put("churnRate", 0);
        overview.put("avgValue", 0);
        result.put("overview", overview);

        Map<String, Object> trend = statOverviewService.getTrendComparison("DAY", startDate, endDate);
        result.put("customerTrend", trend);

        List<Map<String, Object>> levelPie = new ArrayList<>();
        Map<String, Object> levelData = new LinkedHashMap<>();
        levelData.put("series", Collections.singletonList(Collections.singletonMap("data", Arrays.asList(
                buildPieItem("VIP客户", 100),
                buildPieItem("高价值客户", 300),
                buildPieItem("普通客户", 800),
                buildPieItem("潜在客户", 500),
                buildPieItem("流失客户", 100)
        ))));
        levelPie.add(levelData);
        result.put("levelDistribution", levelPie);

        List<Map<String, Object>> channelPie = new ArrayList<>();
        Map<String, Object> channelData = new LinkedHashMap<>();
        channelData.put("series", Collections.singletonList(Collections.singletonMap("data", Arrays.asList(
                buildPieItem("微信", 400),
                buildPieItem("APP", 350),
                buildPieItem("电话", 250),
                buildPieItem("网页", 200),
                buildPieItem("门店", 150)
        ))));
        channelPie.add(channelData);
        result.put("channelSource", channelPie);

        List<Map<String, Object>> rfmSegments = new ArrayList<>();
        String[] segments = {"重要价值", "重要发展", "重要保持", "重要挽留", "一般价值", "一般发展", "一般保持", "一般挽留"};
        for (String seg : segments) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", seg);
            item.put("count", (int) (Math.random() * 500));
            item.put("amount", (int) (Math.random() * 50000));
            rfmSegments.add(item);
        }
        result.put("rfmSegments", rfmSegments);

        return result;
    }

    private Map<String, Object> buildPieItem(String name, Object value) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("name", name);
        item.put("value", value);
        return item;
    }

    @Override
    public Map<String, Object> getMarketingReport(Map<String, Object> params) {
        Map<String, Object> result = new LinkedHashMap<>();
        LocalDate startDate = params != null && params.get("startDate") != null ?
                LocalDate.parse(params.get("startDate").toString()) : LocalDate.now().minusDays(30);
        LocalDate endDate = params != null && params.get("endDate") != null ?
                LocalDate.parse(params.get("endDate").toString()) : LocalDate.now();

        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("totalCampaigns", 0);
        overview.put("runningCampaigns", 0);
        overview.put("totalCoupons", 0);
        overview.put("issuedCoupons", 0);
        overview.put("usedCoupons", 0);
        overview.put("conversionRate", 0);
        overview.put("totalRevenue", 0);
        overview.put("roi", 0);
        result.put("overview", overview);

        List<Map<String, Object>> campaignRanking = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("rank", i);
            item.put("campaignName", "营销活动" + i);
            item.put("sentCount", (int) (Math.random() * 10000));
            item.put("openCount", (int) (Math.random() * 5000));
            item.put("conversionCount", (int) (Math.random() * 500));
            item.put("conversionRate", new java.math.BigDecimal(Math.random() * 20).setScale(2, java.math.RoundingMode.HALF_UP));
            item.put("revenue", (int) (Math.random() * 50000));
            campaignRanking.add(item);
        }
        result.put("campaignRanking", campaignRanking);

        List<Map<String, Object>> channelEffect = new ArrayList<>();
        String[] channels = {"短信", "邮件", "微信", "APP推送", "电话"};
        for (String ch : channels) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("channel", ch);
            item.put("sent", (int) (Math.random() * 10000));
            item.put("delivered", (int) (Math.random() * 9000));
            item.put("opened", (int) (Math.random() * 6000));
            item.put("clicked", (int) (Math.random() * 3000));
            item.put("converted", (int) (Math.random() * 300));
            channelEffect.add(item);
        }
        result.put("channelEffect", channelEffect);

        Map<String, Object> couponStats = new LinkedHashMap<>();
        couponStats.put("totalCount", 0);
        couponStats.put("issuedCount", 0);
        couponStats.put("usedCount", 0);
        couponStats.put("expiredCount", 0);
        couponStats.put("remainingCount", 0);
        couponStats.put("useRate", 0);
        result.put("couponStats", couponStats);

        return result;
    }
}
