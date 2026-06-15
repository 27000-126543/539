package com.omnichannel.crm.dto.system;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class SysDeptDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotNull(message = "父部门ID不能为空")
    private Long parentId;

    private String ancestors;

    @NotBlank(message = "部门名称不能为空")
    private String deptName;

    @NotBlank(message = "部门编码不能为空")
    private String deptCode;

    private Integer orderNum;

    private String leader;

    private String phone;

    private String email;

    private Integer status;
}
