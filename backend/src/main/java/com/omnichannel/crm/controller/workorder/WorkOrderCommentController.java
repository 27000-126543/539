package com.omnichannel.crm.controller.workorder;

import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.dto.workorder.WorkOrderCommentCreateDTO;
import com.omnichannel.crm.service.workorder.WorkOrderCommentService;
import com.omnichannel.crm.vo.workorder.WorkOrderCommentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "工单评论管理")
@RestController
@RequestMapping("/workorder/comment")
@RequiredArgsConstructor
public class WorkOrderCommentController {

    private final WorkOrderCommentService workOrderCommentService;

    @Operation(summary = "分页查询评论")
    @GetMapping("/page")
    public Result<PageResult<WorkOrderCommentVO>> page(
            @RequestParam(required = false) Long workOrderId,
            @RequestParam(required = false) Integer isInternal,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long pageSize) {
        return Result.success(workOrderCommentService.pageQuery(workOrderId, isInternal, current, pageSize));
    }

    @Operation(summary = "创建评论")
    @PostMapping
    public Result<WorkOrderCommentVO> create(@Valid @RequestBody WorkOrderCommentCreateDTO dto) {
        return Result.success(workOrderCommentService.create(dto));
    }

    @Operation(summary = "删除评论")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        workOrderCommentService.delete(id);
        return Result.success();
    }

    @Operation(summary = "按工单获取评论列表（树状结构）")
    @GetMapping("/list/{workOrderId}")
    public Result<List<WorkOrderCommentVO>> listByWorkOrder(
            @PathVariable Long workOrderId,
            @RequestParam(required = false) Integer isInternal) {
        return Result.success(workOrderCommentService.getCommentsByWorkOrder(workOrderId, isInternal));
    }
}
