package com.omnichannel.crm.controller.workorder;

import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.dto.workorder.WorkOrderFlowCreateDTO;
import com.omnichannel.crm.dto.workorder.WorkOrderFlowUpdateDTO;
import com.omnichannel.crm.entity.workorder.WorkOrderFlow;
import com.omnichannel.crm.service.workorder.WorkOrderFlowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "工单审批流程管理")
@RestController
@RequestMapping("/workorder/flow")
@RequiredArgsConstructor
public class WorkOrderFlowController {

    private final WorkOrderFlowService workOrderFlowService;

    @Operation(summary = "分页查询流程")
    @GetMapping("/page")
    public Result<PageResult<WorkOrderFlow>> page(
            @RequestParam(required = false) String flowName,
            @RequestParam(required = false) String orderType,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long pageSize) {
        return Result.success(workOrderFlowService.pageQuery(flowName, orderType, status, current, pageSize));
    }

    @Operation(summary = "创建流程")
    @PostMapping
    public Result<WorkOrderFlow> create(@Valid @RequestBody WorkOrderFlowCreateDTO dto) {
        return Result.success(workOrderFlowService.create(dto));
    }

    @Operation(summary = "修改流程")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody WorkOrderFlowUpdateDTO dto) {
        workOrderFlowService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除流程")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        workOrderFlowService.delete(id);
        return Result.success();
    }

    @Operation(summary = "流程详情")
    @GetMapping("/{id}")
    public Result<WorkOrderFlow> detail(@PathVariable Long id) {
        return Result.success(workOrderFlowService.detail(id));
    }

    @Operation(summary = "按类型获取启用流程")
    @GetMapping("/enabled/{orderType}")
    public Result<List<WorkOrderFlow>> getEnabledByType(@PathVariable String orderType) {
        return Result.success(workOrderFlowService.getEnabledFlowsByType(orderType));
    }

    @Operation(summary = "创建新版本")
    @PostMapping("/version/{id}")
    public Result<WorkOrderFlow> createNewVersion(@PathVariable Long id) {
        return Result.success(workOrderFlowService.createNewVersion(id));
    }
}
