package com.omnichannel.crm.entity.customer;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("crm_customer_portrait")
public class CustomerPortrait extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long customerId;

    private BigDecimal avgOrderAmount;

    private BigDecimal avgOrderInterval;

    private Integer totalVisitCount;

    private Integer avgStayDuration;

    private String preferredChannel;

    private String preferredTime;

    private String productInterest;

    private String priceSensitivity;

    private String churnRisk;

    private BigDecimal churnProbability;

    private BigDecimal customerValue;

    private BigDecimal customerLifetimeValue;

    private Integer rfmScore;

    private String tags;

    private LocalDateTime lastAnalysisTime;
}
