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
@TableName("marketing_coupon_user")
public class MarketingCouponUser extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long couponId;

    private String couponInstanceCode;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long customerId;

    private String sourceType;

    private Integer status;

    private LocalDateTime obtainTime;

    private LocalDateTime validStart;

    private LocalDateTime validEnd;

    private LocalDateTime usedTime;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long usedOrderId;

    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal usedAmount;

    private LocalDateTime createTime;
}
