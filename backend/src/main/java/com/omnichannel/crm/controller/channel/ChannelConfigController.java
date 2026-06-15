package com.omnichannel.crm.controller.channel;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.entity.channel.ChannelConfig;
import com.omnichannel.crm.service.channel.ChannelConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "渠道配置管理")
@RestController
@RequestMapping("/api/channel/config")
@RequiredArgsConstructor
public class ChannelConfigController {

    private final ChannelConfigService channelConfigService;

    @Operation(summary = "分页查询渠道配置")
    @GetMapping("/page")
    public Result<PageResult<ChannelConfig>> page(PageQuery query,
                                                  @RequestParam(required = false) String channelType,
                                                  @RequestParam(required = false) String channelName,
                                                  @RequestParam(required = false) Integer enabled) {
        IPage<ChannelConfig> page = channelConfigService.page(query, channelType, channelName, enabled);
        return Result.success(PageResult.of(page));
    }

    @Operation(summary = "获取渠道配置详情")
    @GetMapping("/{id}")
    public Result<ChannelConfig> getById(@PathVariable Long id) {
        return Result.success(channelConfigService.getById(id));
    }

    @Operation(summary = "新增渠道配置")
    @PostMapping
    public Result<Boolean> save(@RequestBody ChannelConfig entity) {
        return Result.success(channelConfigService.save(entity));
    }

    @Operation(summary = "修改渠道配置")
    @PutMapping
    public Result<Boolean> update(@RequestBody ChannelConfig entity) {
        return Result.success(channelConfigService.update(entity));
    }

    @Operation(summary = "删除渠道配置")
    @DeleteMapping("/{id}")
    public Result<Boolean> removeById(@PathVariable Long id) {
        return Result.success(channelConfigService.removeById(id));
    }

    @Operation(summary = "启用渠道")
    @PutMapping("/{id}/enable")
    public Result<Boolean> enable(@PathVariable Long id) {
        return Result.success(channelConfigService.enable(id));
    }

    @Operation(summary = "停用渠道")
    @PutMapping("/{id}/disable")
    public Result<Boolean> disable(@PathVariable Long id) {
        return Result.success(channelConfigService.disable(id));
    }

    @Operation(summary = "获取启用的渠道列表")
    @GetMapping("/enabled")
    public Result<List<ChannelConfig>> listEnabled() {
        return Result.success(channelConfigService.listEnabled());
    }

    @Operation(summary = "按类型获取启用的渠道列表")
    @GetMapping("/enabled/type/{channelType}")
    public Result<List<ChannelConfig>> listEnabledByType(@PathVariable String channelType) {
        return Result.success(channelConfigService.listEnabledByType(channelType));
    }
}
