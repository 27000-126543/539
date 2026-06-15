package com.omnichannel.crm.vo.system;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class SysDictDataVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String dictType;

    private String dictLabel;

    private String dictValue;

    private String listClass;

    private Integer orderNum;

    private Integer isDefault;

    private Integer status;

    private String remark;

    private LocalDateTime createTime;
}
