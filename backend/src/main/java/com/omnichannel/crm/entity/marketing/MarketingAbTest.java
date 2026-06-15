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
@TableName("marketing_ab_test")
public class MarketingAbTest extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String testCode;

    private String testName;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long campaignId;

    private String testMetric;

    private String variants;

    private String trafficSplit;

    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal significanceLevel;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String winnerVariant;

    private String status;

    private String conclusion;
}
