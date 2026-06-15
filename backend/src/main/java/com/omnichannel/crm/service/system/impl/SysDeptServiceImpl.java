package com.omnichannel.crm.service.system.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.common.exception.BusinessException;
import com.omnichannel.crm.common.result.ResultCode;
import com.omnichannel.crm.dto.system.SysDeptDTO;
import com.omnichannel.crm.dto.system.SysDeptQueryDTO;
import com.omnichannel.crm.entity.system.SysDept;
import com.omnichannel.crm.entity.system.SysRoleDept;
import com.omnichannel.crm.entity.system.SysUser;
import com.omnichannel.crm.mapper.system.SysDeptMapper;
import com.omnichannel.crm.mapper.system.SysRoleDeptMapper;
import com.omnichannel.crm.mapper.system.SysUserMapper;
import com.omnichannel.crm.service.system.SysDeptService;
import com.omnichannel.crm.vo.system.SysDeptVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleDeptMapper sysRoleDeptMapper;

    @Override
    public List<SysDeptVO> tree(SysDeptQueryDTO dto) {
        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(dto.getDeptName()), SysDept::getDeptName, dto.getDeptName())
                .like(StrUtil.isNotBlank(dto.getDeptCode()), SysDept::getDeptCode, dto.getDeptCode())
                .eq(dto.getStatus() != null, SysDept::getStatus, dto.getStatus())
                .orderByAsc(SysDept::getParentId, SysDept::getOrderNum);
        List<SysDept> list = list(wrapper);
        List<SysDeptVO> voList = list.stream().map(this::convertToVO).collect(Collectors.toList());
        return buildTree(voList, 0L);
    }

    @Override
    public SysDeptVO get(Long id) {
        SysDept dept = getById(id);
        if (dept == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        return convertToVO(dept);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(SysDeptDTO dto) {
        checkDeptCodeUnique(null, dto.getDeptCode());

        SysDept dept = BeanUtil.copyProperties(dto, SysDept.class);
        dept.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);

        if (dto.getParentId() != null && dto.getParentId() != 0) {
            SysDept parent = getById(dto.getParentId());
            if (parent == null) {
                throw new BusinessException("父部门不存在");
            }
            dept.setAncestors(parent.getAncestors() + "," + dto.getParentId());
        } else {
            dept.setParentId(0L);
            dept.setAncestors("0");
        }
        save(dept);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SysDeptDTO dto) {
        SysDept exist = getById(dto.getId());
        if (exist == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        if (dto.getParentId() != null && dto.getParentId().equals(dto.getId())) {
            throw new BusinessException("上级部门不能选择自己");
        }
        checkDeptCodeUnique(dto.getId(), dto.getDeptCode());

        SysDept dept = BeanUtil.copyProperties(dto, SysDept.class);

        String oldAncestors = exist.getAncestors();
        if (dto.getParentId() != null && !dto.getParentId().equals(exist.getParentId())) {
            if (dto.getParentId() == 0) {
                dept.setAncestors("0");
            } else {
                SysDept parent = getById(dto.getParentId());
                if (parent == null) {
                    throw new BusinessException("父部门不存在");
                }
                dept.setAncestors(parent.getAncestors() + "," + dto.getParentId());
            }
            updateChildrenAncestors(exist.getId(), oldAncestors, dept.getAncestors());
        }
        updateById(dept);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Long childCount = baseMapper.selectCount(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getParentId, id));
        if (childCount > 0) {
            throw new BusinessException("存在子部门，不能删除");
        }
        Long userCount = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getDeptId, id));
        if (userCount > 0) {
            throw new BusinessException("部门下存在用户，不能删除");
        }
        removeById(id);
        sysRoleDeptMapper.deleteByDeptId(id);
    }

    @Override
    public List<SysDeptVO> listAll() {
        List<SysDept> list = list(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getStatus, 1)
                .orderByAsc(SysDept::getParentId, SysDept::getOrderNum));
        List<SysDeptVO> voList = list.stream().map(this::convertToVO).collect(Collectors.toList());
        return buildTree(voList, 0L);
    }

    private void updateChildrenAncestors(Long deptId, String oldAncestors, String newAncestors) {
        List<SysDept> children = list(new LambdaQueryWrapper<SysDept>()
                .apply("FIND_IN_SET({0}, ancestors)", deptId));
        for (SysDept child : children) {
            child.setAncestors(child.getAncestors().replace(oldAncestors, newAncestors));
            updateById(child);
        }
    }

    private void checkDeptCodeUnique(Long id, String deptCode) {
        if (StrUtil.isBlank(deptCode)) {
            return;
        }
        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDept::getDeptCode, deptCode);
        if (id != null) {
            wrapper.ne(SysDept::getId, id);
        }
        if (baseMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.DATA_ALREADY_EXIST);
        }
    }

    private List<SysDeptVO> buildTree(List<SysDeptVO> list, Long parentId) {
        List<SysDeptVO> tree = new ArrayList<>();
        for (SysDeptVO dept : list) {
            if (dept.getParentId().equals(parentId)) {
                dept.setChildren(buildTree(list, dept.getId()));
                tree.add(dept);
            }
        }
        return tree;
    }

    private SysDeptVO convertToVO(SysDept dept) {
        return BeanUtil.copyProperties(dept, SysDeptVO.class);
    }
}
