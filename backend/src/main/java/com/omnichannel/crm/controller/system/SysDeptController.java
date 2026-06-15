package com.omnichannel.crm.controller.system;

import com.omnichannel.crm.common.annotation.Log;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.dto.system.SysDeptDTO;
import com.omnichannel.crm.dto.system.SysDeptQueryDTO;
import com.omnichannel.crm.service.system.SysDeptService;
import com.omnichannel.crm.vo.system.SysDeptVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "部门管理", description = "系统部门管理接口")
@RestController
@RequestMapping("/system/dept")
@RequiredArgsConstructor
public class SysDeptController {

    private final SysDeptService sysDeptService;

    @Operation(summary = "获取部门树列表")
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('system:dept:list')")
    public Result<List<SysDeptVO>> tree(SysDeptQueryDTO dto) {
        return Result.success(sysDeptService.tree(dto));
    }

    @Operation(summary = "获取部门详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dept:query')")
    public Result<SysDeptVO> get(@PathVariable Long id) {
        return Result.success(sysDeptService.get(id));
    }

    @Operation(summary = "新增部门")
    @PostMapping
    @PreAuthorize("hasAuthority('system:dept:add')")
    @Log(title = "部门管理", businessType = "INSERT")
    public Result<Void> add(@Valid @RequestBody SysDeptDTO dto) {
        sysDeptService.add(dto);
        return Result.success();
    }

    @Operation(summary = "修改部门")
    @PutMapping
    @PreAuthorize("hasAuthority('system:dept:edit')")
    @Log(title = "部门管理", businessType = "UPDATE")
    public Result<Void> update(@Valid @RequestBody SysDeptDTO dto) {
        sysDeptService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除部门")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dept:remove')")
    @Log(title = "部门管理", businessType = "DELETE")
    public Result<Void> delete(@PathVariable Long id) {
        sysDeptService.delete(id);
        return Result.success();
    }

    @Operation(summary = "获取所有部门列表")
    @GetMapping("/listAll")
    public Result<List<SysDeptVO>> listAll() {
        return Result.success(sysDeptService.listAll());
    }
}
