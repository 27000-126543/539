package com.omnichannel.crm.entity.workorder;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("work_order_approval_log")
public class WorkOrderApprovalLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long workOrderId;

    private Long approvalId;

    private String nodeId;

    private String nodeName;

    private Long operatorUserId;

    private String operatorType;

    private String targetUserIds;

    private String actionDetail;

    private String opinion;

    private String attachments;

    private String extraData;
}
