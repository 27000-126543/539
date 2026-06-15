package com.omnichannel.crm.entity.customer;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("crm_customer_contact")
public class CustomerContact extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long customerId;

    private String name;

    private String gender;

    private String position;

    private String mobile;

    private String telephone;

    private String email;

    private String wechat;

    private String qq;

    private Integer isPrimary;

    private Integer sort;

    private String remark;
}
