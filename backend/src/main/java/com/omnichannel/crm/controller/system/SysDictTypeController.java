package com.omnichannel.crm.controller.system;

import com.omnichannel.crm.common.annotation.Log;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.dto.system.SysDictTypeDTO;
import com.omnichannel.crm.dto.system.SysDictTypeQueryDTO;
import com.omnichannel.crm.service.system.SysDictTypeService;
import com.omnichannel.crm.vo.system.SysDictTypeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "字典类型管理", description = "系统字典类型管理接口")
@RestController
@RequestMapping("/system/dict/type")
@RequiredArgsConstructor
public class SysDictTypeController {

    private final SysDictTypeService sysDictTypeService;

    @Operation(summary = "分页查询字典类型")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:dict:list')")
    public Result<PageResult<SysDictTypeVO>> page(SysDictTypeQueryDTO dto) {
        return Result.success(sysDictTypeService.page(dto));
    }

    @Operation(summary = "获取字典类型详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dict:query')")
    public Result<SysDictTypeVO> get(@PathVariable Long id) {
        return Result.success(sysDictTypeService.get(id));
    }

    @Operation(summary = "新增字典类型")
    @PostMapping
    @PreAuthorize("hasAuthority('system:dict:add')")
    @Log(title = "字典类型管理", businessType = "INSERT")
    public Result<Void> add(@Valid @RequestBody SysDictTypeDTO dto) {
        sysDictTypeService.add(dto);
        return Result.success();
    }

    @Operation(summary = "修改字典类型")
    @PutMapping
    @PreAuthorize("hasAuthority('system:dict:edit')")
    @Log(title = "字典类型管理", businessType = "UPDATE")
    public Result<Void> update(@Valid @RequestBody SysDictTypeDTO dto) {
        sysDictTypeService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除字典类型")
    @DeleteMapping("/{ids}")
    @PreAuthorize("hasAuthority('system:dict:remove')")
    @Log(title = "字典类型管理", businessType = "DELETE")
    public Result<Void> delete(@PathVariable List<Long> ids) {
        sysDictTypeService.delete(ids);
        return Result.success();
    }

    @Operation(summary = "获取所有字典类型列表")
    @GetMapping("/listAll")
    public Result<List<SysDictTypeVO>> listAll() {
        return Result.success(sysDictTypeService.listAll());
    }

    @Operation(summary = "刷新字典缓存")
    @DeleteMapping("/refreshCache")
    @PreAuthorize("hasAuthority('system:dict:remove')")
    public Result<Void> refreshCache() {
        sysDictTypeService.refreshCache();
        return Result.success();
    }
}
