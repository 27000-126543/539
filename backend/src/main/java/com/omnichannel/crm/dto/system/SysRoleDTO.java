package com.omnichannel.crm.dto.system;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

@Data
public class SysRoleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotBlank(message = "角色名称不能为空")
    @Size(min = 2, max = 50, message = "角色名称长度必须在2-50之间")
    private String roleName;

    @NotBlank(message = "角色编码不能为空")
    @Size(min = 2, max = 50, message = "角色编码长度必须在2-50之间")
    private String roleCode;

    @NotBlank(message = "角色标识不能为空")
    @Size(min = 2, max = 50, message = "角色标识长度必须在2-50之间")
    private String roleKey;

    private Integer orderNum;

    private Integer dataScope;

    private Integer status;

    private String remark;

    private List<Long> menuIds;

    private List<Long> deptIds;
}
