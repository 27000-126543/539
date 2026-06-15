package com.omnichannel.crm.controller.customer;

import com.omnichannel.crm.common.annotation.Log;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.dto.customer.*;
import com.omnichannel.crm.service.customer.CustomerService;
import com.omnichannel.crm.service.customer.CustomerTagService;
import com.omnichannel.crm.vo.customer.Customer360ViewVO;
import com.omnichannel.crm.vo.customer.CustomerDashboardVO;
import com.omnichannel.crm.vo.customer.CustomerTagVO;
import com.omnichannel.crm.vo.customer.CustomerVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "客户管理", description = "客户全生命周期管理")
@RestController
@RequestMapping("/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final CustomerTagService customerTagService;

    @Operation(summary = "分页查询客户列表")
    @GetMapping("/page")
    public Result<PageResult<CustomerVO>> page(CustomerQueryDTO dto) {
        return Result.success(customerService.page(dto));
    }

    @Operation(summary = "获取客户详情")
    @GetMapping("/{id}")
    public Result<CustomerVO> detail(@Parameter(description = "客户ID") @PathVariable Long id) {
        return Result.success(customerService.detail(id));
    }

    @Operation(summary = "新增客户")
    @Log("新增客户")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody CustomerSaveDTO dto) {
        return Result.success(customerService.create(dto));
    }

    @Operation(summary = "修改客户")
    @Log("修改客户")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody CustomerSaveDTO dto) {
        customerService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除客户")
    @Log("删除客户")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@Parameter(description = "客户ID") @PathVariable Long id) {
        customerService.delete(id);
        return Result.success();
    }

    @Operation(summary = "批量删除客户")
    @Log("批量删除客户")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        customerService.batchDelete(ids);
        return Result.success();
    }

    @Operation(summary = "分配客户负责人")
    @Log("分配客户负责人")
    @PostMapping("/assign")
    public Result<Void> assignOwner(@Valid @RequestBody CustomerAssignDTO dto) {
        customerService.assignOwner(dto);
        return Result.success();
    }

    @Operation(summary = "批量分配/解绑标签")
    @Log("批量分配客户标签")
    @PostMapping("/tags")
    public Result<Void> batchTags(@Valid @RequestBody CustomerBatchTagDTO dto) {
        customerService.batchTags(dto);
        return Result.success();
    }

    @Operation(summary = "修改客户等级/状态/生命周期")
    @Log("修改客户等级/状态")
    @PostMapping("/level")
    public Result<Void> updateLevel(@Valid @RequestBody CustomerUpdateLevelDTO dto) {
        customerService.updateLevel(dto);
        return Result.success();
    }

    @Operation(summary = "获取Dashboard统计概览")
    @GetMapping("/dashboard")
    public Result<CustomerDashboardVO> dashboard() {
        return Result.success(customerService.dashboard());
    }

    @Operation(summary = "获取客户360度画像视图")
    @GetMapping("/{id}/portrait")
    public Result<Customer360ViewVO> get360View(@Parameter(description = "客户ID") @PathVariable Long id) {
        return Result.success(customerService.get360View(id));
    }

    @Operation(summary = "获取客户标签列表")
    @GetMapping("/{id}/tags")
    public Result<List<CustomerTagVO>> getCustomerTags(@Parameter(description = "客户ID") @PathVariable Long id) {
        return Result.success(customerTagService.listByCustomerId(id));
    }

    @Operation(summary = "导出客户数据")
    @Log("导出客户数据")
    @GetMapping("/export")
    public void export(CustomerQueryDTO dto, HttpServletResponse response) {
        customerService.exportExcel(dto, response);
    }

    @Operation(summary = "导入客户数据")
    @Log("导入客户数据")
    @PostMapping("/import")
    public Result<Void> importExcel(@Parameter(description = "Excel文件") @RequestParam("file") MultipartFile file) {
        customerService.importExcel(file);
        return Result.success();
    }
}
