package com.omnichannel.crm.service.system.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.common.exception.BusinessException;
import com.omnichannel.crm.common.result.ResultCode;
import com.omnichannel.crm.common.util.SecurityUtil;
import com.omnichannel.crm.dto.system.SysMenuDTO;
import com.omnichannel.crm.dto.system.SysMenuQueryDTO;
import com.omnichannel.crm.entity.system.SysMenu;
import com.omnichannel.crm.entity.system.SysRoleMenu;
import com.omnichannel.crm.mapper.system.SysMenuMapper;
import com.omnichannel.crm.mapper.system.SysRoleMenuMapper;
import com.omnichannel.crm.service.system.SysMenuService;
import com.omnichannel.crm.vo.system.RouterMetaVO;
import com.omnichannel.crm.vo.system.RouterVO;
import com.omnichannel.crm.vo.system.SysMenuVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    private final SysRoleMenuMapper sysRoleMenuMapper;

    @Override
    public List<SysMenuVO> tree(SysMenuQueryDTO dto) {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(dto.getMenuName()), SysMenu::getMenuName, dto.getMenuName())
                .eq(dto.getStatus() != null, SysMenu::getStatus, dto.getStatus())
                .orderByAsc(SysMenu::getParentId, SysMenu::getOrderNum);
        List<SysMenu> list = list(wrapper);
        List<SysMenuVO> voList = list.stream().map(this::convertToVO).collect(Collectors.toList());
        return buildTree(voList, 0L);
    }

    @Override
    public SysMenuVO get(Long id) {
        SysMenu menu = getById(id);
        if (menu == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        return convertToVO(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(SysMenuDTO dto) {
        SysMenu menu = BeanUtil.copyProperties(dto, SysMenu.class);
        menu.setVisible(dto.getVisible() != null ? dto.getVisible() : 1);
        menu.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        menu.setIsFrame(dto.getIsFrame() != null ? dto.getIsFrame() : 0);
        menu.setIsCache(dto.getIsCache() != null ? dto.getIsCache() : 1);
        save(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SysMenuDTO dto) {
        SysMenu exist = getById(dto.getId());
        if (exist == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        if (dto.getParentId() != null && dto.getParentId().equals(dto.getId())) {
            throw new BusinessException("上级菜单不能选择自己");
        }
        SysMenu menu = BeanUtil.copyProperties(dto, SysMenu.class);
        updateById(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Long childCount = baseMapper.selectCount(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getParentId, id));
        if (childCount > 0) {
            throw new BusinessException("存在子菜单，不能删除");
        }
        Long roleMenuCount = sysRoleMenuMapper.selectCount(new LambdaQueryWrapper<SysRoleMenu>()
                .eq(SysRoleMenu::getMenuId, id));
        if (roleMenuCount > 0) {
            throw new BusinessException("菜单已被角色使用，不能删除");
        }
        removeById(id);
        sysRoleMenuMapper.deleteByMenuId(id);
    }

    @Override
    public Set<String> getPermsByUserId(Long userId) {
        if (SecurityUtil.hasRole("admin")) {
            return Set.of("*:*:*");
        }
        List<String> perms = baseMapper.selectPermsByUserId(userId);
        return perms.stream()
                .filter(StrUtil::isNotBlank)
                .flatMap(p -> Arrays.stream(p.split(",")))
                .collect(Collectors.toSet());
    }

    @Override
    public List<SysMenuVO> getMenuTreeByUserId(Long userId) {
        List<SysMenu> menus;
        if (SecurityUtil.hasRole("admin")) {
            menus = list(new LambdaQueryWrapper<SysMenu>()
                    .in(SysMenu::getMenuType, "M", "C")
                    .eq(SysMenu::getStatus, 1)
                    .orderByAsc(SysMenu::getParentId, SysMenu::getOrderNum));
        } else {
            menus = baseMapper.selectMenuTreeByUserId(userId);
        }
        List<SysMenuVO> voList = menus.stream().map(this::convertToVO).collect(Collectors.toList());
        return buildTree(voList, 0L);
    }

    @Override
    public List<RouterVO> buildRouters(Long userId) {
        List<SysMenuVO> menus = getMenuTreeByUserId(userId);
        return buildRouters(menus);
    }

    private List<RouterVO> buildRouters(List<SysMenuVO> menus) {
        List<RouterVO> routers = new ArrayList<>();
        for (SysMenuVO menu : menus) {
            RouterVO router = RouterVO.builder()
                    .name(getRouterName(menu))
                    .path(getRouterPath(menu))
                    .component(getComponent(menu))
                    .meta(RouterMetaVO.builder()
                            .title(menu.getMenuName())
                            .icon(menu.getIcon())
                            .noCache(menu.getIsCache() != null && menu.getIsCache() == 0)
                            .link(menu.getIsFrame() != null && menu.getIsFrame() == 1)
                            .build())
                    .build();

            List<SysMenuVO> children = menu.getChildren();
            if (CollUtil.isNotEmpty(children) && "M".equals(menu.getMenuType())) {
                router.setAlwaysShow(true);
                router.setRedirect("noRedirect");
                router.setChildren(buildRouters(children));
            } else if (isMenuFrame(menu)) {
                router.setMeta(router.getMeta());
                router.setChildren(List.of(RouterVO.builder()
                        .path(menu.getPath())
                        .component(menu.getComponent())
                        .name(StrUtil.upperFirst(menu.getPath()))
                        .meta(RouterMetaVO.builder()
                                .title(menu.getMenuName())
                                .icon(menu.getIcon())
                                .noCache(menu.getIsCache() != null && menu.getIsCache() == 0)
                                .link(menu.getIsFrame() != null && menu.getIsFrame() == 1)
                                .build())
                        .build()));
            }
            routers.add(router);
        }
        return routers;
    }

    private String getRouterName(SysMenuVO menu) {
        String routerName = StrUtil.upperFirst(menu.getPath());
        return routerName;
    }

    private String getRouterPath(SysMenuVO menu) {
        String routerPath = menu.getPath();
        if (menu.getParentId() == 0 && "M".equals(menu.getMenuType())) {
            routerPath = "/" + menu.getPath();
        }
        if (isMenuFrame(menu)) {
            routerPath = "/";
        }
        return routerPath;
    }

    private String getComponent(SysMenuVO menu) {
        String component = "Layout";
        if (StrUtil.isNotBlank(menu.getComponent()) && !isMenuFrame(menu)) {
            component = menu.getComponent();
        } else if (StrUtil.isBlank(menu.getComponent()) && menu.getParentId() != 0 && isMenuFrame(menu)) {
            component = "ParentView";
        } else if (StrUtil.isBlank(menu.getComponent()) && isInnerLink(menu)) {
            component = "InnerLink";
        }
        return component;
    }

    private boolean isMenuFrame(SysMenuVO menu) {
        return menu.getParentId() == 0 && "C".equals(menu.getMenuType()) && menu.getIsFrame() != null && menu.getIsFrame() == 1;
    }

    private boolean isInnerLink(SysMenuVO menu) {
        return menu.getIsFrame() != null && menu.getIsFrame() == 0 && StrUtil.isNotBlank(menu.getPath()) && (menu.getPath().startsWith("http://") || menu.getPath().startsWith("https://"));
    }

    private List<SysMenuVO> buildTree(List<SysMenuVO> list, Long parentId) {
        List<SysMenuVO> tree = new ArrayList<>();
        for (SysMenuVO menu : list) {
            if (menu.getParentId().equals(parentId)) {
                menu.setChildren(buildTree(list, menu.getId()));
                tree.add(menu);
            }
        }
        return tree;
    }

    private SysMenuVO convertToVO(SysMenu menu) {
        return BeanUtil.copyProperties(menu, SysMenuVO.class);
    }
}
