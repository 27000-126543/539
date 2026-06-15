package com.omnichannel.crm.entity.marketing;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("marketing_coupon")
public class MarketingCoupon extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String couponCode;

    private String couponName;

    private String couponType;

    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal faceValue;

    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal discountRate;

    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal minOrderAmount;

    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal deductLimit;

    private Integer totalCount;

    private Integer issuedCount;

    private Integer usedCount;

    private Integer perUserLimit;

    private String applicableScope;

    private String validType;

    private LocalDateTime validStart;

    private LocalDateTime validEnd;

    private Integer validDays;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long campaignId;

    private Integer canTransfer;

    private Integer canStack;

    private String usageRules;

    private Integer status;
}
