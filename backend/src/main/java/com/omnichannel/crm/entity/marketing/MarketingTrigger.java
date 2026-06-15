package com.omnichannel.crm.entity.marketing;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("marketing_trigger")
public class MarketingTrigger extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String triggerCode;

    private String triggerName;

    private String triggerType;

    private String triggerEvent;

    private String eventCondition;

    private String actions;

    private String delayConfig;

    private Integer isRepeatable;

    private Integer maxTriggerCount;

    private Integer coolDownMinutes;

    private Integer priority;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long campaignId;

    private String remark;

    private Integer status;
}
