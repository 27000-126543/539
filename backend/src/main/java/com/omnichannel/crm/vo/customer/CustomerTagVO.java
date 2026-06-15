package com.omnichannel.crm.vo.customer;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CustomerTagVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String tagName;

    private String tagCode;

    private String color;

    private Integer sort;

    private Integer status;

    private Integer type;

    private String typeName;

    private String category;

    private String ruleExpression;

    private String description;

    private LocalDateTime createTime;
}
