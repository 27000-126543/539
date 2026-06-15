package com.omnichannel.crm.entity.marketing;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("marketing_campaign_stat")
public class MarketingCampaignStat extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long campaignId;

    private LocalDate statDate;

    private Integer targetCount;

    private Integer sentCount;

    private Integer deliveredCount;

    private Integer openCount;

    private Integer clickCount;

    private Integer conversionCount;

    private Integer responseCount;

    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal revenue;

    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal cost;

    private String abGroup;

    private String extraStats;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
