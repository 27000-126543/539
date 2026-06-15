package com.omnichannel.crm.service.workorder.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.common.util.SecurityUtil;
import com.omnichannel.crm.entity.workorder.WorkOrderApproval;
import com.omnichannel.crm.entity.workorder.WorkOrderApprovalLog;
import com.omnichannel.crm.mapper.workorder.WorkOrderApprovalLogMapper;
import com.omnichannel.crm.service.workorder.WorkOrderApprovalLogService;
import com.omnichannel.crm.vo.workorder.WorkOrderApprovalLogVO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class WorkOrderApprovalLogServiceImpl extends ServiceImpl<WorkOrderApprovalLogMapper, WorkOrderApprovalLog> implements WorkOrderApprovalLogService {

    @Override
    public void logApprovalAction(Long workOrderId, Long approvalId, String nodeId, String nodeName,
                                  Long operatorUserId, String operatorType, String targetUserIds,
                                  String actionDetail, String opinion, String attachments, String extraData) {
        WorkOrderApprovalLog log = new WorkOrderApprovalLog();
        log.setWorkOrderId(workOrderId);
        log.setApprovalId(approvalId);
        log.setNodeId(nodeId);
        log.setNodeName(nodeName);
        log.setOperatorUserId(operatorUserId != null ? operatorUserId : SecurityUtil.getCurrentUserId());
        log.setOperatorType(operatorType);
        log.setTargetUserIds(targetUserIds);
        log.setActionDetail(actionDetail);
        log.setOpinion(opinion);
        log.setAttachments(attachments);
        log.setExtraData(extraData);
        save(log);
    }

    @Override
    public void logApprovalAction(WorkOrderApproval approval, String operatorType, String actionDetail,
                                  String opinion, String extraData) {
        logApprovalAction(
                approval.getWorkOrderId(),
                approval.getId(),
                approval.getNodeId(),
                approval.getNodeName(),
                SecurityUtil.getCurrentUserId(),
                operatorType,
                approval.getApproverIds(),
                actionDetail,
                opinion,
                approval.getApproveFiles(),
                extraData
        );
    }

    @Override
    public List<WorkOrderApprovalLogVO> getApprovalLogs(Long workOrderId) {
        LambdaQueryWrapper<WorkOrderApprovalLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkOrderApprovalLog::getWorkOrderId, workOrderId);
        wrapper.orderByAsc(WorkOrderApprovalLog::getCreateTime);
        List<WorkOrderApprovalLog> logs = list(wrapper);
        List<WorkOrderApprovalLogVO> result = new ArrayList<>();
        for (WorkOrderApprovalLog log : logs) {
            WorkOrderApprovalLogVO vo = new WorkOrderApprovalLogVO();
            vo.setId(log.getId());
            vo.setWorkOrderId(log.getWorkOrderId());
            vo.setApprovalId(log.getApprovalId());
            vo.setNodeId(log.getNodeId());
            vo.setNodeName(log.getNodeName());
            vo.setOperatorUserId(log.getOperatorUserId());
            vo.setOperatorType(log.getOperatorType());
            vo.setOperatorTypeName(getOperatorTypeName(log.getOperatorType()));
            vo.setTargetUserIds(log.getTargetUserIds());
            vo.setActionDetail(log.getActionDetail());
            vo.setOpinion(log.getOpinion());
            vo.setAttachments(log.getAttachments());
            vo.setExtraData(log.getExtraData());
            vo.setCreateTime(log.getCreateTime());
            result.add(vo);
        }
        return result;
    }

    private String getOperatorTypeName(String operatorType) {
        if (operatorType == null) {
            return "";
        }
        return switch (operatorType) {
            case "SUBMIT" -> "提交审批";
            case "APPROVE" -> "审批通过";
            case "REJECT" -> "审批驳回";
            case "TRANSFER" -> "转办";
            case "ADD_SIGN_BEFORE" -> "前加签";
            case "ADD_SIGN_AFTER" -> "后加签";
            case "COUNTERSIGN" -> "会签审批";
            case "AUTO_FLOW" -> "自动流转";
            case "END_FLOW" -> "流程结束";
            case "CLOSE" -> "关闭工单";
            case "URGE" -> "催办";
            case "TRANSFER_ORDER" -> "工单转办";
            default -> operatorType;
        };
    }
}
