package com.omnichannel.crm.dto.workorder;

import com.omnichannel.crm.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class WorkOrderQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String status;

    private String type;

    private Integer priority;

    private Long createBy;

    private Long ownerUserId;

    private Long customerId;

    private String category;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String keyword;
}
