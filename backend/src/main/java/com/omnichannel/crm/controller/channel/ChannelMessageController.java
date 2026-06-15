package com.omnichannel.crm.controller.channel;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.entity.channel.ChannelMessage;
import com.omnichannel.crm.service.channel.ChannelMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "消息管理")
@RestController
@RequestMapping("/api/channel/message")
@RequiredArgsConstructor
public class ChannelMessageController {

    private final ChannelMessageService channelMessageService;

    @Operation(summary = "分页查询消息")
    @GetMapping("/page")
    public Result<PageResult<ChannelMessage>> page(PageQuery query,
                                                   @RequestParam(required = false) Long sessionId,
                                                   @RequestParam(required = false) String senderType,
                                                   @RequestParam(required = false) String messageType,
                                                   @RequestParam(required = false) Integer readStatus) {
        IPage<ChannelMessage> page = channelMessageService.page(query, sessionId, senderType, messageType, readStatus);
        return Result.success(PageResult.of(page));
    }

    @Operation(summary = "发送消息")
    @PostMapping
    public Result<ChannelMessage> sendMessage(@RequestBody ChannelMessage message) {
        return Result.success(channelMessageService.sendMessage(message));
    }

    @Operation(summary = "撤回消息")
    @PutMapping("/{messageId}/recall")
    public Result<Boolean> recallMessage(@PathVariable Long messageId,
                                         @RequestParam Long recallBy) {
        return Result.success(channelMessageService.recallMessage(messageId, recallBy));
    }

    @Operation(summary = "标记已读")
    @PutMapping("/session/{sessionId}/read")
    public Result<Boolean> markRead(@PathVariable Long sessionId,
                                    @RequestBody MarkReadRequest request) {
        return Result.success(channelMessageService.markRead(sessionId, request.getUserId(), request.getUserType()));
    }

    @Operation(summary = "消息历史")
    @GetMapping("/history/{sessionId}")
    public Result<List<ChannelMessage>> history(@PathVariable Long sessionId,
                                                @RequestParam(required = false) Integer limit,
                                                @RequestParam(required = false) Long beforeMsgId) {
        return Result.success(channelMessageService.history(sessionId, limit, beforeMsgId));
    }

    @Data
    public static class MarkReadRequest {
        private Long userId;
        private String userType;
    }
}
