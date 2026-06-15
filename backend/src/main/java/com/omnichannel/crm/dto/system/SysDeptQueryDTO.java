package com.omnichannel.crm.dto.system;

import lombok.Data;

import java.io.Serializable;

@Data
public class SysDeptQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String deptName;

    private String deptCode;

    private Integer status;
}
