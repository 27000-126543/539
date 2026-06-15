package com.omnichannel.crm.controller.channel;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.dto.channel.AgentWorkStatsDTO;
import com.omnichannel.crm.entity.channel.SkillGroup;
import com.omnichannel.crm.entity.channel.SkillGroupUser;
import com.omnichannel.crm.service.channel.SkillGroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "技能组管理")
@RestController
@RequestMapping("/api/skill/group")
@RequiredArgsConstructor
public class SkillGroupController {

    private final SkillGroupService skillGroupService;

    @Operation(summary = "分页查询技能组")
    @GetMapping("/page")
    public Result<PageResult<SkillGroup>> page(PageQuery query,
                                               @RequestParam(required = false) String groupName,
                                               @RequestParam(required = false) String groupType,
                                               @RequestParam(required = false) Integer enabled) {
        IPage<SkillGroup> page = skillGroupService.page(query, groupName, groupType, enabled);
        return Result.success(PageResult.of(page));
    }

    @Operation(summary = "获取技能组详情")
    @GetMapping("/{id}")
    public Result<SkillGroup> getById(@PathVariable Long id) {
        return Result.success(skillGroupService.getById(id));
    }

    @Operation(summary = "新增技能组")
    @PostMapping
    public Result<Boolean> save(@RequestBody SkillGroup entity) {
        return Result.success(skillGroupService.save(entity));
    }

    @Operation(summary = "修改技能组")
    @PutMapping
    public Result<Boolean> update(@RequestBody SkillGroup entity) {
        return Result.success(skillGroupService.update(entity));
    }

    @Operation(summary = "删除技能组")
    @DeleteMapping("/{id}")
    public Result<Boolean> removeById(@PathVariable Long id) {
        return Result.success(skillGroupService.removeById(id));
    }

    @Operation(summary = "分页查询技能组成员")
    @GetMapping("/{skillGroupId}/users/page")
    public Result<PageResult<SkillGroupUser>> pageGroupUsers(PageQuery query,
                                                             @PathVariable Long skillGroupId,
                                                             @RequestParam(required = false) String workStatus,
                                                             @RequestParam(required = false) String keyword) {
        IPage<SkillGroupUser> page = skillGroupService.pageGroupUsers(query, skillGroupId, workStatus, keyword);
        return Result.success(PageResult.of(page));
    }

    @Operation(summary = "添加技能组成员")
    @PostMapping("/{skillGroupId}/users")
    public Result<Boolean> addUser(@PathVariable Long skillGroupId,
                                   @RequestBody AddUserRequest request) {
        return Result.success(skillGroupService.addUser(skillGroupId, request.getUserId(),
                request.getUserName(), request.getIsLeader()));
    }

    @Operation(summary = "移除技能组成员")
    @DeleteMapping("/users/{id}")
    public Result<Boolean> removeUser(@PathVariable Long id) {
        return Result.success(skillGroupService.removeUser(id));
    }

    @Operation(summary = "更新坐席工作状态")
    @PutMapping("/users/{userId}/status")
    public Result<Boolean> updateUserWorkStatus(@PathVariable Long userId,
                                                @RequestParam String workStatus) {
        return Result.success(skillGroupService.updateUserWorkStatus(userId, workStatus));
    }

    @Operation(summary = "坐席工作状态统计")
    @GetMapping("/stats")
    public Result<AgentWorkStatsDTO> workStats(@RequestParam(required = false) Long skillGroupId) {
        return Result.success(skillGroupService.workStats(skillGroupId));
    }

    @Operation(summary = "获取技能组成员列表")
    @GetMapping("/{skillGroupId}/users")
    public Result<List<SkillGroupUser>> listGroupUsers(@PathVariable Long skillGroupId) {
        return Result.success(skillGroupService.listGroupUsers(skillGroupId));
    }

    @Operation(summary = "获取可用坐席列表")
    @GetMapping("/{skillGroupId}/agents/available")
    public Result<List<SkillGroupUser>> listAvailableAgents(@PathVariable Long skillGroupId) {
        return Result.success(skillGroupService.listAvailableAgents(skillGroupId));
    }

    @Data
    public static class AddUserRequest {
        private Long userId;
        private String userName;
        private Integer isLeader;
    }
}
