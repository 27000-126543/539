package com.omnichannel.crm.common.aspect;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.omnichannel.crm.common.annotation.DataScope;
import com.omnichannel.crm.common.util.SecurityUtil;
import com.omnichannel.crm.entity.system.SysRole;
import com.omnichannel.crm.entity.system.SysUser;
import com.omnichannel.crm.security.LoginUser;
import com.omnichannel.crm.service.system.SysRoleService;
import com.omnichannel.crm.service.system.SysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class DataScopeAspect {

    public static final String DATA_SCOPE_ALL = "1";
    public static final String DATA_SCOPE_CUSTOM = "2";
    public static final String DATA_SCOPE_DEPT = "3";
    public static final String DATA_SCOPE_DEPT_AND_CHILD = "4";
    public static final String DATA_SCOPE_SELF = "5";

    private final SysUserService sysUserService;
    private final SysRoleService sysRoleService;

    @Value("${security.data-permission.enabled:true}")
    private boolean dataPermissionEnabled;

    @Before("@annotation(controllerDataScope)")
    public void doBefore(JoinPoint point, DataScope controllerDataScope) throws Throwable {
        if (!dataPermissionEnabled) {
            return;
        }
        clearDataScope(point);
        handleDataScope(point, controllerDataScope);
    }

    private void handleDataScope(final JoinPoint joinPoint, DataScope controllerDataScope) {
        LoginUser loginUser = SecurityUtil.getLoginUser();
        if (loginUser == null) {
            return;
        }

        if (SecurityUtil.hasRole("admin")) {
            return;
        }

        StringBuilder sqlString = new StringBuilder();
        List<SysRole> roles = sysRoleService.listByIds(sysRoleService.getRoleIdsByUserId(loginUser.getUserId()));

        for (SysRole role : roles) {
            Integer dataScope = role.getDataScope();
            if (DATA_SCOPE_ALL.equals(String.valueOf(dataScope))) {
                sqlString = new StringBuilder();
                break;
            } else if (DATA_SCOPE_CUSTOM.equals(String.valueOf(dataScope))) {
                sqlString.append(StrUtil.format(
                        " OR {}.id IN ( SELECT dept_id FROM sys_role_dept WHERE role_id = {} ) ",
                        controllerDataScope.deptAlias(), role.getId()));
            } else if (DATA_SCOPE_DEPT.equals(String.valueOf(dataScope))) {
                sqlString.append(StrUtil.format(
                        " OR {}.id = {} ", controllerDataScope.deptAlias(), loginUser.getDeptId()));
            } else if (DATA_SCOPE_DEPT_AND_CHILD.equals(String.valueOf(dataScope))) {
                SysUser currentUser = sysUserService.getById(loginUser.getUserId());
                if (currentUser != null && currentUser.getDeptId() != null) {
                    sqlString.append(StrUtil.format(
                            " OR {}.id IN ( SELECT id FROM sys_dept WHERE id = {} OR find_in_set( {} , ancestors ) )",
                            controllerDataScope.deptAlias(), currentUser.getDeptId(), currentUser.getDeptId()));
                }
            } else if (DATA_SCOPE_SELF.equals(String.valueOf(dataScope))) {
                String userAlias = controllerDataScope.userAlias();
                if (StrUtil.isNotBlank(userAlias)) {
                    sqlString.append(StrUtil.format(" OR {}.id = {} ", userAlias, loginUser.getUserId()));
                } else {
                    sqlString.append(" OR 1=0 ");
                }
            }
        }

        if (StrUtil.isNotBlank(sqlString.toString())) {
            Object params = joinPoint.getArgs()[0];
            if (params instanceof QueryWrapper) {
                QueryWrapper<?> wrapper = (QueryWrapper<?>) params;
                wrapper.apply(" (" + sqlString.substring(4) + ")");
            }
        }
    }

    private void clearDataScope(final JoinPoint joinPoint) {
        Object params = joinPoint.getArgs()[0];
        if (params instanceof QueryWrapper) {
            QueryWrapper<?> wrapper = (QueryWrapper<?>) params;
            wrapper.getCustomSqlSegment();
        }
    }
}
