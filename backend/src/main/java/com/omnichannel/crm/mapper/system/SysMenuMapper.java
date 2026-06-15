package com.omnichannel.crm.mapper.system;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.omnichannel.crm.entity.system.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    List<SysMenu> selectMenuList(@Param("query") SysMenu query);

    List<SysMenu> selectMenusByUserId(@Param("userId") Long userId);

    List<SysMenu> selectMenuTreeByUserId(@Param("userId") Long userId);

    List<String> selectPermsByUserId(@Param("userId") Long userId);
}
