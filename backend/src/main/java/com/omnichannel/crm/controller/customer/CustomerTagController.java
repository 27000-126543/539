package com.omnichannel.crm.controller.customer;

import com.omnichannel.crm.common.annotation.Log;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.dto.customer.CustomerTagQueryDTO;
import com.omnichannel.crm.dto.customer.CustomerTagSaveDTO;
import com.omnichannel.crm.service.customer.CustomerTagService;
import com.omnichannel.crm.vo.customer.CustomerTagVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "客户标签管理", description = "客户标签CRUD及规则管理")
@RestController
@RequestMapping("/customer/tag")
@RequiredArgsConstructor
public class CustomerTagController {

    private final CustomerTagService customerTagService;

    @Operation(summary = "分页查询标签列表")
    @GetMapping("/page")
    public Result<PageResult<CustomerTagVO>> page(CustomerTagQueryDTO dto) {
        return Result.success(customerTagService.page(dto));
    }

    @Operation(summary = "获取所有启用的标签")
    @GetMapping("/list")
    public Result<List<CustomerTagVO>> listAll() {
        return Result.success(customerTagService.listAll());
    }

    @Operation(summary = "获取标签详情")
    @GetMapping("/{id}")
    public Result<CustomerTagVO> detail(@Parameter(description = "标签ID") @PathVariable Long id) {
        return Result.success(customerTagService.detail(id));
    }

    @Operation(summary = "新增标签")
    @Log("新增客户标签")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody CustomerTagSaveDTO dto) {
        return Result.success(customerTagService.create(dto));
    }

    @Operation(summary = "修改标签")
    @Log("修改客户标签")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody CustomerTagSaveDTO dto) {
        customerTagService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除标签")
    @Log("删除客户标签")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@Parameter(description = "标签ID") @PathVariable Long id) {
        customerTagService.delete(id);
        return Result.success();
    }

    @Operation(summary = "启用标签")
    @Log("启用客户标签")
    @PostMapping("/{id}/enable")
    public Result<Void> enable(@Parameter(description = "标签ID") @PathVariable Long id) {
        customerTagService.enable(id);
        return Result.success();
    }

    @Operation(summary = "停用标签")
    @Log("停用客户标签")
    @PostMapping("/{id}/disable")
    public Result<Void> disable(@Parameter(description = "标签ID") @PathVariable Long id) {
        customerTagService.disable(id);
        return Result.success();
    }
}
