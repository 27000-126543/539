package com.omnichannel.crm.entity.workorder;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("work_order_approval")
public class WorkOrderApproval extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long workOrderId;

    private Long flowId;

    private String nodeId;

    private String nodeName;

    private String nodeType;

    private Integer nodeIndex;

    private String approverType;

    private String approverIds;

    private Long currentApproverUserId;

    private String parallelType;

    private Integer passCount;

    private Integer totalCount;

    private BigDecimal minPassRatio;

    private String signStatus;

    private String signUserIds;

    private Long transferToUserId;

    private String transferReason;

    private String opinion;

    private String approveFiles;

    private String action;

    private String status;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    private LocalDateTime deadline;
}
