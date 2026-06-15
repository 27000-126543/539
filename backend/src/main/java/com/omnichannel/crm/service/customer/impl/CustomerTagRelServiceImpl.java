package com.omnichannel.crm.service.customer.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.entity.customer.CustomerTag;
import com.omnichannel.crm.entity.customer.CustomerTagRel;
import com.omnichannel.crm.mapper.customer.CustomerTagMapper;
import com.omnichannel.crm.mapper.customer.CustomerTagRelMapper;
import com.omnichannel.crm.service.customer.CustomerTagRelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerTagRelServiceImpl extends ServiceImpl<CustomerTagRelMapper, CustomerTagRel> implements CustomerTagRelService {

    private final CustomerTagMapper customerTagMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindTags(Long customerId, List<Long> tagIds, Integer autoTag) {
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }

        List<Long> existingTagIds = listByCustomerId(customerId).stream()
                .map(CustomerTagRel::getTagId)
                .collect(Collectors.toList());

        List<CustomerTagRel> rels = new ArrayList<>();
        for (Long tagId : tagIds) {
            if (!existingTagIds.contains(tagId)) {
                CustomerTagRel rel = new CustomerTagRel();
                rel.setCustomerId(customerId);
                rel.setTagId(tagId);
                rel.setAutoTag(autoTag != null ? autoTag : 0);

                CustomerTag tag = customerTagMapper.selectById(tagId);
                if (tag != null) {
                    rel.setTagName(tag.getTagName());
                }
                rels.add(rel);
            }
        }

        if (!rels.isEmpty()) {
            saveBatch(rels);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unbindTags(Long customerId, List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        baseMapper.deleteByCustomerIdAndTagIds(customerId, tagIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchBind(List<Long> customerIds, List<Long> tagIds) {
        if (customerIds == null || customerIds.isEmpty() || tagIds == null || tagIds.isEmpty()) {
            return;
        }

        List<CustomerTag> tags = customerTagMapper.selectBatchIds(tagIds);

        for (Long customerId : customerIds) {
            List<Long> existingTagIds = listByCustomerId(customerId).stream()
                    .map(CustomerTagRel::getTagId)
                    .collect(Collectors.toList());

            List<CustomerTagRel> rels = new ArrayList<>();
            for (CustomerTag tag : tags) {
                if (!existingTagIds.contains(tag.getId())) {
                    CustomerTagRel rel = new CustomerTagRel();
                    rel.setCustomerId(customerId);
                    rel.setTagId(tag.getId());
                    rel.setTagName(tag.getTagName());
                    rel.setAutoTag(0);
                    rels.add(rel);
                }
            }

            if (!rels.isEmpty()) {
                saveBatch(rels);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUnbind(List<Long> customerIds, List<Long> tagIds) {
        if (customerIds == null || customerIds.isEmpty() || tagIds == null || tagIds.isEmpty()) {
            return;
        }
        for (Long customerId : customerIds) {
            unbindTags(customerId, tagIds);
        }
    }

    @Override
    public List<CustomerTagRel> listByCustomerId(Long customerId) {
        return lambdaQuery()
                .eq(CustomerTagRel::getCustomerId, customerId)
                .list();
    }

    @Override
    public List<Long> listCustomerIdsByTagIds(List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return new ArrayList<>();
        }
        return baseMapper.selectCustomerIdsByTagIds(tagIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByCustomerId(Long customerId) {
        LambdaQueryWrapper<CustomerTagRel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerTagRel::getCustomerId, customerId);
        remove(wrapper);
    }
}
