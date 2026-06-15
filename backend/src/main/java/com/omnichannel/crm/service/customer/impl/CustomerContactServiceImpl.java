package com.omnichannel.crm.service.customer.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.common.exception.BusinessException;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.ResultCode;
import com.omnichannel.crm.dto.customer.CustomerContactQueryDTO;
import com.omnichannel.crm.dto.customer.CustomerContactSaveDTO;
import com.omnichannel.crm.entity.customer.CustomerContact;
import com.omnichannel.crm.mapper.customer.CustomerContactMapper;
import com.omnichannel.crm.service.customer.CustomerContactService;
import com.omnichannel.crm.vo.customer.CustomerContactVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerContactServiceImpl extends ServiceImpl<CustomerContactMapper, CustomerContact> implements CustomerContactService {

    @Override
    public PageResult<CustomerContactVO> page(CustomerContactQueryDTO dto) {
        LambdaQueryWrapper<CustomerContact> wrapper = new LambdaQueryWrapper<>();
        if (dto.getCustomerId() != null) {
            wrapper.eq(CustomerContact::getCustomerId, dto.getCustomerId());
        }
        if (StrUtil.isNotBlank(dto.getName())) {
            wrapper.like(CustomerContact::getName, dto.getName());
        }
        if (StrUtil.isNotBlank(dto.getMobile())) {
            wrapper.like(CustomerContact::getMobile, dto.getMobile());
        }
        wrapper.orderByDesc(CustomerContact::getIsPrimary);
        wrapper.orderByAsc(CustomerContact::getSort);

        IPage<CustomerContact> page = page(dto.toPage(), wrapper);
        List<CustomerContactVO> records = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(page.getTotal(), page.getSize(), page.getCurrent(), records);
    }

    @Override
    public List<CustomerContactVO> listByCustomerId(Long customerId) {
        return lambdaQuery()
                .eq(CustomerContact::getCustomerId, customerId)
                .orderByDesc(CustomerContact::getIsPrimary)
                .orderByAsc(CustomerContact::getSort)
                .list()
                .stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public CustomerContactVO detail(Long id) {
        CustomerContact contact = getById(id);
        if (contact == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        return convertToVO(contact);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CustomerContactSaveDTO dto) {
        CustomerContact contact = new CustomerContact();
        BeanUtils.copyProperties(dto, contact);
        if (contact.getIsPrimary() == null) {
            contact.setIsPrimary(0);
        }
        if (contact.getSort() == null) {
            contact.setSort(0);
        }

        if (contact.getIsPrimary() == 1) {
            clearPrimary(dto.getCustomerId(), null);
        }

        save(contact);
        return contact.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(CustomerContactSaveDTO dto) {
        CustomerContact contact = getById(dto.getId());
        if (contact == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }

        if (dto.getIsPrimary() != null && dto.getIsPrimary() == 1) {
            clearPrimary(dto.getCustomerId(), dto.getId());
        }

        BeanUtils.copyProperties(dto, contact);
        updateById(contact);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        CustomerContact contact = getById(id);
        if (contact == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setPrimary(Long id) {
        CustomerContact contact = getById(id);
        if (contact == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        clearPrimary(contact.getCustomerId(), id);
        contact.setIsPrimary(1);
        updateById(contact);
    }

    private void clearPrimary(Long customerId, Long excludeId) {
        LambdaQueryWrapper<CustomerContact> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerContact::getCustomerId, customerId)
                .eq(CustomerContact::getIsPrimary, 1);
        if (excludeId != null) {
            wrapper.ne(CustomerContact::getId, excludeId);
        }
        List<CustomerContact> list = list(wrapper);
        if (!list.isEmpty()) {
            list.forEach(c -> c.setIsPrimary(0));
            updateBatchById(list);
        }
    }

    private CustomerContactVO convertToVO(CustomerContact contact) {
        CustomerContactVO vo = new CustomerContactVO();
        BeanUtils.copyProperties(contact, vo);
        return vo;
    }
}
