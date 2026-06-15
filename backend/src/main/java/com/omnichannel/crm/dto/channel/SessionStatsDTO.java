package com.omnichannel.crm.dto.channel;

import lombok.Data;

import java.io.Serializable;

@Data
public class SessionStatsDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long onlineAgentCount;

    private Long queueingCount;

    private Long processingCount;

    private Long totalToday;

    private Long closedToday;
}
