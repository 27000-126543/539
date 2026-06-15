package com.omnichannel.crm.service.workorder.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.common.exception.BusinessException;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.ResultCode;
import com.omnichannel.crm.common.util.SecurityUtil;
import com.omnichannel.crm.dto.workorder.WorkOrderCcDTO;
import com.omnichannel.crm.entity.workorder.WorkOrder;
import com.omnichannel.crm.entity.workorder.WorkOrderCc;
import com.omnichannel.crm.mapper.workorder.WorkOrderCcMapper;
import com.omnichannel.crm.service.workorder.WorkOrderCcService;
import com.omnichannel.crm.service.workorder.WorkOrderService;
import com.omnichannel.crm.vo.workorder.WorkOrderCcVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkOrderCcServiceImpl extends ServiceImpl<WorkOrderCcMapper, WorkOrderCc> implements WorkOrderCcService {

    private final WorkOrderService workOrderService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendCc(WorkOrderCcDTO dto) {
        sendCc(dto.getWorkOrderId(), dto.getCcUserIds(), dto.getCcReason());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendCc(Long workOrderId, List<Long> ccUserIds, String ccReason) {
        WorkOrder workOrder = workOrderService.getById(workOrderId);
        if (workOrder == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND);
        }
        if (ccUserIds == null || ccUserIds.isEmpty()) {
            return;
        }
        List<WorkOrderCc> ccList = new ArrayList<>();
        for (Long userId : ccUserIds) {
            WorkOrderCc cc = new WorkOrderCc();
            cc.setWorkOrderId(workOrderId);
            cc.setCcUserId(userId);
            cc.setCcReason(ccReason);
            cc.setIsRead(0);
            ccList.add(cc);
        }
        saveBatch(ccList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long id) {
        WorkOrderCc cc = getById(id);
        if (cc == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND);
        }
        Long currentUserId = SecurityUtil.getCurrentUserIdOrThrow();
        if (!cc.getCcUserId().equals(currentUserId)) {
            throw new BusinessException("无权操作此抄送记录");
        }
        cc.setIsRead(1);
        cc.setReadTime(LocalDateTime.now());
        updateById(cc);
    }

    @Override
    public PageResult<WorkOrderCcVO> getMyCcList(Integer isRead, Long current, Long pageSize) {
        Long currentUserId = SecurityUtil.getCurrentUserIdOrThrow();
        LambdaQueryWrapper<WorkOrderCc> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkOrderCc::getCcUserId, currentUserId);
        wrapper.eq(isRead != null, WorkOrderCc::getIsRead, isRead);
        wrapper.orderByDesc(WorkOrderCc::getCreateTime);
        IPage<WorkOrderCc> page = page(new Page<>(current, pageSize), wrapper);

        List<WorkOrderCcVO> voList = new ArrayList<>();
        for (WorkOrderCc cc : page.getRecords()) {
            voList.add(convertToVO(cc));
        }

        PageResult<WorkOrderCcVO> result = new PageResult<>();
        result.setTotal(page.getTotal());
        result.setCurrent(page.getCurrent());
        result.setPageSize(page.getSize());
        result.setPages(page.getPages());
        result.setRecords(voList);
        return result;
    }

    @Override
    public List<WorkOrderCcVO> getCcListByWorkOrder(Long workOrderId) {
        LambdaQueryWrapper<WorkOrderCc> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkOrderCc::getWorkOrderId, workOrderId);
        wrapper.orderByAsc(WorkOrderCc::getCreateTime);
        List<WorkOrderCc> list = list(wrapper);
        List<WorkOrderCcVO> voList = new ArrayList<>();
        for (WorkOrderCc cc : list) {
            voList.add(convertToVO(cc));
        }
        return voList;
    }

    private WorkOrderCcVO convertToVO(WorkOrderCc cc) {
        WorkOrderCcVO vo = new WorkOrderCcVO();
        vo.setId(cc.getId());
        vo.setWorkOrderId(cc.getWorkOrderId());
        WorkOrder workOrder = workOrderService.getById(cc.getWorkOrderId());
        if (workOrder != null) {
            vo.setOrderNo(workOrder.getOrderNo());
            vo.setOrderTitle(workOrder.getTitle());
        }
        vo.setCcUserId(cc.getCcUserId());
        vo.setCcReason(cc.getCcReason());
        vo.setIsRead(cc.getIsRead());
        vo.setReadTime(cc.getReadTime());
        vo.setCreateTime(cc.getCreateTime());
        return vo;
    }
}
