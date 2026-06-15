package com.omnichannel.crm.service.customer.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.common.exception.BusinessException;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.ResultCode;
import com.omnichannel.crm.common.util.SecurityUtil;
import com.omnichannel.crm.dto.customer.CustomerInteractionQueryDTO;
import com.omnichannel.crm.dto.customer.CustomerInteractionSaveDTO;
import com.omnichannel.crm.entity.customer.Customer;
import com.omnichannel.crm.entity.customer.CustomerInteraction;
import com.omnichannel.crm.mapper.customer.CustomerInteractionMapper;
import com.omnichannel.crm.mapper.customer.CustomerMapper;
import com.omnichannel.crm.service.customer.CustomerInteractionService;
import com.omnichannel.crm.vo.customer.CustomerInteractionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerInteractionServiceImpl extends ServiceImpl<CustomerInteractionMapper, CustomerInteraction> implements CustomerInteractionService {

    private final CustomerMapper customerMapper;

    @Override
    public PageResult<CustomerInteractionVO> page(CustomerInteractionQueryDTO dto) {
        LambdaQueryWrapper<CustomerInteraction> wrapper = buildQueryWrapper(dto);
        wrapper.orderByDesc(CustomerInteraction::getInteractionTime);

        IPage<CustomerInteraction> page = page(dto.toPage(), wrapper);
        List<CustomerInteractionVO> records = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(page.getTotal(), page.getSize(), page.getCurrent(), records);
    }

    @Override
    public List<CustomerInteractionVO> listByCustomerId(Long customerId) {
        return lambdaQuery()
                .eq(CustomerInteraction::getCustomerId, customerId)
                .orderByDesc(CustomerInteraction::getInteractionTime)
                .last("LIMIT 50")
                .list()
                .stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public CustomerInteractionVO detail(Long id) {
        CustomerInteraction interaction = getById(id);
        if (interaction == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        return convertToVO(interaction);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CustomerInteractionSaveDTO dto) {
        Customer customer = customerMapper.selectById(dto.getCustomerId());
        if (customer == null) {
            throw new BusinessException(ResultCode.CUSTOMER_NOT_FOUND);
        }

        CustomerInteraction interaction = new CustomerInteraction();
        BeanUtils.copyProperties(dto, interaction);

        if (StrUtil.isBlank(interaction.getCustomerName())) {
            interaction.setCustomerName(customer.getName());
        }
        if (interaction.getInteractionTime() == null) {
            interaction.setInteractionTime(LocalDateTime.now());
        }
        if (interaction.getOperatorId() == null) {
            interaction.setOperatorId(SecurityUtil.getCurrentUserId());
            interaction.setOperatorName(SecurityUtil.getCurrentUsername());
        }

        save(interaction);

        customer.setLastInteractionTime(LocalDateTime.now());
        customerMapper.updateById(customer);

        return interaction.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(CustomerInteractionSaveDTO dto) {
        CustomerInteraction interaction = getById(dto.getId());
        if (interaction == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }

        BeanUtils.copyProperties(dto, interaction);
        updateById(interaction);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        CustomerInteraction interaction = getById(id);
        if (interaction == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        removeById(id);
    }

    @Override
    public List<Map<String, Object>> channelStats(Long customerId, LocalDateTime startTime, LocalDateTime endTime) {
        return baseMapper.selectChannelStats(customerId, startTime, endTime);
    }

    @Override
    public List<Map<String, Object>> timeStats(Long customerId, LocalDateTime startTime, LocalDateTime endTime, String groupBy) {
        if (StrUtil.isBlank(groupBy)) {
            groupBy = "day";
        }
        return baseMapper.selectTimeStats(customerId, startTime, endTime, groupBy);
    }

    private LambdaQueryWrapper<CustomerInteraction> buildQueryWrapper(CustomerInteractionQueryDTO dto) {
        LambdaQueryWrapper<CustomerInteraction> wrapper = new LambdaQueryWrapper<>();
        if (dto.getCustomerId() != null) {
            wrapper.eq(CustomerInteraction::getCustomerId, dto.getCustomerId());
        }
        if (StrUtil.isNotBlank(dto.getChannel())) {
            wrapper.eq(CustomerInteraction::getChannel, dto.getChannel());
        }
        if (StrUtil.isNotBlank(dto.getType())) {
            wrapper.eq(CustomerInteraction::getType, dto.getType());
        }
        if (StrUtil.isNotBlank(dto.getDirection())) {
            wrapper.eq(CustomerInteraction::getDirection, dto.getDirection());
        }
        if (dto.getSentiment() != null) {
            wrapper.eq(CustomerInteraction::getSentiment, dto.getSentiment());
        }
        if (dto.getOperatorId() != null) {
            wrapper.eq(CustomerInteraction::getOperatorId, dto.getOperatorId());
        }
        if (dto.getStartTime() != null) {
            wrapper.ge(CustomerInteraction::getInteractionTime, dto.getStartTime());
        }
        if (dto.getEndTime() != null) {
            wrapper.le(CustomerInteraction::getInteractionTime, dto.getEndTime());
        }
        return wrapper;
    }

    private CustomerInteractionVO convertToVO(CustomerInteraction interaction) {
        CustomerInteractionVO vo = new CustomerInteractionVO();
        BeanUtils.copyProperties(interaction, vo);
        vo.setChannelName(getChannelName(interaction.getChannel()));
        vo.setTypeName(getTypeName(interaction.getType()));
        vo.setDirectionName(getDirectionName(interaction.getDirection()));
        vo.setSentimentName(getSentimentName(interaction.getSentiment()));
        return vo;
    }

    private String getChannelName(String channel) {
        if (StrUtil.isBlank(channel)) return "";
        return switch (channel) {
            case "phone" -> "电话";
            case "wechat" -> "微信";
            case "email" -> "邮件";
            case "sms" -> "短信";
            case "web" -> "网页";
            case "app" -> "APP";
            case "offline" -> "线下";
            case "other" -> "其他";
            default -> channel;
        };
    }

    private String getTypeName(String type) {
        if (StrUtil.isBlank(type)) return "";
        return switch (type) {
            case "consult" -> "咨询";
            case "complaint" -> "投诉";
            case "suggestion" -> "建议";
            case "compliment" -> "表扬";
            case "return_visit" -> "回访";
            case "follow_up" -> "跟进";
            case "other" -> "其他";
            default -> type;
        };
    }

    private String getDirectionName(String direction) {
        if (StrUtil.isBlank(direction)) return "";
        return "inbound".equals(direction) ? "客户发起" : "客服发起";
    }

    private String getSentimentName(Integer sentiment) {
        if (sentiment == null) return "";
        return switch (sentiment) {
            case 1 -> "正面";
            case 0 -> "中性";
            case -1 -> "负面";
            default -> "未知";
        };
    }
}
