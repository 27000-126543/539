package com.omnichannel.crm.controller.customer;

import com.omnichannel.crm.common.annotation.Log;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.dto.customer.CustomerContactQueryDTO;
import com.omnichannel.crm.dto.customer.CustomerContactSaveDTO;
import com.omnichannel.crm.service.customer.CustomerContactService;
import com.omnichannel.crm.vo.customer.CustomerContactVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "客户联系人管理", description = "客户联系人CRUD及主要联系人设置")
@RestController
@RequestMapping("/customer/contact")
@RequiredArgsConstructor
public class CustomerContactController {

    private final CustomerContactService customerContactService;

    @Operation(summary = "分页查询联系人列表")
    @GetMapping("/page")
    public Result<PageResult<CustomerContactVO>> page(CustomerContactQueryDTO dto) {
        return Result.success(customerContactService.page(dto));
    }

    @Operation(summary = "获取客户的所有联系人")
    @GetMapping("/list/{customerId}")
    public Result<List<CustomerContactVO>> listByCustomerId(@Parameter(description = "客户ID") @PathVariable Long customerId) {
        return Result.success(customerContactService.listByCustomerId(customerId));
    }

    @Operation(summary = "获取联系人详情")
    @GetMapping("/{id}")
    public Result<CustomerContactVO> detail(@Parameter(description = "联系人ID") @PathVariable Long id) {
        return Result.success(customerContactService.detail(id));
    }

    @Operation(summary = "新增联系人")
    @Log("新增客户联系人")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody CustomerContactSaveDTO dto) {
        return Result.success(customerContactService.create(dto));
    }

    @Operation(summary = "修改联系人")
    @Log("修改客户联系人")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody CustomerContactSaveDTO dto) {
        customerContactService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除联系人")
    @Log("删除客户联系人")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@Parameter(description = "联系人ID") @PathVariable Long id) {
        customerContactService.delete(id);
        return Result.success();
    }

    @Operation(summary = "设置为主要联系人")
    @Log("设置主要联系人")
    @PostMapping("/{id}/primary")
    public Result<Void> setPrimary(@Parameter(description = "联系人ID") @PathVariable Long id) {
        customerContactService.setPrimary(id);
        return Result.success();
    }
}
