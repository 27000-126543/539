package com.omnichannel.crm.controller.report;

import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.service.statistics.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Tag(name = "报表统计中心")
@RestController
@RequestMapping("/report")
public class ReportController {

    @Resource
    private StatOverviewService statOverviewService;
    @Resource
    private StatChannelDailyService statChannelDailyService;
    @Resource
    private StatAgentDailyService statAgentDailyService;
    @Resource
    private StatWorkorderDailyService statWorkorderDailyService;
    @Resource
    private ReportService reportService;

    @Operation(summary = "综合统计概览（总客户、总会话、总工单、满意度、同比环比）")
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview(@RequestParam(required = false) Map<String, Object> params) {
        return Result.success(statOverviewService.getOverview(params));
    }

    @Operation(summary = "趋势对比（分钟/小时/日/月/年粒度）")
    @GetMapping("/overview/trend")
    public Result<Map<String, Object>> trend(
            @RequestParam(required = false, defaultValue = "DAY") String granularity,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statOverviewService.getTrendComparison(granularity, startDate, endDate));
    }

    @Operation(summary = "同比环比分析")
    @GetMapping("/overview/yoy-mom")
    public Result<Map<String, Object>> yoyMoM(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate currentDate,
            @RequestParam(required = false, defaultValue = "DAY") String granularity) {
        return Result.success(statOverviewService.getYoYMoM(currentDate, granularity));
    }

    @Operation(summary = "渠道报表-各渠道指标折线图")
    @GetMapping("/channel/trend")
    public Result<List<Map<String, Object>>> channelTrend(
            @RequestParam(required = false) String channelType,
            @RequestParam(required = false, defaultValue = "DAY") String granularity,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statChannelDailyService.getChannelTrend(channelType, granularity, startDate, endDate));
    }

    @Operation(summary = "渠道报表-饼图对比")
    @GetMapping("/channel/pie")
    public Result<List<Map<String, Object>>> channelPie(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false, defaultValue = "completedCount") String metric) {
        return Result.success(statChannelDailyService.getChannelPieComparison(startDate, endDate, metric));
    }

    @Operation(summary = "渠道报表-渠道对比")
    @GetMapping("/channel/comparison")
    public Result<Map<String, Object>> channelComparison(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statChannelDailyService.getChannelComparison(startDate, endDate));
    }

    @Operation(summary = "渠道报表-导出Excel")
    @GetMapping("/channel/export")
    public void exportChannel(@RequestParam(required = false) Map<String, Object> params,
                              HttpServletResponse response) throws Exception {
        byte[] bytes = statChannelDailyService.export(params);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("渠道报表_" + LocalDate.now(), StandardCharsets.UTF_8);
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        try (OutputStream os = response.getOutputStream()) {
            os.write(bytes);
            os.flush();
        }
    }

    @Operation(summary = "坐席报表-排行榜")
    @GetMapping("/agent/ranking")
    public Result<List<Map<String, Object>>> agentRanking(@RequestParam(required = false) Map<String, Object> params) {
        return Result.success(statAgentDailyService.getRanking(params));
    }

    @Operation(summary = "坐席报表-工作状态分布")
    @GetMapping("/agent/work-status")
    public Result<Map<String, Object>> agentWorkStatus(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statAgentDailyService.getWorkStatusDistribution(userId, startDate, endDate));
    }

    @Operation(summary = "坐席报表-效率对比")
    @GetMapping("/agent/efficiency")
    public Result<Map<String, Object>> agentEfficiency(
            @RequestParam(required = false) List<Long> userIds,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statAgentDailyService.getEfficiencyComparison(userIds, startDate, endDate));
    }

    @Operation(summary = "坐席报表-趋势")
    @GetMapping("/agent/trend")
    public Result<List<Map<String, Object>>> agentTrend(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false, defaultValue = "DAY") String granularity,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statAgentDailyService.getTrend(userId, granularity, startDate, endDate));
    }

    @Operation(summary = "坐席报表-导出Excel")
    @GetMapping("/agent/export")
    public void exportAgent(@RequestParam(required = false) Map<String, Object> params,
                            HttpServletResponse response) throws Exception {
        byte[] bytes = statAgentDailyService.export(params);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("坐席报表_" + LocalDate.now(), StandardCharsets.UTF_8);
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        try (OutputStream os = response.getOutputStream()) {
            os.write(bytes);
            os.flush();
        }
    }

    @Operation(summary = "工单报表-工单漏斗")
    @GetMapping("/workorder/funnel")
    public Result<Map<String, Object>> workorderFunnel(@RequestParam(required = false) Map<String, Object> params) {
        return Result.success(statWorkorderDailyService.getWorkorderFunnel(params));
    }

    @Operation(summary = "工单报表-SLA达标")
    @GetMapping("/workorder/sla")
    public Result<Map<String, Object>> workorderSla(@RequestParam(required = false) Map<String, Object> params) {
        return Result.success(statWorkorderDailyService.getSlaCompliance(params));
    }

    @Operation(summary = "工单报表-类型分布")
    @GetMapping("/workorder/type-distribution")
    public Result<List<Map<String, Object>>> workorderTypeDistribution(
            @RequestParam(required = false, defaultValue = "TYPE") String dimension,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statWorkorderDailyService.getTypeDistribution(dimension, startDate, endDate));
    }

    @Operation(summary = "工单报表-审批时效")
    @GetMapping("/workorder/approval-efficiency")
    public Result<Map<String, Object>> workorderApprovalEfficiency(
            @RequestParam(required = false) Map<String, Object> params) {
        return Result.success(statWorkorderDailyService.getApprovalEfficiency(params));
    }

    @Operation(summary = "工单报表-趋势")
    @GetMapping("/workorder/trend")
    public Result<List<Map<String, Object>>> workorderTrend(
            @RequestParam(required = false, defaultValue = "DAY") String granularity,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statWorkorderDailyService.getTrend(granularity, startDate, endDate));
    }

    @Operation(summary = "客户报表（含聚类挖掘）")
    @GetMapping("/customer")
    public Result<Map<String, Object>> customerReport(@RequestParam(required = false) Map<String, Object> params) {
        return Result.success(reportService.getCustomerReport(params));
    }

    @Operation(summary = "营销报表（含漏斗分析）")
    @GetMapping("/marketing")
    public Result<Map<String, Object>> marketingReport(@RequestParam(required = false) Map<String, Object> params) {
        return Result.success(reportService.getMarketingReport(params));
    }

    @Operation(summary = "多维度交叉报表")
    @GetMapping("/cross")
    public Result<Map<String, Object>> crossReport(
            @RequestParam String reportType,
            @RequestParam(required = false) List<String> dimensions,
            @RequestParam(required = false) List<String> metrics,
            @RequestParam(required = false) Map<String, Object> filters) {
        return Result.success(reportService.getCrossDimensionReport(reportType, dimensions, metrics, filters));
    }

    @Operation(summary = "数据钻取")
    @GetMapping("/drill-down")
    public Result<Map<String, Object>> drillDown(
            @RequestParam String reportType,
            @RequestParam String dimension,
            @RequestParam(required = false) Map<String, Object> filters) {
        return Result.success(reportService.getDataDrillDown(reportType, dimension, filters));
    }

    @Operation(summary = "报表导出Excel")
    @GetMapping("/export")
    public void exportReport(
            @RequestParam String reportType,
            @RequestParam(required = false) Map<String, Object> params,
            HttpServletResponse response) throws Exception {
        byte[] bytes = reportService.exportReport(reportType, params);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode(reportType + "_报表_" + LocalDate.now(), StandardCharsets.UTF_8);
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        try (OutputStream os = response.getOutputStream()) {
            os.write(bytes);
            os.flush();
        }
    }

    @Operation(summary = "数据大屏接口（返回所有实时指标）")
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.success(reportService.getDashboardData());
    }
}
