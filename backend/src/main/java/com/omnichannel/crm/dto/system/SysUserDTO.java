package com.omnichannel.crm.dto.system;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

@Data
public class SysUserDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotBlank(message = "用户名不能为空")
    @Size(min = 2, max = 50, message = "用户名长度必须在2-50之间")
    private String username;

    @Size(min = 2, max = 50, message = "昵称长度必须在2-50之间")
    private String nickname;

    private String password;

    private Long deptId;

    private Long postId;

    private Integer gender;

    private String avatar;

    private String mobile;

    @Email(message = "邮箱格式不正确")
    private String email;

    private Integer status;

    private Integer dataScope;

    private String remark;

    private List<Long> roleIds;
}
