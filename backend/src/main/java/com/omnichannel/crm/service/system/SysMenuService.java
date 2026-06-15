package com.omnichannel.crm.service.system;

import com.baomidou.mybatisplus.extension.service.IService;
import com.omnichannel.crm.dto.system.SysMenuDTO;
import com.omnichannel.crm.dto.system.SysMenuQueryDTO;
import com.omnichannel.crm.entity.system.SysMenu;
import com.omnichannel.crm.vo.system.RouterVO;
import com.omnichannel.crm.vo.system.SysMenuVO;

import java.util.List;
import java.util.Set;

public interface SysMenuService extends IService<SysMenu> {

    List<SysMenuVO> tree(SysMenuQueryDTO dto);

    SysMenuVO get(Long id);

    void add(SysMenuDTO dto);

    void update(SysMenuDTO dto);

    void delete(Long id);

    Set<String> getPermsByUserId(Long userId);

    List<SysMenuVO> getMenuTreeByUserId(Long userId);

    List<RouterVO> buildRouters(Long userId);
}
