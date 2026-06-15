package com.omnichannel.crm.controller.customer;

import com.omnichannel.crm.common.annotation.Log;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.dto.customer.CustomerInteractionQueryDTO;
import com.omnichannel.crm.dto.customer.CustomerInteractionSaveDTO;
import com.omnichannel.crm.service.customer.CustomerInteractionService;
import com.omnichannel.crm.vo.customer.CustomerInteractionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Tag(name = "客户交互记录管理", description = "客户交互记录CRUD及统计")
@RestController
@RequestMapping("/customer/interaction")
@RequiredArgsConstructor
public class CustomerInteractionController {

    private final CustomerInteractionService customerInteractionService;

    @Operation(summary = "分页查询交互记录")
    @GetMapping("/page")
    public Result<PageResult<CustomerInteractionVO>> page(CustomerInteractionQueryDTO dto) {
        return Result.success(customerInteractionService.page(dto));
    }

    @Operation(summary = "根据客户ID查询交互记录")
    @GetMapping("/list/{customerId}")
    public Result<List<CustomerInteractionVO>> listByCustomerId(@Parameter(description = "客户ID") @PathVariable Long customerId) {
        return Result.success(customerInteractionService.listByCustomerId(customerId));
    }

    @Operation(summary = "获取交互记录详情")
    @GetMapping("/{id}")
    public Result<CustomerInteractionVO> detail(@Parameter(description = "交互记录ID") @PathVariable Long id) {
        return Result.success(customerInteractionService.detail(id));
    }

    @Operation(summary = "新增交互记录")
    @Log("新增客户交互记录")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody CustomerInteractionSaveDTO dto) {
        return Result.success(customerInteractionService.create(dto));
    }

    @Operation(summary = "修改交互记录")
    @Log("修改客户交互记录")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody CustomerInteractionSaveDTO dto) {
        customerInteractionService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除交互记录")
    @Log("删除客户交互记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@Parameter(description = "交互记录ID") @PathVariable Long id) {
        customerInteractionService.delete(id);
        return Result.success();
    }

    @Operation(summary = "统计各渠道交互数")
    @GetMapping("/stats/channel")
    public Result<List<Map<String, Object>>> channelStats(
            @Parameter(description = "客户ID") @RequestParam(required = false) Long customerId,
            @Parameter(description = "开始时间") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return Result.success(customerInteractionService.channelStats(customerId, startTime, endTime));
    }

    @Operation(summary = "按时段统计交互数")
    @GetMapping("/stats/time")
    public Result<List<Map<String, Object>>> timeStats(
            @Parameter(description = "客户ID") @RequestParam(required = false) Long customerId,
            @Parameter(description = "开始时间") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @Parameter(description = "分组方式：day/week/month") @RequestParam(defaultValue = "day") String groupBy) {
        return Result.success(customerInteractionService.timeStats(customerId, startTime, endTime, groupBy));
    }
}
