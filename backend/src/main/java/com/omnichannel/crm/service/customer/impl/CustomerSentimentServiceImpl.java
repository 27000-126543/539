package com.omnichannel.crm.service.customer.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.dto.customer.CustomerSentimentQueryDTO;
import com.omnichannel.crm.entity.customer.CustomerSentiment;
import com.omnichannel.crm.mapper.customer.CustomerSentimentMapper;
import com.omnichannel.crm.service.customer.CustomerSentimentService;
import com.omnichannel.crm.vo.customer.CustomerSentimentVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CustomerSentimentServiceImpl extends ServiceImpl<CustomerSentimentMapper, CustomerSentiment> implements CustomerSentimentService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveSentiment(CustomerSentiment sentiment) {
        if (sentiment.getRecordTime() == null) {
            sentiment.setRecordTime(LocalDateTime.now());
        }
        save(sentiment);
    }

    @Override
    public List<CustomerSentimentVO> listByCustomerId(Long customerId) {
        return lambdaQuery()
                .eq(CustomerSentiment::getCustomerId, customerId)
                .orderByDesc(CustomerSentiment::getRecordTime)
                .last("LIMIT 20")
                .list()
                .stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> sentimentTrend(CustomerSentimentQueryDTO dto) {
        LocalDateTime startTime = dto.getStartTime();
        LocalDateTime endTime = dto.getEndTime();
        if (endTime == null) {
            endTime = LocalDateTime.now();
        }
        if (startTime == null) {
            startTime = endTime.minusMonths(1);
        }
        return baseMapper.selectSentimentTrend(dto.getCustomerId(), startTime, endTime);
    }

    @Override
    public List<Map<String, Object>> sentimentDistribution(CustomerSentimentQueryDTO dto) {
        LocalDateTime startTime = dto.getStartTime();
        LocalDateTime endTime = dto.getEndTime();
        if (endTime == null) {
            endTime = LocalDateTime.now();
        }
        if (startTime == null) {
            startTime = endTime.minusMonths(3);
        }
        return baseMapper.selectSentimentDistribution(dto.getCustomerId(), startTime, endTime);
    }

    private CustomerSentimentVO convertToVO(CustomerSentiment sentiment) {
        CustomerSentimentVO vo = new CustomerSentimentVO();
        BeanUtils.copyProperties(sentiment, vo);
        vo.setSentimentTypeName(getSentimentTypeName(sentiment.getSentimentType()));
        return vo;
    }

    private String getSentimentTypeName(Integer type) {
        if (type == null) return "";
        return switch (type) {
            case 1 -> "正面";
            case 0 -> "中性";
            case -1 -> "负面";
            default -> "未知";
        };
    }
}
