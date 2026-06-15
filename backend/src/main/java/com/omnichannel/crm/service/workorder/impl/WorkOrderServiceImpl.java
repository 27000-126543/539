package com.omnichannel.crm.service.workorder.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.common.exception.BusinessException;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.ResultCode;
import com.omnichannel.crm.common.util.SecurityUtil;
import com.omnichannel.crm.dto.workorder.*;
import com.omnichannel.crm.entity.workorder.WorkOrder;
import com.omnichannel.crm.mapper.workorder.WorkOrderMapper;
import com.omnichannel.crm.service.workorder.*;
import com.omnichannel.crm.vo.workorder.WorkOrderDashboardVO;
import com.omnichannel.crm.vo.workorder.WorkOrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkOrderServiceImpl extends ServiceImpl<WorkOrderMapper, WorkOrder> implements WorkOrderService {

    private final WorkOrderFlowService workOrderFlowService;
    private final WorkOrderApprovalService workOrderApprovalService;
    private final WorkOrderApprovalLogService approvalLogService;
    private final WorkOrderCcService workOrderCcService;

    @Override
    public PageResult<WorkOrderVO> pageQuery(WorkOrderQueryDTO queryDTO) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        Long currentDeptId = SecurityUtil.getCurrentDeptId();

        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<>();

        if (!SecurityUtil.hasRole("admin") && !SecurityUtil.hasPermission("workorder:view:all")) {
            wrapper.and(w -> w.eq(WorkOrder::getCreateBy, currentUserId)
                    .or().eq(WorkOrder::getOwnerUserId, currentUserId)
                    .or().eq(WorkOrder::getSubmitDeptId, currentDeptId)
                    .or().eq(WorkOrder::getOwnerDeptId, currentDeptId));
        }

        wrapper.eq(StrUtil.isNotBlank(queryDTO.getStatus()), WorkOrder::getStatus, queryDTO.getStatus());
        wrapper.eq(StrUtil.isNotBlank(queryDTO.getType()), WorkOrder::getType, queryDTO.getType());
        wrapper.eq(queryDTO.getPriority() != null, WorkOrder::getPriority, queryDTO.getPriority());
        wrapper.eq(queryDTO.getCreateBy() != null, WorkOrder::getCreateBy, queryDTO.getCreateBy());
        wrapper.eq(queryDTO.getOwnerUserId() != null, WorkOrder::getOwnerUserId, queryDTO.getOwnerUserId());
        wrapper.eq(queryDTO.getCustomerId() != null, WorkOrder::getCustomerId, queryDTO.getCustomerId());
        wrapper.eq(StrUtil.isNotBlank(queryDTO.getCategory()), WorkOrder::getCategory, queryDTO.getCategory());
        wrapper.ge(queryDTO.getStartTime() != null, WorkOrder::getCreateTime, queryDTO.getStartTime());
        wrapper.le(queryDTO.getEndTime() != null, WorkOrder::getCreateTime, queryDTO.getEndTime());

        if (StrUtil.isNotBlank(queryDTO.getKeyword())) {
            wrapper.and(w -> w.like(WorkOrder::getTitle, queryDTO.getKeyword())
                    .or().like(WorkOrder::getOrderNo, queryDTO.getKeyword())
                    .or().like(WorkOrder::getDescription, queryDTO.getKeyword()));
        }

        wrapper.orderByDesc(WorkOrder::getPriority, WorkOrder::getCreateTime);

        IPage<WorkOrder> page = page(queryDTO.toPage(), wrapper);
        List<WorkOrderVO> voList = new ArrayList<>();
        for (WorkOrder order : page.getRecords()) {
            voList.add(convertToVO(order));
        }

        PageResult<WorkOrderVO> result = new PageResult<>();
        result.setTotal(page.getTotal());
        result.setCurrent(page.getCurrent());
        result.setPageSize(page.getSize());
        result.setPages(page.getPages());
        result.setRecords(voList);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderVO create(WorkOrderCreateDTO dto) {
        Long currentUserId = SecurityUtil.getCurrentUserIdOrThrow();
        Long currentDeptId = SecurityUtil.getCurrentDeptId();

        WorkOrder workOrder = new WorkOrder();
        workOrder.setOrderNo(generateOrderNo());
        workOrder.setTitle(dto.getTitle());
        workOrder.setCategory(dto.getCategory());
        workOrder.setType(dto.getType());
        workOrder.setPriority(dto.getPriority() != null ? dto.getPriority() : 2);
        workOrder.setSeverity(dto.getSeverity() != null ? dto.getSeverity() : 2);
        workOrder.setDescription(dto.getDescription());
        workOrder.setAttachments(dto.getAttachments());
        workOrder.setCustomerId(dto.getCustomerId());
        workOrder.setContactId(dto.getContactId());
        workOrder.setSource(dto.getSource() != null ? dto.getSource() : "MANUAL");
        workOrder.setSourceChannel(dto.getSourceChannel());
        workOrder.setSubmitUserId(currentUserId);
        workOrder.setSubmitDeptId(currentDeptId);
        workOrder.setOwnerUserId(dto.getOwnerUserId() != null ? dto.getOwnerUserId() : currentUserId);
        workOrder.setOwnerDeptId(dto.getOwnerDeptId() != null ? dto.getOwnerDeptId() : currentDeptId);
        workOrder.setExpectedTime(dto.getExpectedTime());
        workOrder.setSlaLevel(dto.getSlaLevel());
        workOrder.setStatus("DRAFT");
        workOrder.setTags(dto.getTags());
        save(workOrder);

        if (CollUtil.isNotEmpty(dto.getCcUserIds())) {
            workOrderCcService.sendCc(workOrder.getId(), dto.getCcUserIds(), dto.getCcReason());
        }

        return convertToVO(workOrder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WorkOrderUpdateDTO dto) {
        WorkOrder workOrder = getById(dto.getId());
        if (workOrder == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND);
        }

        validateEditPermission(workOrder);

        if (!"DRAFT".equals(workOrder.getStatus()) && !"PROCESSING".equals(workOrder.getStatus())) {
            throw new BusinessException("当前状态不允许修改");
        }

        if (dto.getTitle() != null) workOrder.setTitle(dto.getTitle());
        if (dto.getCategory() != null) workOrder.setCategory(dto.getCategory());
        if (dto.getType() != null) workOrder.setType(dto.getType());
        if (dto.getPriority() != null) workOrder.setPriority(dto.getPriority());
        if (dto.getSeverity() != null) workOrder.setSeverity(dto.getSeverity());
        if (dto.getDescription() != null) workOrder.setDescription(dto.getDescription());
        if (dto.getAttachments() != null) workOrder.setAttachments(dto.getAttachments());
        if (dto.getCustomerId() != null) workOrder.setCustomerId(dto.getCustomerId());
        if (dto.getContactId() != null) workOrder.setContactId(dto.getContactId());
        if (dto.getSource() != null) workOrder.setSource(dto.getSource());
        if (dto.getSourceChannel() != null) workOrder.setSourceChannel(dto.getSourceChannel());
        if (dto.getOwnerUserId() != null) workOrder.setOwnerUserId(dto.getOwnerUserId());
        if (dto.getOwnerDeptId() != null) workOrder.setOwnerDeptId(dto.getOwnerDeptId());
        if (dto.getExpectedTime() != null) workOrder.setExpectedTime(dto.getExpectedTime());
        if (dto.getSlaLevel() != null) workOrder.setSlaLevel(dto.getSlaLevel());
        if (dto.getStage() != null) workOrder.setStage(dto.getStage());
        if (dto.getResolution() != null) workOrder.setResolution(dto.getResolution());
        if (dto.getTags() != null) workOrder.setTags(dto.getTags());

        updateById(workOrder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        WorkOrder workOrder = getById(id);
        if (workOrder == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND);
        }

        validateEditPermission(workOrder);

        if (!"DRAFT".equals(workOrder.getStatus()) && !"REJECTED".equals(workOrder.getStatus())) {
            throw new BusinessException("仅草稿或驳回状态可删除");
        }

        removeById(id);
    }

    @Override
    public WorkOrderVO detail(Long id) {
        WorkOrder workOrder = getById(id);
        if (workOrder == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND);
        }

        Long currentUserId = SecurityUtil.getCurrentUserId();
        Long currentDeptId = SecurityUtil.getCurrentDeptId();

        if (!SecurityUtil.hasRole("admin") && !SecurityUtil.hasPermission("workorder:view:all")) {
            boolean canView = Objects.equals(workOrder.getCreateBy(), currentUserId)
                    || Objects.equals(workOrder.getOwnerUserId(), currentUserId)
                    || Objects.equals(workOrder.getSubmitDeptId(), currentDeptId)
                    || Objects.equals(workOrder.getOwnerDeptId(), currentDeptId);
            if (!canView) {
                throw new BusinessException("无权查看此工单");
            }
        }

        return convertToVO(workOrder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitApproval(WorkOrderSubmitApprovalDTO dto) {
        WorkOrder workOrder = getById(dto.getWorkOrderId());
        if (workOrder == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND);
        }

        validateEditPermission(workOrder);

        if (!"DRAFT".equals(workOrder.getStatus()) && !"REJECTED".equals(workOrder.getStatus())) {
            throw new BusinessException("当前状态不允许提交审批");
        }

        if (CollUtil.isNotEmpty(dto.getCcUserIds())) {
            workOrderCcService.sendCc(workOrder.getId(), dto.getCcUserIds(), dto.getCcReason());
        }

        workOrderApprovalService.startApprovalFlow(workOrder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transfer(WorkOrderTransferDTO dto) {
        WorkOrder workOrder = getById(dto.getWorkOrderId());
        if (workOrder == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND);
        }

        Long currentUserId = SecurityUtil.getCurrentUserIdOrThrow();

        if (!Objects.equals(workOrder.getOwnerUserId(), currentUserId)
                && !Objects.equals(workOrder.getCreateBy(), currentUserId)
                && !SecurityUtil.hasRole("admin")) {
            throw new BusinessException("无权转办此工单");
        }

        if (!"PROCESSING".equals(workOrder.getStatus()) && !"PENDING_APPROVAL".equals(workOrder.getStatus())) {
            throw new BusinessException("当前状态不允许转办");
        }

        workOrder.setOwnerUserId(dto.getToUserId());
        updateById(workOrder);

        approvalLogService.logApprovalAction(
                workOrder.getId(), null, null, null,
                currentUserId, "TRANSFER_ORDER",
                String.valueOf(dto.getToUserId()),
                "工单转办，原因：" + dto.getReason(),
                null, null, null
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void urge(WorkOrderUrgeDTO dto) {
        WorkOrder workOrder = getById(dto.getWorkOrderId());
        if (workOrder == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND);
        }

        Long currentUserId = SecurityUtil.getCurrentUserIdOrThrow();

        if (!Objects.equals(workOrder.getCreateBy(), currentUserId)
                && !Objects.equals(workOrder.getSubmitUserId(), currentUserId)
                && !SecurityUtil.hasRole("admin")) {
            throw new BusinessException("仅提交人或管理员可催办");
        }

        approvalLogService.logApprovalAction(
                workOrder.getId(), null, null, null,
                currentUserId, "URGE",
                String.valueOf(workOrder.getOwnerUserId()),
                "催办工单" + (dto.getRemark() != null ? "：" + dto.getRemark() : ""),
                null, null, null
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void close(WorkOrderCloseDTO dto) {
        WorkOrder workOrder = getById(dto.getWorkOrderId());
        if (workOrder == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND);
        }

        Long currentUserId = SecurityUtil.getCurrentUserIdOrThrow();

        if (!Objects.equals(workOrder.getOwnerUserId(), currentUserId)
                && !Objects.equals(workOrder.getCreateBy(), currentUserId)
                && !SecurityUtil.hasRole("admin")) {
            throw new BusinessException("无权关闭此工单");
        }

        if (!"PROCESSING".equals(workOrder.getStatus())) {
            throw new BusinessException("仅处理中状态可关闭");
        }

        workOrder.setResolution(dto.getResolution());
        workOrder.setStatus("CLOSED");
        updateById(workOrder);

        approvalLogService.logApprovalAction(
                workOrder.getId(), null, null, null,
                currentUserId, "CLOSE", null,
                "关闭工单，解决方案：" + dto.getResolution(),
                null, null, null
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void evaluateSatisfaction(WorkOrderSatisfactionDTO dto) {
        WorkOrder workOrder = getById(dto.getWorkOrderId());
        if (workOrder == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND);
        }

        Long currentUserId = SecurityUtil.getCurrentUserIdOrThrow();

        if (!Objects.equals(workOrder.getCreateBy(), currentUserId)
                && !SecurityUtil.hasRole("admin")) {
            throw new BusinessException("仅提交人可评价满意度");
        }

        if (!"CLOSED".equals(workOrder.getStatus())) {
            throw new BusinessException("仅已关闭工单可评价满意度");
        }

        workOrder.setSatisfaction(dto.getSatisfaction());
        workOrder.setSatisfactionFeedback(dto.getFeedback());
        updateById(workOrder);
    }

    @Override
    public WorkOrderDashboardVO getDashboard() {
        Long currentDeptId = SecurityUtil.getCurrentDeptId();
        List<Long> deptIds = SecurityUtil.hasRole("admin") || SecurityUtil.hasPermission("workorder:view:all")
                ? null : Collections.singletonList(currentDeptId);

        WorkOrderDashboardVO vo = new WorkOrderDashboardVO();

        List<Map<String, Object>> statusCounts = baseMapper.selectStatusCount(deptIds);
        Map<String, Object> statusMap = new HashMap<>();
        long total = 0;
        long draft = 0, pending = 0, processing = 0, closed = 0, urgent = 0;

        for (Map<String, Object> row : statusCounts) {
            String status = String.valueOf(row.get("status"));
            long count = ((Number) row.get("count")).longValue();
            statusMap.put(status, count);
            total += count;
            switch (status) {
                case "DRAFT" -> draft = count;
                case "PENDING_APPROVAL" -> pending = count;
                case "PROCESSING" -> processing = count;
                case "CLOSED" -> closed = count;
            }
        }

        long urgentCount = lambdaQuery()
                .eq(WorkOrder::getPriority, 4)
                .in(!SecurityUtil.hasRole("admin") && !SecurityUtil.hasPermission("workorder:view:all"),
                        WorkOrder::getSubmitDeptId, deptIds != null ? deptIds : Collections.emptyList())
                .count();

        vo.setTotalCount(total);
        vo.setDraftCount(draft);
        vo.setPendingApprovalCount(pending);
        vo.setProcessingCount(processing);
        vo.setClosedCount(closed);
        vo.setUrgentCount(urgentCount);
        vo.setStatusDistribution(statusMap);

        LocalDateTime startTime = LocalDateTime.of(LocalDate.now().minusDays(29), LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.now();
        List<Map<String, Object>> trendData = baseMapper.selectTrendData(startTime, endTime, deptIds);
        vo.setTrendData(trendData);

        Long slaCompliant = baseMapper.countSlaCompliant(deptIds);
        Long totalClosed = baseMapper.countTotalClosed(deptIds);
        double slaRate = totalClosed > 0 ? (slaCompliant * 100.0 / totalClosed) : 0;

        vo.setSlaCompliantCount(slaCompliant);
        vo.setTotalClosedCount(totalClosed);
        vo.setSlaComplianceRate(Math.round(slaRate * 100.0) / 100.0);

        Double avgDuration = baseMapper.selectAvgHandleDuration(deptIds);
        vo.setAvgHandleDuration(avgDuration != null ? Math.round(avgDuration * 100.0) / 100.0 : 0.0);

        return vo;
    }

    private String generateOrderNo() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String random = IdUtil.getSnowflakeNextIdStr().substring(8);
        return "WO" + dateStr + random;
    }

    private void validateEditPermission(WorkOrder workOrder) {
        Long currentUserId = SecurityUtil.getCurrentUserIdOrThrow();
        if (!Objects.equals(workOrder.getCreateBy(), currentUserId)
                && !Objects.equals(workOrder.getOwnerUserId(), currentUserId)
                && !SecurityUtil.hasRole("admin")) {
            throw new BusinessException("无权操作此工单");
        }
    }

    private WorkOrderVO convertToVO(WorkOrder order) {
        WorkOrderVO vo = new WorkOrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setTitle(order.getTitle());
        vo.setCategory(order.getCategory());
        vo.setType(order.getType());
        vo.setPriority(order.getPriority());
        vo.setSeverity(order.getSeverity());
        vo.setDescription(order.getDescription());
        vo.setAttachments(order.getAttachments());
        vo.setCustomerId(order.getCustomerId());
        vo.setContactId(order.getContactId());
        vo.setSource(order.getSource());
        vo.setSourceChannel(order.getSourceChannel());
        vo.setSubmitUserId(order.getSubmitUserId());
        vo.setSubmitDeptId(order.getSubmitDeptId());
        vo.setOwnerUserId(order.getOwnerUserId());
        vo.setOwnerDeptId(order.getOwnerDeptId());
        vo.setExpectedTime(order.getExpectedTime());
        vo.setSlaLevel(order.getSlaLevel());
        vo.setStatus(order.getStatus());
        vo.setStatusName(getStatusName(order.getStatus()));
        vo.setStage(order.getStage());
        vo.setResolution(order.getResolution());
        vo.setSatisfaction(order.getSatisfaction());
        vo.setSatisfactionFeedback(order.getSatisfactionFeedback());
        vo.setTags(order.getTags());
        vo.setCreateTime(order.getCreateTime());
        vo.setUpdateTime(order.getUpdateTime());
        return vo;
    }

    private String getStatusName(String status) {
        if (status == null) return "";
        return switch (status) {
            case "DRAFT" -> "草稿";
            case "PENDING_APPROVAL" -> "待审批";
            case "PROCESSING" -> "处理中";
            case "REJECTED" -> "已驳回";
            case "CLOSED" -> "已关闭";
            default -> status;
        };
    }
}
