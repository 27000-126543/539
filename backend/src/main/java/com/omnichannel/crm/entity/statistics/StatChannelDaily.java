package com.omnichannel.crm.entity.statistics;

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
@TableName("stat_channel_daily")
public class StatChannelDaily extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private LocalDate statDate;

    private String channelType;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long channelId;

    private Integer inboundCount;

    private Integer outboundCount;

    private Integer queuingCount;

    private Integer avgQueuingTime;

    private Integer avgResponseTime;

    private Integer avgHandleTime;

    private Integer completedCount;

    private Integer transferredCount;

    private Integer timeoutCount;

    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal satisfactionScore;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
