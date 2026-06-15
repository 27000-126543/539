package com.omnichannel.crm.controller.marketing;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.entity.marketing.MarketingAbTest;
import com.omnichannel.crm.service.marketing.MarketingAbTestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "A/B测试管理")
@RestController
@RequestMapping("/marketing/abtest")
public class MarketingAbTestController {

    @Resource
    private MarketingAbTestService marketingAbTestService;

    @Operation(summary = "分页查询A/B测试列表")
    @GetMapping("/page")
    public Result<PageResult<MarketingAbTest>> page(PageQuery pageQuery,
                                                    @RequestParam(required = false) Map<String, Object> params) {
        Page<MarketingAbTest> page = marketingAbTestService.pageList(pageQuery, params);
        return Result.success(PageResult.of(page));
    }

    @Operation(summary = "获取A/B测试详情")
    @GetMapping("/{id}")
    public Result<MarketingAbTest> getDetail(@PathVariable Long id) {
        return Result.success(marketingAbTestService.getDetail(id));
    }

    @Operation(summary = "创建A/B测试")
    @PostMapping
    public Result<Boolean> create(@RequestBody MarketingAbTest abTest) {
        return Result.success(marketingAbTestService.createAbTest(abTest));
    }

    @Operation(summary = "更新A/B测试")
    @PutMapping
    public Result<Boolean> update(@RequestBody MarketingAbTest abTest) {
        return Result.success(marketingAbTestService.updateAbTest(abTest));
    }

    @Operation(summary = "删除A/B测试")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(marketingAbTestService.deleteAbTest(id));
    }

    @Operation(summary = "启动A/B测试")
    @PostMapping("/{id}/start")
    public Result<Boolean> start(@PathVariable Long id) {
        return Result.success(marketingAbTestService.startAbTest(id));
    }

    @Operation(summary = "结束A/B测试")
    @PostMapping("/{id}/end")
    public Result<Boolean> end(@PathVariable Long id) {
        return Result.success(marketingAbTestService.endAbTest(id));
    }

    @Operation(summary = "变体数据统计")
    @GetMapping("/{id}/variant-stats")
    public Result<Map<String, Object>> getVariantStats(@PathVariable Long id) {
        return Result.success(marketingAbTestService.getVariantStats(id));
    }

    @Operation(summary = "显著性判断")
    @GetMapping("/{id}/significance")
    public Result<Map<String, Object>> checkSignificance(@PathVariable Long id) {
        return Result.success(marketingAbTestService.checkSignificance(id));
    }

    @Operation(summary = "得出结论")
    @PostMapping("/{id}/conclusion")
    public Result<String> drawConclusion(@PathVariable Long id) {
        return Result.success(marketingAbTestService.drawConclusion(id));
    }
}
