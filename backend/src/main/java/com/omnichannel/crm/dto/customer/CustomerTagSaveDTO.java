package com.omnichannel.crm.dto.customer;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

@Data
public class CustomerTagSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotBlank(message = "标签名称不能为空")
    private String tagName;

    private String tagCode;

    private String color;

    private Integer sort;

    private Integer status;

    private Integer type;

    private String category;

    private String ruleExpression;

    private String description;
}
