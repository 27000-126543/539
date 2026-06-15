package com.omnichannel.crm.entity.marketing;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("marketing_trigger_log")
public class MarketingTriggerLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long triggerId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long customerId;

    private String eventData;

    private String actionResults;

    private String batchId;

    private Integer status;

    private String errorMsg;

    private LocalDateTime triggerTime;

    private LocalDateTime createTime;
}
