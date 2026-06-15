package com.omnichannel.crm.service.workorder.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.common.exception.BusinessException;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.ResultCode;
import com.omnichannel.crm.common.util.SecurityUtil;
import com.omnichannel.crm.dto.workorder.FlowNodeConfig;
import com.omnichannel.crm.dto.workorder.WorkOrderApprovalDTO;
import com.omnichannel.crm.dto.workorder.WorkOrderApprovalTransferDTO;
import com.omnichannel.crm.dto.workorder.WorkOrderSignDTO;
import com.omnichannel.crm.entity.workorder.WorkOrder;
import com.omnichannel.crm.entity.workorder.WorkOrderApproval;
import com.omnichannel.crm.entity.workorder.WorkOrderFlow;
import com.omnichannel.crm.mapper.workorder.WorkOrderApprovalMapper;
import com.omnichannel.crm.service.workorder.*;
import com.omnichannel.crm.vo.workorder.WorkOrderApprovalVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkOrderApprovalServiceImpl extends ServiceImpl<WorkOrderApprovalMapper, WorkOrderApproval> implements WorkOrderApprovalService {

    private final WorkOrderService workOrderService;
    private final WorkOrderFlowService workOrderFlowService;
    private final WorkOrderApprovalLogService approvalLogService;
    private final WorkOrderCcService workOrderCcService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startApprovalFlow(WorkOrder workOrder) {
        List<WorkOrderFlow> flows = workOrderFlowService.getEnabledFlowsByType(workOrder.getType());
        if (CollUtil.isEmpty(flows)) {
            workOrder.setStatus("PROCESSING");
            workOrderService.updateById(workOrder);
            return;
        }

        WorkOrderFlow flow = flows.get(0);
        List<FlowNodeConfig> nodes = parseFlowConfig(flow.getFlowConfig());
        if (CollUtil.isEmpty(nodes)) {
            workOrder.setStatus("PROCESSING");
            workOrderService.updateById(workOrder);
            return;
        }

        nodes.sort(Comparator.comparingInt(FlowNodeConfig::getNodeIndex));

        workOrder.setStatus("PENDING_APPROVAL");
        workOrderService.updateById(workOrder);

        createApprovalsForNode(workOrder, flow, nodes.get(0), 0);

        approvalLogService.logApprovalAction(
                workOrder.getId(), null, null, null,
                SecurityUtil.getCurrentUserId(), "SUBMIT", null,
                "提交审批，启动流程[" + flow.getFlowName() + "]",
                null, null, null
        );
    }

    @Override
    public PageResult<WorkOrderApprovalVO> getPendingList(Long current, Long pageSize) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        LambdaQueryWrapper<WorkOrderApproval> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(WorkOrderApproval::getCurrentApproverUserId, userId)
                .or().apply("FIND_IN_SET({0}, approver_ids) > 0", userId));
        wrapper.eq(WorkOrderApproval::getStatus, "PENDING");
        wrapper.orderByDesc(WorkOrderApproval::getCreateTime);
        IPage<WorkOrderApproval> page = page(new Page<>(current, pageSize), wrapper);
        return convertToVOPage(page);
    }

    @Override
    public PageResult<WorkOrderApprovalVO> getMyInitiated(Long current, Long pageSize) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        LambdaQueryWrapper<WorkOrderApproval> wrapper = new LambdaQueryWrapper<>();
        wrapper.inSql(WorkOrderApproval::getWorkOrderId,
                "SELECT id FROM work_order WHERE create_by = " + userId + " AND deleted = 0");
        wrapper.ne(WorkOrderApproval::getStatus, "PENDING");
        wrapper.orderByDesc(WorkOrderApproval::getCreateTime);
        IPage<WorkOrderApproval> page = page(new Page<>(current, pageSize), wrapper);
        return convertToVOPage(page);
    }

    @Override
    public PageResult<WorkOrderApprovalVO> getMyApproved(Long current, Long pageSize) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        LambdaQueryWrapper<WorkOrderApproval> wrapper = new LambdaQueryWrapper<>();
        wrapper.inSql(WorkOrderApproval::getId,
                "SELECT approval_id FROM work_order_approval_log " +
                        "WHERE operator_user_id = " + userId + " " +
                        "AND operator_type IN ('APPROVE','REJECT','COUNTERSIGN')");
        wrapper.orderByDesc(WorkOrderApproval::getUpdateTime);
        IPage<WorkOrderApproval> page = page(new Page<>(current, pageSize), wrapper);
        return convertToVOPage(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(WorkOrderApprovalDTO dto) {
        WorkOrderApproval approval = getById(dto.getApprovalId());
        validateApproval(approval);

        approval.setAction("PASS");
        approval.setOpinion(dto.getOpinion());
        approval.setApproveFiles(dto.getApproveFiles());
        approval.setStatus("APPROVED");
        approval.setCompletedAt(LocalDateTime.now());
        updateById(approval);

        approvalLogService.logApprovalAction(approval, "APPROVE", "审批通过", dto.getOpinion(), null);

        if ("PARALLEL".equals(approval.getParallelType()) && "COUNTERSIGN".equals(approval.getNodeType())) {
            handleCountersignPass(approval);
        } else {
            moveToNextNode(approval.getWorkOrderId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(WorkOrderApprovalDTO dto) {
        WorkOrderApproval approval = getById(dto.getApprovalId());
        validateApproval(approval);

        approval.setAction("REJECT");
        approval.setOpinion(dto.getOpinion());
        approval.setApproveFiles(dto.getApproveFiles());
        approval.setStatus("REJECTED");
        approval.setCompletedAt(LocalDateTime.now());
        updateById(approval);

        approvalLogService.logApprovalAction(approval, "REJECT", "审批驳回", dto.getOpinion(), null);

        if ("PARALLEL".equals(approval.getParallelType()) && "COUNTERSIGN".equals(approval.getNodeType())) {
            List<WorkOrderApproval> parallelApprovals = baseMapper.selectParallelApprovals(
                    approval.getWorkOrderId(), approval.getNodeId());
            for (WorkOrderApproval pa : parallelApprovals) {
                if ("PENDING".equals(pa.getStatus())) {
                    pa.setStatus("REJECTED");
                    pa.setAction("REJECT");
                    pa.setCompletedAt(LocalDateTime.now());
                    updateById(pa);
                }
            }
        }

        endFlow(approval.getWorkOrderId(), "REJECT", dto.getOpinion());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSign(WorkOrderSignDTO dto) {
        WorkOrderApproval approval = getById(dto.getApprovalId());
        if (approval == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND);
        }
        if (!"PENDING".equals(approval.getStatus())) {
            throw new BusinessException("当前审批节点已处理，无法加签");
        }

        String signUserIdsStr = dto.getSignUserIds().stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        String operatorType = "BEFORE".equals(dto.getSignType()) ? "ADD_SIGN_BEFORE" : "ADD_SIGN_AFTER";

        if ("BEFORE".equals(dto.getSignType())) {
            WorkOrderApproval signApproval = new WorkOrderApproval();
            signApproval.setWorkOrderId(approval.getWorkOrderId());
            signApproval.setFlowId(approval.getFlowId());
            signApproval.setNodeId(approval.getNodeId() + "_sign_before");
            signApproval.setNodeName(approval.getNodeName() + "-前加签");
            signApproval.setNodeType("SIGN");
            signApproval.setNodeIndex(approval.getNodeIndex());
            signApproval.setApproverType("SPECIFIED");
            signApproval.setApproverIds(signUserIdsStr);
            signApproval.setCurrentApproverUserId(dto.getSignUserIds().get(0));
            signApproval.setParallelType("SEQUENTIAL");
            signApproval.setStatus("PENDING");
            signApproval.setStartedAt(LocalDateTime.now());
            signApproval.setSignStatus("BEFORE");
            signApproval.setSignUserIds(signUserIdsStr);
            save(signApproval);

            approval.setSignStatus("PENDING_BEFORE_SIGN");
            updateById(approval);

            approvalLogService.logApprovalAction(
                    approval.getWorkOrderId(), signApproval.getId(),
                    signApproval.getNodeId(), signApproval.getNodeName(),
                    SecurityUtil.getCurrentUserId(), operatorType,
                    signUserIdsStr, "前加签：" + dto.getReason(), null, null, null
            );
        } else {
            approval.setSignStatus("AFTER_SIGN");
            approval.setSignUserIds(
                    Optional.ofNullable(approval.getSignUserIds())
                            .map(s -> s + "," + signUserIdsStr)
                            .orElse(signUserIdsStr)
            );
            updateById(approval);

            approvalLogService.logApprovalAction(approval, operatorType,
                    "后加签：" + dto.getReason(), null,
                    JSONUtil.toJsonStr(dto.getSignUserIds()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transfer(WorkOrderApprovalTransferDTO dto) {
        WorkOrderApproval approval = getById(dto.getApprovalId());
        if (approval == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND);
        }
        if (!"PENDING".equals(approval.getStatus())) {
            throw new BusinessException("当前审批节点已处理，无法转办");
        }

        approval.setTransferToUserId(dto.getToUserId());
        approval.setTransferReason(dto.getReason());
        approval.setCurrentApproverUserId(dto.getToUserId());
        approval.setStatus("TRANSFERRED");
        updateById(approval);

        WorkOrderApproval newApproval = new WorkOrderApproval();
        newApproval.setWorkOrderId(approval.getWorkOrderId());
        newApproval.setFlowId(approval.getFlowId());
        newApproval.setNodeId(approval.getNodeId());
        newApproval.setNodeName(approval.getNodeName());
        newApproval.setNodeType(approval.getNodeType());
        newApproval.setNodeIndex(approval.getNodeIndex());
        newApproval.setApproverType("SPECIFIED");
        newApproval.setApproverIds(String.valueOf(dto.getToUserId()));
        newApproval.setCurrentApproverUserId(dto.getToUserId());
        newApproval.setParallelType(approval.getParallelType());
        newApproval.setPassCount(approval.getPassCount());
        newApproval.setTotalCount(approval.getTotalCount());
        newApproval.setMinPassRatio(approval.getMinPassRatio());
        newApproval.setStatus("PENDING");
        newApproval.setStartedAt(LocalDateTime.now());
        save(newApproval);

        approvalLogService.logApprovalAction(
                approval.getWorkOrderId(), approval.getId(),
                approval.getNodeId(), approval.getNodeName(),
                SecurityUtil.getCurrentUserId(), "TRANSFER",
                String.valueOf(dto.getToUserId()),
                "转办原因：" + dto.getReason(), null, null, null
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleCountersign(WorkOrderApprovalDTO dto) {
        WorkOrderApproval approval = getById(dto.getApprovalId());
        validateApproval(approval);

        if (!"COUNTERSIGN".equals(approval.getNodeType())) {
            throw new BusinessException("非会签节点，请使用普通审批");
        }

        if ("PASS".equals(dto.getAction())) {
            approval.setPassCount(approval.getPassCount() + 1);
            approval.setStatus("PARTIAL_APPROVED");
            approval.setOpinion(dto.getOpinion());
            approval.setCompletedAt(LocalDateTime.now());
            updateById(approval);

            approvalLogService.logApprovalAction(approval, "COUNTERSIGN",
                    "会签通过（第" + approval.getPassCount() + "/" + approval.getTotalCount() + "人）",
                    dto.getOpinion(), null);

            handleCountersignPass(approval);
        } else {
            approval.setStatus("REJECTED");
            approval.setAction("REJECT");
            approval.setOpinion(dto.getOpinion());
            approval.setCompletedAt(LocalDateTime.now());
            updateById(approval);

            approvalLogService.logApprovalAction(approval, "COUNTERSIGN", "会签驳回", dto.getOpinion(), null);

            List<WorkOrderApproval> parallelApprovals = baseMapper.selectParallelApprovals(
                    approval.getWorkOrderId(), approval.getNodeId());
            for (WorkOrderApproval pa : parallelApprovals) {
                if ("PENDING".equals(pa.getStatus())) {
                    pa.setStatus("REJECTED");
                    pa.setAction("REJECT");
                    pa.setCompletedAt(LocalDateTime.now());
                    updateById(pa);
                }
            }

            endFlow(approval.getWorkOrderId(), "REJECT", dto.getOpinion());
        }
    }

    private void handleCountersignPass(WorkOrderApproval approval) {
        List<WorkOrderApproval> parallelApprovals = baseMapper.selectParallelApprovals(
                approval.getWorkOrderId(), approval.getNodeId());

        int totalApproved = 0;
        int totalCount = approval.getTotalCount();
        for (WorkOrderApproval pa : parallelApprovals) {
            if ("PARTIAL_APPROVED".equals(pa.getStatus()) || "APPROVED".equals(pa.getStatus())) {
                totalApproved++;
            }
        }

        BigDecimal actualRatio = BigDecimal.valueOf(totalApproved)
                .divide(BigDecimal.valueOf(totalCount), 4, java.math.RoundingMode.HALF_UP);

        if (actualRatio.compareTo(approval.getMinPassRatio()) >= 0) {
            for (WorkOrderApproval pa : parallelApprovals) {
                if ("PARTIAL_APPROVED".equals(pa.getStatus())) {
                    pa.setStatus("APPROVED");
                    pa.setAction("PASS");
                    updateById(pa);
                } else if ("PENDING".equals(pa.getStatus())) {
                    pa.setStatus("SKIPPED");
                    updateById(pa);
                }
            }
            moveToNextNode(approval.getWorkOrderId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveToNextNode(Long workOrderId) {
        List<WorkOrderApproval> currentNodeApprovals = lambdaQuery()
                .eq(WorkOrderApproval::getWorkOrderId, workOrderId)
                .orderByDesc(WorkOrderApproval::getNodeIndex)
                .list();

        if (CollUtil.isEmpty(currentNodeApprovals)) {
            endFlow(workOrderId, "PASS", "流程完成");
            return;
        }

        WorkOrderApproval lastApproval = currentNodeApprovals.get(0);
        boolean allApproved = currentNodeApprovals.stream()
                .allMatch(a -> "APPROVED".equals(a.getStatus()) || "SKIPPED".equals(a.getStatus()));

        if (!allApproved) {
            return;
        }

        if (StrUtil.isNotBlank(lastApproval.getSignUserIds()) && "AFTER_SIGN".equals(lastApproval.getSignStatus())) {
            handleAfterSign(lastApproval);
            return;
        }

        WorkOrderFlow flow = workOrderFlowService.getById(lastApproval.getFlowId());
        if (flow == null) {
            endFlow(workOrderId, "PASS", "流程完成");
            return;
        }

        List<FlowNodeConfig> nodes = parseFlowConfig(flow.getFlowConfig());
        nodes.sort(Comparator.comparingInt(FlowNodeConfig::getNodeIndex));

        int nextIndex = -1;
        for (int i = 0; i < nodes.size(); i++) {
            if (nodes.get(i).getNodeIndex().equals(lastApproval.getNodeIndex())
                    || nodes.get(i).getNodeId().equals(lastApproval.getNodeId())) {
                nextIndex = i + 1;
                break;
            }
        }

        if (nextIndex == -1 || nextIndex >= nodes.size()) {
            endFlow(workOrderId, "PASS", "流程完成");
            return;
        }

        FlowNodeConfig nextNode = nodes.get(nextIndex);
        createApprovalsForNode(workOrderService.getById(workOrderId), flow, nextNode, nextIndex);

        approvalLogService.logApprovalAction(
                workOrderId, null, nextNode.getNodeId(), nextNode.getNodeName(),
                null, "AUTO_FLOW", null,
                "自动流转至下一节点：" + nextNode.getNodeName(),
                null, null, null
        );
    }

    private void handleAfterSign(WorkOrderApproval approval) {
        List<Long> signUserIds = Arrays.stream(approval.getSignUserIds().split(","))
                .map(Long::valueOf)
                .collect(Collectors.toList());

        for (int i = 0; i < signUserIds.size(); i++) {
            WorkOrderApproval signApproval = new WorkOrderApproval();
            signApproval.setWorkOrderId(approval.getWorkOrderId());
            signApproval.setFlowId(approval.getFlowId());
            signApproval.setNodeId(approval.getNodeId() + "_sign_after_" + i);
            signApproval.setNodeName(approval.getNodeName() + "-后加签" + (i + 1));
            signApproval.setNodeType("SIGN");
            signApproval.setNodeIndex(approval.getNodeIndex());
            signApproval.setApproverType("SPECIFIED");
            signApproval.setApproverIds(String.valueOf(signUserIds.get(i)));
            signApproval.setCurrentApproverUserId(signUserIds.get(i));
            signApproval.setParallelType("SEQUENTIAL");
            signApproval.setStatus(i == 0 ? "PENDING" : "WAITING");
            signApproval.setStartedAt(LocalDateTime.now());
            signApproval.setSignStatus("AFTER");
            save(signApproval);
        }

        approval.setSignStatus("AFTER_SIGN_PROCESSING");
        updateById(approval);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void endFlow(Long workOrderId, String action, String opinion) {
        List<WorkOrderApproval> pendingApprovals = lambdaQuery()
                .eq(WorkOrderApproval::getWorkOrderId, workOrderId)
                .eq(WorkOrderApproval::getStatus, "PENDING")
                .list();
        for (WorkOrderApproval approval : pendingApprovals) {
            approval.setStatus("PASS".equals(action) ? "SKIPPED" : "REJECTED");
            approval.setAction(action);
            approval.setCompletedAt(LocalDateTime.now());
            updateById(approval);
        }

        WorkOrder workOrder = workOrderService.getById(workOrderId);
        if (workOrder != null) {
            if ("PASS".equals(action)) {
                workOrder.setStatus("PROCESSING");
            } else {
                workOrder.setStatus("REJECTED");
            }
            workOrderService.updateById(workOrder);
        }

        approvalLogService.logApprovalAction(
                workOrderId, null, null, null,
                SecurityUtil.getCurrentUserId(), "END_FLOW", null,
                "流程结束：" + ("PASS".equals(action) ? "审批通过" : "审批驳回") +
                        (StrUtil.isNotBlank(opinion) ? "，原因：" + opinion : ""),
                null, null, null
        );
    }

    @Override
    public List<WorkOrderApprovalVO> getApprovalHistory(Long workOrderId) {
        LambdaQueryWrapper<WorkOrderApproval> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkOrderApproval::getWorkOrderId, workOrderId);
        wrapper.orderByAsc(WorkOrderApproval::getNodeIndex, WorkOrderApproval::getCreateTime);
        List<WorkOrderApproval> list = list(wrapper);
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    private void createApprovalsForNode(WorkOrder workOrder, WorkOrderFlow flow, FlowNodeConfig node, int nodeIdx) {
        if ("PARALLEL".equals(node.getParallelType()) && CollUtil.isNotEmpty(node.getApproverIds())) {
            int totalCount = node.getApproverIds().size();
            for (Long approverId : node.getApproverIds()) {
                WorkOrderApproval approval = new WorkOrderApproval();
                approval.setWorkOrderId(workOrder.getId());
                approval.setFlowId(flow.getId());
                approval.setNodeId(node.getNodeId());
                approval.setNodeName(node.getNodeName());
                approval.setNodeType("COUNTERSIGN");
                approval.setNodeIndex(node.getNodeIndex() != null ? node.getNodeIndex() : nodeIdx);
                approval.setApproverType(node.getApproverType());
                approval.setApproverIds(String.valueOf(approverId));
                approval.setCurrentApproverUserId(approverId);
                approval.setParallelType("PARALLEL");
                approval.setPassCount(0);
                approval.setTotalCount(totalCount);
                approval.setMinPassRatio(node.getMinPassRatio() != null ? node.getMinPassRatio() : BigDecimal.ONE);
                approval.setStatus("PENDING");
                approval.setStartedAt(LocalDateTime.now());
                if (node.getDeadlineHours() != null) {
                    approval.setDeadline(LocalDateTime.now().plusHours(node.getDeadlineHours()));
                }
                save(approval);
            }
        } else {
            WorkOrderApproval approval = new WorkOrderApproval();
            approval.setWorkOrderId(workOrder.getId());
            approval.setFlowId(flow.getId());
            approval.setNodeId(node.getNodeId());
            approval.setNodeName(node.getNodeName());
            approval.setNodeType("APPROVAL");
            approval.setNodeIndex(node.getNodeIndex() != null ? node.getNodeIndex() : nodeIdx);
            approval.setApproverType(node.getApproverType());
            String approverIdsStr = CollUtil.isNotEmpty(node.getApproverIds())
                    ? node.getApproverIds().stream().map(String::valueOf).collect(Collectors.joining(","))
                    : null;
            approval.setApproverIds(approverIdsStr);
            if (CollUtil.isNotEmpty(node.getApproverIds())) {
                approval.setCurrentApproverUserId(node.getApproverIds().get(0));
            }
            approval.setParallelType("SEQUENTIAL");
            approval.setMinPassRatio(BigDecimal.ONE);
            approval.setStatus("PENDING");
            approval.setStartedAt(LocalDateTime.now());
            if (node.getDeadlineHours() != null) {
                approval.setDeadline(LocalDateTime.now().plusHours(node.getDeadlineHours()));
            }
            save(approval);
        }
    }

    private void validateApproval(WorkOrderApproval approval) {
        if (approval == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND);
        }
        if (!"PENDING".equals(approval.getStatus())) {
            throw new BusinessException("当前审批节点已处理");
        }
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        boolean isApprover = userId.equals(approval.getCurrentApproverUserId());
        if (!isApprover && StrUtil.isNotBlank(approval.getApproverIds())) {
            isApprover = Arrays.asList(approval.getApproverIds().split(","))
                    .contains(String.valueOf(userId));
        }
        if (!isApprover) {
            throw new BusinessException("您不是当前审批人，无权操作");
        }
    }

    private List<FlowNodeConfig> parseFlowConfig(String flowConfig) {
        try {
            return JSONUtil.toList(flowConfig, FlowNodeConfig.class);
        } catch (Exception e) {
            log.error("解析流程配置失败: {}", flowConfig, e);
            return Collections.emptyList();
        }
    }

    private PageResult<WorkOrderApprovalVO> convertToVOPage(IPage<WorkOrderApproval> page) {
        List<WorkOrderApprovalVO> voList = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        PageResult<WorkOrderApprovalVO> result = new PageResult<>();
        result.setTotal(page.getTotal());
        result.setCurrent(page.getCurrent());
        result.setPageSize(page.getSize());
        result.setPages(page.getPages());
        result.setRecords(voList);
        return result;
    }

    private WorkOrderApprovalVO convertToVO(WorkOrderApproval approval) {
        WorkOrderApprovalVO vo = new WorkOrderApprovalVO();
        vo.setId(approval.getId());
        vo.setWorkOrderId(approval.getWorkOrderId());
        WorkOrder workOrder = workOrderService.getById(approval.getWorkOrderId());
        if (workOrder != null) {
            vo.setOrderNo(workOrder.getOrderNo());
            vo.setOrderTitle(workOrder.getTitle());
        }
        vo.setFlowId(approval.getFlowId());
        WorkOrderFlow flow = workOrderFlowService.getById(approval.getFlowId());
        if (flow != null) {
            vo.setFlowName(flow.getFlowName());
        }
        vo.setNodeId(approval.getNodeId());
        vo.setNodeName(approval.getNodeName());
        vo.setNodeType(approval.getNodeType());
        vo.setNodeIndex(approval.getNodeIndex());
        vo.setApproverType(approval.getApproverType());
        vo.setApproverIds(approval.getApproverIds());
        vo.setCurrentApproverUserId(approval.getCurrentApproverUserId());
        vo.setParallelType(approval.getParallelType());
        vo.setPassCount(approval.getPassCount());
        vo.setTotalCount(approval.getTotalCount());
        vo.setMinPassRatio(approval.getMinPassRatio());
        vo.setSignStatus(approval.getSignStatus());
        vo.setSignUserIds(approval.getSignUserIds());
        vo.setTransferToUserId(approval.getTransferToUserId());
        vo.setTransferReason(approval.getTransferReason());
        vo.setOpinion(approval.getOpinion());
        vo.setApproveFiles(approval.getApproveFiles());
        vo.setAction(approval.getAction());
        vo.setStatus(approval.getStatus());
        vo.setStatusName(getStatusName(approval.getStatus()));
        vo.setStartedAt(approval.getStartedAt());
        vo.setCompletedAt(approval.getCompletedAt());
        vo.setDeadline(approval.getDeadline());
        vo.setCreateTime(approval.getCreateTime());
        return vo;
    }

    private String getStatusName(String status) {
        if (status == null) return "";
        return switch (status) {
            case "PENDING" -> "待审批";
            case "APPROVED" -> "已通过";
            case "REJECTED" -> "已驳回";
            case "TRANSFERRED" -> "已转办";
            case "PARTIAL_APPROVED" -> "部分通过";
            case "SKIPPED" -> "已跳过";
            case "WAITING" -> "等待中";
            default -> status;
        };
    }
}
