package com.omnichannel.crm.service.customer.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.common.exception.BusinessException;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.ResultCode;
import com.omnichannel.crm.dto.customer.CustomerTagQueryDTO;
import com.omnichannel.crm.dto.customer.CustomerTagSaveDTO;
import com.omnichannel.crm.entity.customer.Customer;
import com.omnichannel.crm.entity.customer.CustomerTag;
import com.omnichannel.crm.entity.customer.CustomerTagRel;
import com.omnichannel.crm.mapper.customer.CustomerTagMapper;
import com.omnichannel.crm.service.customer.CustomerTagRelService;
import com.omnichannel.crm.service.customer.CustomerTagService;
import com.omnichannel.crm.vo.customer.CustomerTagVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerTagServiceImpl extends ServiceImpl<CustomerTagMapper, CustomerTag> implements CustomerTagService {

    private final CustomerTagRelService customerTagRelService;

    @Override
    public PageResult<CustomerTagVO> page(CustomerTagQueryDTO dto) {
        LambdaQueryWrapper<CustomerTag> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(dto.getTagName())) {
            wrapper.like(CustomerTag::getTagName, dto.getTagName());
        }
        if (StrUtil.isNotBlank(dto.getTagCode())) {
            wrapper.like(CustomerTag::getTagCode, dto.getTagCode());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(CustomerTag::getStatus, dto.getStatus());
        }
        if (dto.getType() != null) {
            wrapper.eq(CustomerTag::getType, dto.getType());
        }
        if (StrUtil.isNotBlank(dto.getCategory())) {
            wrapper.eq(CustomerTag::getCategory, dto.getCategory());
        }
        wrapper.orderByAsc(CustomerTag::getSort);

        IPage<CustomerTag> page = page(dto.toPage(), wrapper);
        List<CustomerTagVO> records = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(page.getTotal(), page.getSize(), page.getCurrent(), records);
    }

    @Override
    public List<CustomerTagVO> listAll() {
        return lambdaQuery()
                .eq(CustomerTag::getStatus, 1)
                .orderByAsc(CustomerTag::getSort)
                .list()
                .stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CustomerTagVO> listByCustomerId(Long customerId) {
        return baseMapper.selectTagsByCustomerId(customerId).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public CustomerTagVO detail(Long id) {
        CustomerTag tag = getById(id);
        if (tag == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        return convertToVO(tag);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CustomerTagSaveDTO dto) {
        if (StrUtil.isNotBlank(dto.getTagCode())) {
            Long count = lambdaQuery().eq(CustomerTag::getTagCode, dto.getTagCode()).count();
            if (count > 0) {
                throw new BusinessException(ResultCode.DATA_ALREADY_EXIST);
            }
        }

        CustomerTag tag = new CustomerTag();
        BeanUtils.copyProperties(dto, tag);
        if (tag.getStatus() == null) {
            tag.setStatus(1);
        }
        if (tag.getSort() == null) {
            tag.setSort(0);
        }
        save(tag);
        return tag.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(CustomerTagSaveDTO dto) {
        CustomerTag tag = getById(dto.getId());
        if (tag == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }

        if (StrUtil.isNotBlank(dto.getTagCode()) && !dto.getTagCode().equals(tag.getTagCode())) {
            Long count = lambdaQuery()
                    .eq(CustomerTag::getTagCode, dto.getTagCode())
                    .ne(CustomerTag::getId, dto.getId())
                    .count();
            if (count > 0) {
                throw new BusinessException(ResultCode.DATA_ALREADY_EXIST);
            }
        }

        BeanUtils.copyProperties(dto, tag);
        updateById(tag);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        CustomerTag tag = getById(id);
        if (tag == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enable(Long id) {
        CustomerTag tag = getById(id);
        if (tag == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        tag.setStatus(1);
        updateById(tag);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disable(Long id) {
        CustomerTag tag = getById(id);
        if (tag == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        tag.setStatus(0);
        updateById(tag);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void evaluateAutoTags(Customer customer) {
        List<CustomerTag> autoTags = baseMapper.selectAutoTags();
        if (autoTags.isEmpty()) {
            return;
        }

        List<Long> autoTagIds = new ArrayList<>();

        for (CustomerTag tag : autoTags) {
            if (StrUtil.isBlank(tag.getRuleExpression())) {
                continue;
            }
            if (evaluateRule(tag.getRuleExpression(), customer)) {
                autoTagIds.add(tag.getId());
            }
        }

        customerTagRelService.deleteByCustomerId(customer.getId());
        if (!autoTagIds.isEmpty()) {
            List<CustomerTagRel> rels = autoTagIds.stream()
                    .map(tagId -> {
                        CustomerTagRel rel = new CustomerTagRel();
                        rel.setCustomerId(customer.getId());
                        rel.setTagId(tagId);
                        rel.setAutoTag(1);
                        CustomerTag tag = autoTags.stream()
                                .filter(t -> t.getId().equals(tagId))
                                .findFirst().orElse(null);
                        if (tag != null) {
                            rel.setTagName(tag.getTagName());
                        }
                        return rel;
                    })
                    .collect(Collectors.toList());
            customerTagRelService.saveBatch(rels);
        }
    }

    private boolean evaluateRule(String rule, Customer customer) {
        try {
            String expression = rule;
            if (rule.contains("level")) {
                if (customer.getLevel() != null) {
                    expression = expression.replace("level", customer.getLevel().toString());
                }
            }
            if (rule.contains("orderCount")) {
                if (customer.getOrderCount() != null) {
                    expression = expression.replace("orderCount", customer.getOrderCount().toString());
                }
            }
            if (rule.contains("totalAmount")) {
                if (customer.getTotalAmount() != null) {
                    expression = expression.replace("totalAmount", customer.getTotalAmount().toString());
                }
            }

            return evaluateSimpleExpression(expression);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean evaluateSimpleExpression(String expression) {
        try {
            expression = expression.replaceAll("\\s+", "");
            if (expression.contains(">=")) {
                String[] parts = expression.split(">=");
                return new BigDecimal(parts[0]).compareTo(new BigDecimal(parts[1])) >= 0;
            }
            if (expression.contains("<=")) {
                String[] parts = expression.split("<=");
                return new BigDecimal(parts[0]).compareTo(new BigDecimal(parts[1])) <= 0;
            }
            if (expression.contains(">")) {
                String[] parts = expression.split(">");
                return new BigDecimal(parts[0]).compareTo(new BigDecimal(parts[1])) > 0;
            }
            if (expression.contains("<")) {
                String[] parts = expression.split("<");
                return new BigDecimal(parts[0]).compareTo(new BigDecimal(parts[1])) < 0;
            }
            if (expression.contains("==")) {
                String[] parts = expression.split("==");
                return parts[0].equals(parts[1]);
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    private CustomerTagVO convertToVO(CustomerTag tag) {
        CustomerTagVO vo = new CustomerTagVO();
        BeanUtils.copyProperties(tag, vo);
        vo.setTypeName(getTypeName(tag.getType()));
        return vo;
    }

    private String getTypeName(Integer type) {
        if (type == null) return "";
        return switch (type) {
            case 1 -> "手动标签";
            case 2 -> "自动标签";
            default -> "未知";
        };
    }
}
