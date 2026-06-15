package com.omnichannel.crm.entity.customer;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("crm_customer_tag")
public class CustomerTag extends BaseEntity {

    private static final long serialVersionUID = 1L;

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
