package com.omnichannel.crm.service.workorder;

import com.baomidou.mybatisplus.extension.service.IService;
import com.omnichannel.crm.entity.workorder.WorkOrderApproval;
import com.omnichannel.crm.entity.workorder.WorkOrderApprovalLog;
import com.omnichannel.crm.vo.workorder.WorkOrderApprovalLogVO;

import java.util.List;

public interface WorkOrderApprovalLogService extends IService<WorkOrderApprovalLog> {

    void logApprovalAction(Long workOrderId, Long approvalId, String nodeId, String nodeName,
                           Long operatorUserId, String operatorType, String targetUserIds,
                           String actionDetail, String opinion, String attachments, String extraData);

    void logApprovalAction(WorkOrderApproval approval, String operatorType, String actionDetail,
                           String opinion, String extraData);

    List<WorkOrderApprovalLogVO> getApprovalLogs(Long workOrderId);
}
