package com.omnichannel.crm.mapper.system;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.omnichannel.crm.entity.system.SysRoleMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenu> {

    int batchInsert(@Param("list") List<SysRoleMenu> list);

    int deleteByRoleId(@Param("roleId") Long roleId);

    int deleteByMenuId(@Param("menuId") Long menuId);

    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);
}
