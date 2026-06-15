package com.omnichannel.crm.controller.workorder;

import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.dto.workorder.WorkOrderApprovalDTO;
import com.omnichannel.crm.dto.workorder.WorkOrderApprovalTransferDTO;
import com.omnichannel.crm.dto.workorder.WorkOrderSignDTO;
import com.omnichannel.crm.service.workorder.WorkOrderApprovalLogService;
import com.omnichannel.crm.service.workorder.WorkOrderApprovalService;
import com.omnichannel.crm.vo.workorder.WorkOrderApprovalLogVO;
import com.omnichannel.crm.vo.workorder.WorkOrderApprovalVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "工单审批管理")
@RestController
@RequestMapping("/workorder/approval")
@RequiredArgsConstructor
public class WorkOrderApprovalController {

    private final WorkOrderApprovalService workOrderApprovalService;
    private final WorkOrderApprovalLogService workOrderApprovalLogService;

    @Operation(summary = "待审批列表")
    @GetMapping("/pending")
    public Result<PageResult<WorkOrderApprovalVO>> pending(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long pageSize) {
        return Result.success(workOrderApprovalService.getPendingList(current, pageSize));
    }

    @Operation(summary = "我发起的审批")
    @GetMapping("/initiated")
    public Result<PageResult<WorkOrderApprovalVO>> initiated(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long pageSize) {
        return Result.success(workOrderApprovalService.getMyInitiated(current, pageSize));
    }

    @Operation(summary = "我审批过的")
    @GetMapping("/approved")
    public Result<PageResult<WorkOrderApprovalVO>> approved(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long pageSize) {
        return Result.success(workOrderApprovalService.getMyApproved(current, pageSize));
    }

    @Operation(summary = "审批通过")
    @PostMapping("/approve")
    public Result<Void> approve(@Valid @RequestBody WorkOrderApprovalDTO dto) {
        dto.setAction("PASS");
        workOrderApprovalService.approve(dto);
        return Result.success();
    }

    @Operation(summary = "审批驳回")
    @PostMapping("/reject")
    public Result<Void> reject(@Valid @RequestBody WorkOrderApprovalDTO dto) {
        dto.setAction("REJECT");
        workOrderApprovalService.reject(dto);
        return Result.success();
    }

    @Operation(summary = "加签")
    @PostMapping("/sign")
    public Result<Void> addSign(@Valid @RequestBody WorkOrderSignDTO dto) {
        workOrderApprovalService.addSign(dto);
        return Result.success();
    }

    @Operation(summary = "审批转办")
    @PostMapping("/transfer")
    public Result<Void> transfer(@Valid @RequestBody WorkOrderApprovalTransferDTO dto) {
        workOrderApprovalService.transfer(dto);
        return Result.success();
    }

    @Operation(summary = "会签审批")
    @PostMapping("/countersign")
    public Result<Void> countersign(@Valid @RequestBody WorkOrderApprovalDTO dto) {
        workOrderApprovalService.handleCountersign(dto);
        return Result.success();
    }

    @Operation(summary = "审批历史")
    @GetMapping("/history/{workOrderId}")
    public Result<List<WorkOrderApprovalVO>> history(@PathVariable Long workOrderId) {
        return Result.success(workOrderApprovalService.getApprovalHistory(workOrderId));
    }

    @Operation(summary = "审批轨迹日志")
    @GetMapping("/logs/{workOrderId}")
    public Result<List<WorkOrderApprovalLogVO>> logs(@PathVariable Long workOrderId) {
        return Result.success(workOrderApprovalLogService.getApprovalLogs(workOrderId));
    }
}
