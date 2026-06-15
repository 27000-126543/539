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
@TableName("marketing_campaign")
public class MarketingCampaign extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String campaignCode;

    private String campaignName;

    private String campaignType;

    private String objective;

    private String channels;

    private String targetSegment;

    private String excludeSegment;

    private String contentConfig;

    private String triggerType;

    private String triggerConfig;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer abTestEnabled;

    private String abTestConfig;

    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal budget;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long ownerUserId;

    private String status;

    private String tags;

    private String remark;
}
