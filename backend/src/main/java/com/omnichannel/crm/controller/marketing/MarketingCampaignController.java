package com.omnichannel.crm.controller.marketing;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.entity.marketing.MarketingCampaign;
import com.omnichannel.crm.service.marketing.MarketingCampaignService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "营销活动管理")
@RestController
@RequestMapping("/marketing/campaign")
public class MarketingCampaignController {

    @Resource
    private MarketingCampaignService marketingCampaignService;

    @Operation(summary = "分页查询活动列表")
    @GetMapping("/page")
    public Result<PageResult<MarketingCampaign>> page(PageQuery pageQuery,
                                                   @RequestParam(required = false) Map<String, Object> params) {
        Page<MarketingCampaign> page = marketingCampaignService.pageList(pageQuery, params);
        return Result.success(PageResult.of(page));
    }

    @Operation(summary = "获取活动详情")
    @GetMapping("/{id}")
    public Result<MarketingCampaign> getDetail(@PathVariable Long id) {
        return Result.success(marketingCampaignService.getDetail(id));
    }

    @Operation(summary = "创建活动")
    @PostMapping
    public Result<Boolean> create(@RequestBody MarketingCampaign campaign) {
        return Result.success(marketingCampaignService.createCampaign(campaign));
    }

    @Operation(summary = "更新活动")
    @PutMapping
    public Result<Boolean> update(@RequestBody MarketingCampaign campaign) {
        return Result.success(marketingCampaignService.updateCampaign(campaign));
    }

    @Operation(summary = "删除活动")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(marketingCampaignService.deleteCampaign(id));
    }

    @Operation(summary = "启动活动")
    @PostMapping("/{id}/start")
    public Result<Boolean> start(@PathVariable Long id) {
        return Result.success(marketingCampaignService.startCampaign(id));
    }

    @Operation(summary = "暂停活动")
    @PostMapping("/{id}/pause")
    public Result<Boolean> pause(@PathVariable Long id) {
        return Result.success(marketingCampaignService.pauseCampaign(id));
    }

    @Operation(summary = "结束活动")
    @PostMapping("/{id}/end")
    public Result<Boolean> end(@PathVariable Long id) {
        return Result.success(marketingCampaignService.endCampaign(id));
    }

    @Operation(summary = "提交审批")
    @PostMapping("/{id}/submit")
    public Result<Boolean> submitApproval(@PathVariable Long id) {
        return Result.success(marketingCampaignService.submitApproval(id));
    }

    @Operation(summary = "审批活动")
    @PostMapping("/{id}/approve")
    public Result<Boolean> approve(@PathVariable Long id,
                                       @RequestParam boolean pass,
                                       @RequestParam(required = false) String remark) {
        return Result.success(marketingCampaignService.approve(id, pass, remark));
    }

    @Operation(summary = "目标人群预估")
    @GetMapping("/{id}/estimate-target")
    public Result<Long> estimateTarget(@PathVariable Long id) {
        return Result.success(marketingCampaignService.estimateTargetCount(id));
    }

    @Operation(summary = "活动漏斗统计")
    @GetMapping("/{id}/funnel")
    public Result<Map<String, Object>> funnel(@PathVariable Long id) {
        return Result.success(marketingCampaignService.getFunnelStats(id));
    }

    @Operation(summary = "活动漏斗趋势")
    @GetMapping("/{id}/funnel-trend")
    public Result<List<Map<String, Object>>> funnelTrend(@PathVariable Long id,
                                                            @RequestParam(required = false, defaultValue = "DAY") String granularity) {
        return Result.success(marketingCampaignService.getFunnelTrend(id, granularity));
    }
}
