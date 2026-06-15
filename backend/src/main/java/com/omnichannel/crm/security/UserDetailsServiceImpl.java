package com.omnichannel.crm.security;

import com.omnichannel.crm.entity.system.SysUser;
import com.omnichannel.crm.service.system.SysMenuService;
import com.omnichannel.crm.service.system.SysRoleService;
import com.omnichannel.crm.service.system.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserService sysUserService;
    private final SysRoleService sysRoleService;
    private final SysMenuService sysMenuService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = sysUserService.lambdaQuery()
                .eq(SysUser::getUsername, username)
                .one();
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        Set<String> roleCodes = sysRoleService.getRoleKeysByUserId(user.getId());
        Set<String> permissions = sysMenuService.getPermsByUserId(user.getId());

        Set<SimpleGrantedAuthority> authorities = new HashSet<>();
        roleCodes.forEach(role -> authorities.add(new SimpleGrantedAuthority("ROLE_" + role)));
        permissions.forEach(perm -> {
            if (perm != null && !perm.isEmpty()) {
                authorities.add(new SimpleGrantedAuthority(perm));
            }
        });

        return LoginUser.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .password(user.getPassword())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .mobile(user.getMobile())
                .email(user.getEmail())
                .deptId(user.getDeptId())
                .status(user.getStatus())
                .roles(roleCodes)
                .permissions(permissions)
                .authorities(authorities)
                .build();
    }
}
