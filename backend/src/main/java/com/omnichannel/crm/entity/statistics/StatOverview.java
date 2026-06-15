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
@TableName("stat_overview")
public class StatOverview extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private LocalDate statDate;

    private String statDimension;

    private String dimensionValue;

    private Integer totalSessions;

    private Integer totalMessages;

    private Integer totalWorkorders;

    private Integer totalCustomers;

    private Integer newCustomers;

    private Integer avgResponseTime;

    private Integer avgHandleTime;

    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal satisfactionScore;

    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal resolutionRate;

    private Integer churnCount;

    private Integer conversionCount;

    private String extraData;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
