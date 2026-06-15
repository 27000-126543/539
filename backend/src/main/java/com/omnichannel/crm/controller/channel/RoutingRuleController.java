package com.omnichannel.crm.controller.channel;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.dto.channel.RoutingContextDTO;
import com.omnichannel.crm.dto.channel.RoutingDecisionDTO;
import com.omnichannel.crm.entity.channel.RoutingRule;
import com.omnichannel.crm.service.channel.RoutingRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "路由规则管理")
@RestController
@RequestMapping("/api/routing/rule")
@RequiredArgsConstructor
public class RoutingRuleController {

    private final RoutingRuleService routingRuleService;

    @Operation(summary = "分页查询路由规则")
    @GetMapping("/page")
    public Result<PageResult<RoutingRule>> page(PageQuery query,
                                                @RequestParam(required = false) String ruleType,
                                                @RequestParam(required = false) String ruleName,
                                                @RequestParam(required = false) Integer enabled) {
        IPage<RoutingRule> page = routingRuleService.page(query, ruleType, ruleName, enabled);
        return Result.success(PageResult.of(page));
    }

    @Operation(summary = "获取路由规则详情")
    @GetMapping("/{id}")
    public Result<RoutingRule> getById(@PathVariable Long id) {
        return Result.success(routingRuleService.getById(id));
    }

    @Operation(summary = "新增路由规则")
    @PostMapping
    public Result<Boolean> save(@RequestBody RoutingRule entity) {
        return Result.success(routingRuleService.save(entity));
    }

    @Operation(summary = "修改路由规则")
    @PutMapping
    public Result<Boolean> update(@RequestBody RoutingRule entity) {
        return Result.success(routingRuleService.update(entity));
    }

    @Operation(summary = "删除路由规则")
    @DeleteMapping("/{id}")
    public Result<Boolean> removeById(@PathVariable Long id) {
        return Result.success(routingRuleService.removeById(id));
    }

    @Operation(summary = "启用路由规则")
    @PutMapping("/{id}/enable")
    public Result<Boolean> enable(@PathVariable Long id) {
        return Result.success(routingRuleService.enable(id));
    }

    @Operation(summary = "停用路由规则")
    @PutMapping("/{id}/disable")
    public Result<Boolean> disable(@PathVariable Long id) {
        return Result.success(routingRuleService.disable(id));
    }

    @Operation(summary = "执行路由决策")
    @PostMapping("/execute")
    public Result<RoutingDecisionDTO> execute(@RequestBody RoutingContextDTO context) {
        return Result.success(routingRuleService.execute(context));
    }

    @Operation(summary = "获取启用的路由规则列表")
    @GetMapping("/enabled")
    public Result<List<RoutingRule>> listEnabled() {
        return Result.success(routingRuleService.listEnabled());
    }
}
