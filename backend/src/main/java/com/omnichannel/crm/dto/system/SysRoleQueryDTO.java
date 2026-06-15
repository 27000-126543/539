package com.omnichannel.crm.dto.system;

import com.omnichannel.crm.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
public class SysRoleQueryDTO extends PageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    private String roleName;

    private String roleCode;

    private String roleKey;

    private Integer status;
}
