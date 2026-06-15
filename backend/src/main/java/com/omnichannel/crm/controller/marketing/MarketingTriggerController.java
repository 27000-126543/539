package com.omnichannel.crm.controller.marketing;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.entity.marketing.MarketingTrigger;
import com.omnichannel.crm.entity.marketing.MarketingTriggerLog;
import com.omnichannel.crm.service.marketing.MarketingTriggerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "触发规则管理")
@RestController
@RequestMapping("/marketing/trigger")
public class MarketingTriggerController {

    @Resource
    private MarketingTriggerService marketingTriggerService;

    @Operation(summary = "分页查询触发器列表")
    @GetMapping("/page")
    public Result<PageResult<MarketingTrigger>> page(PageQuery pageQuery,
                                                       @RequestParam(required = false) Map<String, Object> params) {
        Page<MarketingTrigger> page = marketingTriggerService.pageList(pageQuery, params);
        return Result.success(PageResult.of(page));
    }

    @Operation(summary = "获取触发器详情")
    @GetMapping("/{id}")
    public Result<MarketingTrigger> getDetail(@PathVariable Long id) {
        return Result.success(marketingTriggerService.getDetail(id));
    }

    @Operation(summary = "创建触发器")
    @PostMapping
    public Result<Boolean> create(@RequestBody MarketingTrigger trigger) {
        return Result.success(marketingTriggerService.createTrigger(trigger));
    }

    @Operation(summary = "更新触发器")
    @PutMapping
    public Result<Boolean> update(@RequestBody MarketingTrigger trigger) {
        return Result.success(marketingTriggerService.updateTrigger(trigger));
    }

    @Operation(summary = "删除触发器")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(marketingTriggerService.deleteTrigger(id));
    }

    @Operation(summary = "启用触发器")
    @PostMapping("/{id}/enable")
    public Result<Boolean> enable(@PathVariable Long id) {
        return Result.success(marketingTriggerService.enableTrigger(id));
    }

    @Operation(summary = "停用触发器")
    @PostMapping("/{id}/disable")
    public Result<Boolean> disable(@PathVariable Long id) {
        return Result.success(marketingTriggerService.disableTrigger(id));
    }

    @Operation(summary = "规则评估执行")
    @PostMapping("/evaluate")
    public Result<Boolean> evaluateAndExecute(@RequestParam String triggerEvent,
                                                    @RequestParam Long customerId,
                                                    @RequestBody(required = false) Map<String, Object> eventData) {
        return Result.success(marketingTriggerService.evaluateAndExecute(triggerEvent, customerId, eventData));
    }

    @Operation(summary = "手动触发")
    @PostMapping("/{id}/manual")
    public Result<Boolean> manualTrigger(@PathVariable("id") Long triggerId,
                                             @RequestBody List<Long> customerIds) {
        return Result.success(marketingTriggerService.manualTrigger(triggerId, customerIds));
    }

    @Operation(summary = "分页查询触发日志")
    @GetMapping("/logs/page")
    public Result<PageResult<MarketingTriggerLog>> getTriggerLogs(PageQuery pageQuery,
                                                                  @RequestParam(required = false) Map<String, Object> params) {
        Page<MarketingTriggerLog> page = marketingTriggerService.getTriggerLogs(pageQuery, params);
        return Result.success(PageResult.of(page));
    }
}
