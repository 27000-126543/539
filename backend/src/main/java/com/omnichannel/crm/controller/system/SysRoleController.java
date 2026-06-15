package com.omnichannel.crm.controller.system;

import com.omnichannel.crm.common.annotation.Log;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.dto.system.SysRoleDTO;
import com.omnichannel.crm.dto.system.SysRoleQueryDTO;
import com.omnichannel.crm.service.system.SysRoleService;
import com.omnichannel.crm.vo.system.SysRoleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@Tag(name = "角色管理", description = "系统角色管理接口")
@RestController
@RequestMapping("/system/role")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService sysRoleService;

    @Operation(summary = "分页查询角色")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:role:list')")
    public Result<PageResult<SysRoleVO>> page(SysRoleQueryDTO dto) {
        return Result.success(sysRoleService.page(dto));
    }

    @Operation(summary = "获取角色详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:role:query')")
    public Result<SysRoleVO> get(@PathVariable Long id) {
        return Result.success(sysRoleService.get(id));
    }

    @Operation(summary = "新增角色")
    @PostMapping
    @PreAuthorize("hasAuthority('system:role:add')")
    @Log(title = "角色管理", businessType = "INSERT")
    public Result<Void> add(@Valid @RequestBody SysRoleDTO dto) {
        sysRoleService.add(dto);
        return Result.success();
    }

    @Operation(summary = "修改角色")
    @PutMapping
    @PreAuthorize("hasAuthority('system:role:edit')")
    @Log(title = "角色管理", businessType = "UPDATE")
    public Result<Void> update(@Valid @RequestBody SysRoleDTO dto) {
        sysRoleService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除角色")
    @DeleteMapping("/{ids}")
    @PreAuthorize("hasAuthority('system:role:remove')")
    @Log(title = "角色管理", businessType = "DELETE")
    public Result<Void> delete(@PathVariable List<Long> ids) {
        sysRoleService.delete(ids);
        return Result.success();
    }

    @Operation(summary = "分配菜单权限")
    @PutMapping("/assignMenus")
    @PreAuthorize("hasAuthority('system:role:edit')")
    @Log(title = "角色管理", businessType = "UPDATE")
    public Result<Void> assignMenus(@Valid @RequestBody SysRoleDTO dto) {
        sysRoleService.assignMenus(dto);
        return Result.success();
    }

    @Operation(summary = "分配数据权限")
    @PutMapping("/assignDataScope")
    @PreAuthorize("hasAuthority('system:role:edit')")
    @Log(title = "角色管理", businessType = "UPDATE")
    public Result<Void> assignDataScope(@Valid @RequestBody SysRoleDTO dto) {
        sysRoleService.assignDataScope(dto);
        return Result.success();
    }

    @Operation(summary = "获取用户角色ID列表")
    @GetMapping("/getRoleIdsByUserId/{userId}")
    public Result<List<Long>> getRoleIdsByUserId(@PathVariable Long userId) {
        return Result.success(sysRoleService.getRoleIdsByUserId(userId));
    }

    @Operation(summary = "获取角色编码列表")
    @GetMapping("/getRoleKeysByUserId/{userId}")
    public Result<Set<String>> getRoleKeysByUserId(@PathVariable Long userId) {
        return Result.success(sysRoleService.getRoleKeysByUserId(userId));
    }

    @Operation(summary = "获取所有角色列表")
    @GetMapping("/listAll")
    public Result<List<SysRoleVO>> listAll() {
        return Result.success(sysRoleService.listAll());
    }
}
