package com.omnichannel.crm.entity.customer;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("crm_customer_tag_rel")
public class CustomerTagRel extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long customerId;

    private Long tagId;

    private String tagName;

    private Integer autoTag;
}
