package com.omnichannel.crm.entity.system;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String username;

    private String nickname;

    private String password;

    private Long deptId;

    private Long postId;

    private Integer gender;

    private String avatar;

    private String mobile;

    private String email;

    private Integer status;

    private String loginIp;

    private LocalDateTime loginTime;

    private LocalDateTime pwdUpdateTime;

    private Integer dataScope;

    private String remark;

    @TableField(exist = false)
    private String deptName;

    @TableField(exist = false)
    private String postName;
}
