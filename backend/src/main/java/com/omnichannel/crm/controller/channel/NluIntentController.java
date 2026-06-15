package com.omnichannel.crm.controller.channel;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.dto.channel.NluMatchResult;
import com.omnichannel.crm.entity.channel.NluIntent;
import com.omnichannel.crm.service.channel.NluIntentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "NLU意图管理")
@RestController
@RequestMapping("/api/nlu/intent")
@RequiredArgsConstructor
public class NluIntentController {

    private final NluIntentService nluIntentService;

    @Operation(summary = "分页查询意图定义")
    @GetMapping("/page")
    public Result<PageResult<NluIntent>> page(PageQuery query,
                                              @RequestParam(required = false) String category,
                                              @RequestParam(required = false) String intentName,
                                              @RequestParam(required = false) Integer enabled) {
        IPage<NluIntent> page = nluIntentService.page(query, category, intentName, enabled);
        return Result.success(PageResult.of(page));
    }

    @Operation(summary = "获取意图详情")
    @GetMapping("/{id}")
    public Result<NluIntent> getById(@PathVariable Long id) {
        return Result.success(nluIntentService.getById(id));
    }

    @Operation(summary = "新增意图定义")
    @PostMapping
    public Result<Boolean> save(@RequestBody NluIntent entity) {
        return Result.success(nluIntentService.save(entity));
    }

    @Operation(summary = "修改意图定义")
    @PutMapping
    public Result<Boolean> update(@RequestBody NluIntent entity) {
        return Result.success(nluIntentService.update(entity));
    }

    @Operation(summary = "删除意图定义")
    @DeleteMapping("/{id}")
    public Result<Boolean> removeById(@PathVariable Long id) {
        return Result.success(nluIntentService.removeById(id));
    }

    @Operation(summary = "启用意图")
    @PutMapping("/{id}/enable")
    public Result<Boolean> enable(@PathVariable Long id) {
        return Result.success(nluIntentService.enable(id));
    }

    @Operation(summary = "停用意图")
    @PutMapping("/{id}/disable")
    public Result<Boolean> disable(@PathVariable Long id) {
        return Result.success(nluIntentService.disable(id));
    }

    @Operation(summary = "根据文本匹配意图")
    @PostMapping("/match")
    public Result<NluMatchResult> matchByText(@RequestParam String text) {
        return Result.success(nluIntentService.matchByText(text));
    }

    @Operation(summary = "获取启用的意图列表")
    @GetMapping("/enabled")
    public Result<List<NluIntent>> listEnabled() {
        return Result.success(nluIntentService.listEnabled());
    }
}
