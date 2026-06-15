package com.omnichannel.crm.vo.workorder;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class WorkOrderApprovalLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long workOrderId;

    private Long approvalId;

    private String nodeId;

    private String nodeName;

    private Long operatorUserId;

    private String operatorUserName;

    private String operatorType;

    private String operatorTypeName;

    private String targetUserIds;

    private String targetUserNames;

    private String actionDetail;

    private String opinion;

    private String attachments;

    private String extraData;

    private LocalDateTime createTime;
}
