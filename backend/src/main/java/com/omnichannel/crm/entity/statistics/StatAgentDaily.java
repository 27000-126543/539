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
@TableName("stat_agent_daily")
public class StatAgentDaily extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private LocalDate statDate;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long deptId;

    private Integer loginDuration;

    private Integer busyDuration;

    private Integer idleDuration;

    private Integer restDuration;

    private Integer handledSessions;

    private Integer handledMessages;

    private Integer avgFirstResponse;

    private Integer avgResponseTime;

    private Integer avgHandleTime;

    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal satisfactionScore;

    private Integer evaluationCount;

    private Integer transferredOut;

    private Integer transferredIn;

    private Integer resolutionCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
