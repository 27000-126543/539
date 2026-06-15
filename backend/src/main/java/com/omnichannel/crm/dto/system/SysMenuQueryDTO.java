package com.omnichannel.crm.dto.system;

import lombok.Data;

import java.io.Serializable;

@Data
public class SysMenuQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String menuName;

    private String menuType;

    private Integer status;
}
