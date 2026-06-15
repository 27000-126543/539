package com.omnichannel.crm.controller.system;

import com.omnichannel.crm.common.annotation.Log;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.Result;
import com.omnichannel.crm.dto.system.SysDictDataDTO;
import com.omnichannel.crm.dto.system.SysDictDataQueryDTO;
import com.omnichannel.crm.service.system.SysDictDataService;
import com.omnichannel.crm.vo.system.SysDictDataVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "字典数据管理", description = "系统字典数据管理接口")
@RestController
@RequestMapping("/system/dict/data")
@RequiredArgsConstructor
public class SysDictDataController {

    private final SysDictDataService sysDictDataService;

    @Operation(summary = "分页查询字典数据")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:dict:list')")
    public Result<PageResult<SysDictDataVO>> page(SysDictDataQueryDTO dto) {
        return Result.success(sysDictDataService.page(dto));
    }

    @Operation(summary = "获取字典数据详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dict:query')")
    public Result<SysDictDataVO> get(@PathVariable Long id) {
        return Result.success(sysDictDataService.get(id));
    }

    @Operation(summary = "新增字典数据")
    @PostMapping
    @PreAuthorize("hasAuthority('system:dict:add')")
    @Log(title = "字典数据管理", businessType = "INSERT")
    public Result<Void> add(@Valid @RequestBody SysDictDataDTO dto) {
        sysDictDataService.add(dto);
        return Result.success();
    }

    @Operation(summary = "修改字典数据")
    @PutMapping
    @PreAuthorize("hasAuthority('system:dict:edit')")
    @Log(title = "字典数据管理", businessType = "UPDATE")
    public Result<Void> update(@Valid @RequestBody SysDictDataDTO dto) {
        sysDictDataService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除字典数据")
    @DeleteMapping("/{ids}")
    @PreAuthorize("hasAuthority('system:dict:remove')")
    @Log(title = "字典数据管理", businessType = "DELETE")
    public Result<Void> delete(@PathVariable List<Long> ids) {
        sysDictDataService.delete(ids);
        return Result.success();
    }

    @Operation(summary = "根据字典类型获取字典数据")
    @GetMapping("/type/{dictType}")
    public Result<List<SysDictDataVO>> listByDictType(@PathVariable String dictType) {
        return Result.success(sysDictDataService.listByDictType(dictType));
    }
}
