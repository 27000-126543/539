package com.omnichannel.crm.controller.channel;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.entity.channel.NluKnowledge;
import com.omnichannel.crm.service.channel.NluKnowledgeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "知识库管理")
@RestController
@RequestMapping("/api/nlu/knowledge")
@RequiredArgsConstructor
public class NluKnowledgeController {

    private final NluKnowledgeService nluKnowledgeService;

    @Operation(summary = "分页查询知识库")
    @GetMapping("/page")
    public Result<PageResult<NluKnowledge>> page(PageQuery query,
                                                 @RequestParam(required = false) Long categoryId,
                                                 @RequestParam(required = false) String title,
                                                 @RequestParam(required = false) String auditStatus,
                                                 @RequestParam(required = false) Integer enabled) {
        IPage<NluKnowledge> page = nluKnowledgeService.page(query, categoryId, title, auditStatus, enabled);
        return Result.success(PageResult.of(page));
    }

    @Operation(summary = "获取知识详情")
    @GetMapping("/{id}")
    public Result<NluKnowledge> getById(@PathVariable Long id) {
        nluKnowledgeService.incrementBrowse(id);
        return Result.success(nluKnowledgeService.getById(id));
    }

    @Operation(summary = "新增知识")
    @PostMapping
    public Result<Boolean> save(@RequestBody NluKnowledge entity) {
        return Result.success(nluKnowledgeService.save(entity));
    }

    @Operation(summary = "修改知识")
    @PutMapping
    public Result<Boolean> update(@RequestBody NluKnowledge entity) {
        return Result.success(nluKnowledgeService.update(entity));
    }

    @Operation(summary = "删除知识")
    @DeleteMapping("/{id}")
    public Result<Boolean> removeById(@PathVariable Long id) {
        return Result.success(nluKnowledgeService.removeById(id));
    }

    @Operation(summary = "审核知识")
    @PutMapping("/{id}/audit")
    public Result<Boolean> audit(@PathVariable Long id,
                                 @RequestBody AuditRequest request) {
        return Result.success(nluKnowledgeService.audit(id, request.getAuditBy(),
                request.getAuditStatus(), request.getAuditRemark()));
    }

    @Operation(summary = "搜索知识")
    @GetMapping("/search")
    public Result<List<NluKnowledge>> search(@RequestParam String keyword,
                                             @RequestParam(required = false) Integer limit) {
        return Result.success(nluKnowledgeService.search(keyword, limit));
    }

    @Operation(summary = "有用反馈")
    @PutMapping("/{id}/useful")
    public Result<Boolean> useful(@PathVariable Long id) {
        return Result.success(nluKnowledgeService.feedback(id, true));
    }

    @Operation(summary = "无用反馈")
    @PutMapping("/{id}/useless")
    public Result<Boolean> useless(@PathVariable Long id) {
        return Result.success(nluKnowledgeService.feedback(id, false));
    }

    @Data
    public static class AuditRequest {
        private Long auditBy;
        private String auditStatus;
        private String auditRemark;
    }
}
