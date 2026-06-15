package com.omnichannel.crm.mapper.system;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.omnichannel.crm.entity.system.SysDept;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysDeptMapper extends BaseMapper<SysDept> {

    List<SysDept> selectDeptList(@Param("query") SysDept query);

    List<SysDept> selectDeptByRoleId(@Param("roleId") Long roleId);

    List<Long> selectDeptIdsByRoleId(@Param("roleId") Long roleId);
}
