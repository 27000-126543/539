package com.omnichannel.crm.vo.system;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SysRoleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String roleName;

    private String roleCode;

    private String roleKey;

    private Integer orderNum;

    private Integer dataScope;

    private Integer status;

    private String remark;

    private LocalDateTime createTime;

    private List<Long> menuIds;

    private List<Long> deptIds;
}
