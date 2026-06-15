package com.omnichannel.crm.entity.customer;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("crm_customer")
public class Customer extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String customerNo;

    private String name;

    private String gender;

    private LocalDate birthday;

    private Integer age;

    private String mobile;

    private String telephone;

    private String email;

    private String wechat;

    private String qq;

    private String idCard;

    private String avatar;

    private Integer level;

    private String lifecycle;

    private Integer status;

    private String source;

    private String industry;

    private String region;

    private String address;

    private String company;

    private String position;

    private BigDecimal totalAmount;

    private Integer orderCount;

    private LocalDateTime lastOrderTime;

    private LocalDateTime lastInteractionTime;

    private Long ownerId;

    private String ownerName;

    private Long deptId;

    private String deptName;

    private String remark;
}
