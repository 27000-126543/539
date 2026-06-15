package com.omnichannel.crm.service.system.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.common.exception.BusinessException;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.ResultCode;
import com.omnichannel.crm.dto.system.SysRoleDTO;
import com.omnichannel.crm.dto.system.SysRoleQueryDTO;
import com.omnichannel.crm.entity.system.*;
import com.omnichannel.crm.mapper.system.*;
import com.omnichannel.crm.service.system.SysRoleService;
import com.omnichannel.crm.vo.system.SysRoleVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final SysRoleDeptMapper sysRoleDeptMapper;
    private final SysUserRoleMapper sysUserRoleMapper;

    @Override
    public PageResult<SysRoleVO> page(SysRoleQueryDTO dto) {
        LambdaQueryWrapper<SysRole> wrapper = buildQueryWrapper(dto);
        IPage<SysRole> page = baseMapper.selectPage(dto.toPage(), wrapper);
        return PageResult.of(page.convert(this::convertToVO));
    }

    private LambdaQueryWrapper<SysRole> buildQueryWrapper(SysRoleQueryDTO dto) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(dto.getRoleName()), SysRole::getRoleName, dto.getRoleName())
                .like(StrUtil.isNotBlank(dto.getRoleCode()), SysRole::getRoleCode, dto.getRoleCode())
                .like(StrUtil.isNotBlank(dto.getRoleKey()), SysRole::getRoleKey, dto.getRoleKey())
                .eq(dto.getStatus() != null, SysRole::getStatus, dto.getStatus())
                .orderByAsc(SysRole::getOrderNum);
        return wrapper;
    }

    @Override
    public SysRoleVO get(Long id) {
        SysRole role = getById(id);
        if (role == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        SysRoleVO vo = convertToVO(role);
        vo.setMenuIds(sysRoleMenuMapper.selectMenuIdsByRoleId(id));
        vo.setDeptIds(sysRoleDeptMapper.selectList(new LambdaQueryWrapper<SysRoleDept>()
                        .eq(SysRoleDept::getRoleId, id))
                .stream().map(SysRoleDept::getDeptId).collect(Collectors.toList()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(SysRoleDTO dto) {
        checkRoleCodeUnique(null, dto.getRoleCode());
        checkRoleKeyUnique(null, dto.getRoleKey());

        SysRole role = BeanUtil.copyProperties(dto, SysRole.class);
        role.setDataScope(dto.getDataScope() != null ? dto.getDataScope() : 1);
        role.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        save(role);

        saveRoleMenus(role.getId(), dto.getMenuIds());
        saveRoleDepts(role.getId(), dto.getDeptIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SysRoleDTO dto) {
        SysRole exist = getById(dto.getId());
        if (exist == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        checkRoleCodeUnique(dto.getId(), dto.getRoleCode());
        checkRoleKeyUnique(dto.getId(), dto.getRoleKey());

        SysRole role = BeanUtil.copyProperties(dto, SysRole.class);
        updateById(role);

        sysRoleMenuMapper.deleteByRoleId(dto.getId());
        saveRoleMenus(dto.getId(), dto.getMenuIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> ids) {
        for (Long id : ids) {
            Long count = sysUserRoleMapper.selectCount(new LambdaQueryWrapper<SysUserRole>()
                    .eq(SysUserRole::getRoleId, id));
            if (count > 0) {
                throw new BusinessException("角色已被用户使用，不能删除");
            }
        }
        removeByIds(ids);
        for (Long id : ids) {
            sysRoleMenuMapper.deleteByRoleId(id);
            sysRoleDeptMapper.deleteByRoleId(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignMenus(SysRoleDTO dto) {
        SysRole exist = getById(dto.getId());
        if (exist == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        sysRoleMenuMapper.deleteByRoleId(dto.getId());
        saveRoleMenus(dto.getId(), dto.getMenuIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignDataScope(SysRoleDTO dto) {
        SysRole exist = getById(dto.getId());
        if (exist == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        exist.setDataScope(dto.getDataScope());
        updateById(exist);

        sysRoleDeptMapper.deleteByRoleId(dto.getId());
        if (dto.getDataScope() != null && dto.getDataScope() == 5) {
            saveRoleDepts(dto.getId(), dto.getDeptIds());
        }
    }

    @Override
    public List<Long> getRoleIdsByUserId(Long userId) {
        return baseMapper.selectRoleIdsByUserId(userId);
    }

    @Override
    public Set<String> getRoleKeysByUserId(Long userId) {
        List<SysRole> roles = baseMapper.selectRolesByUserId(userId);
        return roles.stream().map(SysRole::getRoleKey).collect(Collectors.toSet());
    }

    @Override
    public List<SysRoleVO> listAll() {
        List<SysRole> list = list(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getStatus, 1)
                .orderByAsc(SysRole::getOrderNum));
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    private void saveRoleMenus(Long roleId, List<Long> menuIds) {
        if (CollUtil.isEmpty(menuIds)) {
            return;
        }
        List<SysRoleMenu> list = new ArrayList<>();
        for (Long menuId : menuIds) {
            SysRoleMenu rm = new SysRoleMenu();
            rm.setRoleId(roleId);
            rm.setMenuId(menuId);
            list.add(rm);
        }
        sysRoleMenuMapper.batchInsert(list);
    }

    private void saveRoleDepts(Long roleId, List<Long> deptIds) {
        if (CollUtil.isEmpty(deptIds)) {
            return;
        }
        List<SysRoleDept> list = new ArrayList<>();
        for (Long deptId : deptIds) {
            SysRoleDept rd = new SysRoleDept();
            rd.setRoleId(roleId);
            rd.setDeptId(deptId);
            list.add(rd);
        }
        sysRoleDeptMapper.batchInsert(list);
    }

    private void checkRoleCodeUnique(Long id, String roleCode) {
        if (StrUtil.isBlank(roleCode)) {
            return;
        }
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleCode, roleCode);
        if (id != null) {
            wrapper.ne(SysRole::getId, id);
        }
        if (baseMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.DATA_ALREADY_EXIST);
        }
    }

    private void checkRoleKeyUnique(Long id, String roleKey) {
        if (StrUtil.isBlank(roleKey)) {
            return;
        }
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleKey, roleKey);
        if (id != null) {
            wrapper.ne(SysRole::getId, id);
        }
        if (baseMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.DATA_ALREADY_EXIST);
        }
    }

    private SysRoleVO convertToVO(SysRole role) {
        return BeanUtil.copyProperties(role, SysRoleVO.class);
    }
}
