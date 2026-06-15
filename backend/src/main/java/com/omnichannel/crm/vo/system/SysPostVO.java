package com.omnichannel.crm.vo.system;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class SysPostVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String postCode;

    private String postName;

    private Integer orderNum;

    private Integer status;

    private String remark;

    private LocalDateTime createTime;
}
