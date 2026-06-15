package com.omnichannel.crm.vo.workorder;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class WorkOrderApprovalVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long workOrderId;

    private String orderNo;

    private String orderTitle;

    private Long flowId;

    private String flowName;

    private String nodeId;

    private String nodeName;

    private String nodeType;

    private Integer nodeIndex;

    private String approverType;

    private String approverIds;

    private Long currentApproverUserId;

    private String currentApproverUserName;

    private String parallelType;

    private Integer passCount;

    private Integer totalCount;

    private BigDecimal minPassRatio;

    private String signStatus;

    private String signUserIds;

    private Long transferToUserId;

    private String transferToUserName;

    private String transferReason;

    private String opinion;

    private String approveFiles;

    private String action;

    private String status;

    private String statusName;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    private LocalDateTime deadline;

    private LocalDateTime createTime;
}
