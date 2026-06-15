package com.omnichannel.crm.controller.channel;

import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.entity.channel.AgentRecommend;
import com.omnichannel.crm.service.channel.AgentRecommendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "坐席推荐管理")
@RestController
@RequestMapping("/api/agent/recommend")
@RequiredArgsConstructor
public class AgentRecommendController {

    private final AgentRecommendService agentRecommendService;

    @Operation(summary = "生成坐席推荐回复")
    @PostMapping("/generate")
    public Result<List<AgentRecommend>> generate(@RequestParam Long sessionId,
                                                 @RequestParam String userMessage,
                                                 @RequestParam(required = false) Integer limit) {
        return Result.success(agentRecommendService.generate(sessionId, userMessage, limit));
    }

    @Operation(summary = "获取推荐详情")
    @GetMapping("/{id}")
    public Result<AgentRecommend> getById(@PathVariable Long id) {
        return Result.success(agentRecommendService.getById(id));
    }

    @Operation(summary = "标记采用推荐")
    @PutMapping("/{id}/adopt")
    public Result<Boolean> markAdopt(@PathVariable Long id,
                                     @RequestParam(required = false) Long userId) {
        return Result.success(agentRecommendService.markAdopt(id, userId));
    }

    @Operation(summary = "反馈有用")
    @PutMapping("/{id}/useful")
    public Result<Boolean> useful(@PathVariable Long id) {
        return Result.success(agentRecommendService.feedback(id, 1));
    }

    @Operation(summary = "反馈无用")
    @PutMapping("/{id}/useless")
    public Result<Boolean> useless(@PathVariable Long id) {
        return Result.success(agentRecommendService.feedback(id, -1));
    }
}
