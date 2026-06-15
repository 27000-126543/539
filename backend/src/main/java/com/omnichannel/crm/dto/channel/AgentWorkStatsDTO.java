package com.omnichannel.crm.dto.channel;

import lombok.Data;

import java.io.Serializable;

@Data
public class AgentWorkStatsDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long onlineCount;

    private Long offlineCount;

    private Long busyCount;

    private Long idleCount;

    private Long totalCount;
}
