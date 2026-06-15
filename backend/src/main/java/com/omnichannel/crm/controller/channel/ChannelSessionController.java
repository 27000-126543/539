package com.omnichannel.crm.controller.channel;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.dto.channel.SessionStatsDTO;
import com.omnichannel.crm.entity.channel.ChannelSession;
import com.omnichannel.crm.service.channel.ChannelSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "会话管理")
@RestController
@RequestMapping("/api/channel/session")
@RequiredArgsConstructor
public class ChannelSessionController {

    private final ChannelSessionService channelSessionService;

    @Operation(summary = "分页查询会话列表")
    @GetMapping("/page")
    public Result<PageResult<ChannelSession>> page(PageQuery query,
                                                   @RequestParam(required = false) String status,
                                                   @RequestParam(required = false) Long channelId,
                                                   @RequestParam(required = false) Long skillGroupId,
                                                   @RequestParam(required = false) Long agentUserId,
                                                   @RequestParam(required = false) String keyword) {
        IPage<ChannelSession> page = channelSessionService.page(query, status, channelId, skillGroupId, agentUserId, keyword);
        return Result.success(PageResult.of(page));
    }

    @Operation(summary = "获取会话详情")
    @GetMapping("/{id}")
    public Result<ChannelSession> detail(@PathVariable Long id) {
        return Result.success(channelSessionService.detail(id));
    }

    @Operation(summary = "创建会话")
    @PostMapping
    public Result<ChannelSession> create(@RequestBody ChannelSession entity) {
        return Result.success(channelSessionService.create(entity));
    }

    @Operation(summary = "分配坐席")
    @PutMapping("/{sessionId}/assign")
    public Result<Boolean> assignAgent(@PathVariable Long sessionId,
                                       @RequestBody AssignAgentRequest request) {
        return Result.success(channelSessionService.assignAgent(sessionId, request.getAgentUserId(), request.getAgentName()));
    }

    @Operation(summary = "接受会话")
    @PutMapping("/{sessionId}/accept")
    public Result<Boolean> accept(@PathVariable Long sessionId,
                                  @RequestParam Long agentUserId) {
        return Result.success(channelSessionService.accept(sessionId, agentUserId));
    }

    @Operation(summary = "关闭会话")
    @PutMapping("/{sessionId}/close")
    public Result<Boolean> close(@PathVariable Long sessionId,
                                 @RequestBody CloseRequest request) {
        return Result.success(channelSessionService.close(sessionId, request.getUserId(), request.getCloseReason()));
    }

    @Operation(summary = "转接会话")
    @PutMapping("/{sessionId}/transfer")
    public Result<Boolean> transfer(@PathVariable Long sessionId,
                                    @RequestBody TransferRequest request) {
        return Result.success(channelSessionService.transfer(sessionId, request.getFromAgentId(),
                request.getToAgentId(), request.getToAgentName(), request.getToSkillGroupId()));
    }

    @Operation(summary = "排队列表")
    @GetMapping("/queue")
    public Result<PageResult<ChannelSession>> queueList(PageQuery query,
                                                        @RequestParam(required = false) Long skillGroupId) {
        IPage<ChannelSession> page = channelSessionService.queueList(query, skillGroupId);
        return Result.success(PageResult.of(page));
    }

    @Operation(summary = "我的会话")
    @GetMapping("/my")
    public Result<PageResult<ChannelSession>> mySessions(PageQuery query,
                                                         @RequestParam Long agentUserId,
                                                         @RequestParam(required = false) String status) {
        IPage<ChannelSession> page = channelSessionService.mySessions(query, agentUserId, status);
        return Result.success(PageResult.of(page));
    }

    @Operation(summary = "实时状态统计")
    @GetMapping("/stats")
    public Result<SessionStatsDTO> realtimeStats() {
        return Result.success(channelSessionService.realtimeStats());
    }

    @Data
    public static class AssignAgentRequest {
        private Long agentUserId;
        private String agentName;
    }

    @Data
    public static class CloseRequest {
        private Long userId;
        private String closeReason;
    }

    @Data
    public static class TransferRequest {
        private Long fromAgentId;
        private Long toAgentId;
        private String toAgentName;
        private Long toSkillGroupId;
    }
}
