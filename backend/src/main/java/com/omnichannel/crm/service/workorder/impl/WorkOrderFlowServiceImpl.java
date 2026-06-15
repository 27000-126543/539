package com.omnichannel.crm.service.workorder.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.common.exception.BusinessException;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.ResultCode;
import com.omnichannel.crm.dto.workorder.WorkOrderFlowCreateDTO;
import com.omnichannel.crm.dto.workorder.WorkOrderFlowUpdateDTO;
import com.omnichannel.crm.entity.workorder.WorkOrderFlow;
import com.omnichannel.crm.mapper.workorder.WorkOrderFlowMapper;
import com.omnichannel.crm.service.workorder.WorkOrderFlowService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WorkOrderFlowServiceImpl extends ServiceImpl<WorkOrderFlowMapper, WorkOrderFlow> implements WorkOrderFlowService {

    @Override
    public PageResult<WorkOrderFlow> pageQuery(String flowName, String orderType, Integer status, Long current, Long pageSize) {
        LambdaQueryWrapper<WorkOrderFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(flowName), WorkOrderFlow::getFlowName, flowName);
        wrapper.eq(StrUtil.isNotBlank(orderType), WorkOrderFlow::getOrderType, orderType);
        wrapper.eq(status != null, WorkOrderFlow::getStatus, status);
        wrapper.orderByDesc(WorkOrderFlow::getCreateTime);
        IPage<WorkOrderFlow> page = page(new Page<>(current, pageSize), wrapper);
        return PageResult.of(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderFlow create(WorkOrderFlowCreateDTO dto) {
        Long count = lambdaQuery()
                .eq(WorkOrderFlow::getFlowCode, dto.getFlowCode())
                .count();
        if (count > 0) {
            throw new BusinessException("流程编码已存在");
        }
        WorkOrderFlow flow = new WorkOrderFlow();
        flow.setFlowName(dto.getFlowName());
        flow.setFlowCode(dto.getFlowCode());
        flow.setOrderType(dto.getOrderType());
        flow.setFlowConfig(dto.getFlowConfig());
        flow.setRemark(dto.getRemark());
        flow.setVersion(1);
        flow.setStatus(1);
        save(flow);
        return flow;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WorkOrderFlowUpdateDTO dto) {
        WorkOrderFlow flow = getById(dto.getId());
        if (flow == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND);
        }
        if (dto.getFlowName() != null) {
            flow.setFlowName(dto.getFlowName());
        }
        if (dto.getOrderType() != null) {
            flow.setOrderType(dto.getOrderType());
        }
        if (dto.getFlowConfig() != null) {
            flow.setFlowConfig(dto.getFlowConfig());
        }
        if (dto.getRemark() != null) {
            flow.setRemark(dto.getRemark());
        }
        if (dto.getStatus() != null) {
            flow.setStatus(dto.getStatus());
        }
        updateById(flow);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        WorkOrderFlow flow = getById(id);
        if (flow == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND);
        }
        removeById(id);
    }

    @Override
    public WorkOrderFlow detail(Long id) {
        WorkOrderFlow flow = getById(id);
        if (flow == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND);
        }
        return flow;
    }

    @Override
    public List<WorkOrderFlow> getEnabledFlowsByType(String orderType) {
        return lambdaQuery()
                .eq(WorkOrderFlow::getOrderType, orderType)
                .eq(WorkOrderFlow::getStatus, 1)
                .orderByDesc(WorkOrderFlow::getVersion)
                .list();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderFlow createNewVersion(Long flowId) {
        WorkOrderFlow oldFlow = getById(flowId);
        if (oldFlow == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND);
        }
        Integer maxVersion = lambdaQuery()
                .eq(WorkOrderFlow::getFlowCode, oldFlow.getFlowCode())
                .orderByDesc(WorkOrderFlow::getVersion)
                .last("LIMIT 1")
                .one()
                .getVersion();

        WorkOrderFlow newFlow = new WorkOrderFlow();
        newFlow.setFlowName(oldFlow.getFlowName());
        newFlow.setFlowCode(oldFlow.getFlowCode());
        newFlow.setOrderType(oldFlow.getOrderType());
        newFlow.setFlowConfig(oldFlow.getFlowConfig());
        newFlow.setRemark(oldFlow.getRemark());
        newFlow.setVersion(maxVersion + 1);
        newFlow.setStatus(1);
        save(newFlow);

        oldFlow.setStatus(0);
        updateById(oldFlow);

        return newFlow;
    }
}
