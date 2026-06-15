package com.omnichannel.crm.dto.channel;

import lombok.Data;

import java.io.Serializable;

@Data
public class RoutingDecisionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private boolean matched;

    private Long ruleId;

    private String ruleName;

    private String actionType;

    private Long skillGroupId;

    private Long assignUserId;

    private String message;
}
