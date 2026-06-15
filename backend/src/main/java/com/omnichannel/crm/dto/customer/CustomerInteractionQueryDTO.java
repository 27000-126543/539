package com.omnichannel.crm.dto.customer;

import com.omnichannel.crm.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class CustomerInteractionQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private Long customerId;

    private String channel;

    private String type;

    private String direction;

    private Integer sentiment;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Long operatorId;
}
