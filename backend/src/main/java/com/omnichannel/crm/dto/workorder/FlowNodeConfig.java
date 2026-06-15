package com.omnichannel.crm.dto.workorder;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class FlowNodeConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nodeId;

    private String nodeName;

    private String nodeType;

    private Integer nodeIndex;

    private String approverType;

    private List<Long> approverIds;

    private String parallelType;

    private BigDecimal minPassRatio;

    private Integer deadlineHours;

    private List<FlowNodeConfig> childNodes;
}
