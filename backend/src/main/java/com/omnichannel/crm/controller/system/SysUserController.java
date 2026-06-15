package com.omnichannel.crm.controller.system;

import com.omnichannel.crm.common.annotation.Log;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.dto.system.*;
import com.omnichannel.crm.service.system.SysUserService;
import com.omnichannel.crm.vo.system.SysUserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "用户管理", description = "系统用户管理接口")
@RestController
@RequestMapping("/system/user")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService sysUserService;

    @Operation(summary = "分页查询用户")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:user:list')")
    public Result<PageResult<SysUserVO>> page(SysUserQueryDTO dto) {
        return Result.success(sysUserService.page(dto));
    }

    @Operation(summary = "获取用户详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:query')")
    public Result<SysUserVO> get(@PathVariable Long id) {
        return Result.success(sysUserService.get(id));
    }

    @Operation(summary = "新增用户")
    @PostMapping
    @PreAuthorize("hasAuthority('system:user:add')")
    @Log(title = "用户管理", businessType = "INSERT")
    public Result<Void> add(@Valid @RequestBody SysUserDTO dto) {
        sysUserService.add(dto);
        return Result.success();
    }

    @Operation(summary = "修改用户")
    @PutMapping
    @PreAuthorize("hasAuthority('system:user:edit')")
    @Log(title = "用户管理", businessType = "UPDATE")
    public Result<Void> update(@Valid @RequestBody SysUserDTO dto) {
        sysUserService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{ids}")
    @PreAuthorize("hasAuthority('system:user:remove')")
    @Log(title = "用户管理", businessType = "DELETE")
    public Result<Void> delete(@PathVariable List<Long> ids) {
        sysUserService.delete(ids);
        return Result.success();
    }

    @Operation(summary = "重置密码")
    @PutMapping("/resetPassword")
    @PreAuthorize("hasAuthority('system:user:resetPwd')")
    @Log(title = "用户管理", businessType = "UPDATE")
    public Result<Void> resetPassword(@Valid @RequestBody ResetPasswordDTO dto) {
        sysUserService.resetPassword(dto);
        return Result.success();
    }

    @Operation(summary = "修改用户状态")
    @PutMapping("/updateStatus")
    @PreAuthorize("hasAuthority('system:user:edit')")
    @Log(title = "用户管理", businessType = "UPDATE")
    public Result<Void> updateStatus(@Valid @RequestBody UpdateStatusDTO dto) {
        sysUserService.updateStatus(dto);
        return Result.success();
    }

    @Operation(summary = "分配角色")
    @PutMapping("/assignRoles")
    @PreAuthorize("hasAuthority('system:user:edit')")
    @Log(title = "用户管理", businessType = "UPDATE")
    public Result<Void> assignRoles(@Valid @RequestBody AssignRolesDTO dto) {
        sysUserService.assignRoles(dto);
        return Result.success();
    }

    @Operation(summary = "导入用户")
    @PostMapping("/importData")
    @PreAuthorize("hasAuthority('system:user:import')")
    @Log(title = "用户管理", businessType = "INSERT")
    public Result<Void> importData(@RequestParam("file") MultipartFile file,
                                   @RequestParam(value = "updateSupport", defaultValue = "false") boolean updateSupport) {
        sysUserService.importData(file, updateSupport);
        return Result.success();
    }

    @Operation(summary = "导出用户")
    @GetMapping("/exportData")
    @PreAuthorize("hasAuthority('system:user:export')")
    @Log(title = "用户管理", businessType = "OTHER")
    public void exportData(SysUserQueryDTO dto, HttpServletResponse response) {
        sysUserService.exportData(dto, response);
    }
}
