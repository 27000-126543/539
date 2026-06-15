package com.omnichannel.crm.service.customer.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.common.exception.BusinessException;
import com.omnichannel.crm.common.result.ResultCode;
import com.omnichannel.crm.entity.customer.Customer;
import com.omnichannel.crm.entity.customer.CustomerPortrait;
import com.omnichannel.crm.mapper.customer.CustomerMapper;
import com.omnichannel.crm.mapper.customer.CustomerPortraitMapper;
import com.omnichannel.crm.service.customer.CustomerPortraitService;
import com.omnichannel.crm.vo.customer.CustomerPortraitVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CustomerPortraitServiceImpl extends ServiceImpl<CustomerPortraitMapper, CustomerPortrait> implements CustomerPortraitService {

    private final CustomerMapper customerMapper;

    @Override
    public CustomerPortraitVO getByCustomerId(Long customerId) {
        Customer customer = customerMapper.selectById(customerId);
        if (customer == null) {
            throw new BusinessException(ResultCode.CUSTOMER_NOT_FOUND);
        }

        CustomerPortrait portrait = lambdaQuery()
                .eq(CustomerPortrait::getCustomerId, customerId)
                .one();

        if (portrait == null) {
            portrait = analyzeAndSave(customer);
        }

        return convertToVO(portrait);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerPortraitVO updatePortrait(CustomerPortrait portrait) {
        if (portrait.getId() != null) {
            updateById(portrait);
        } else {
            save(portrait);
        }
        return convertToVO(portrait);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void analyzePortrait(Long customerId) {
        Customer customer = customerMapper.selectById(customerId);
        if (customer == null) {
            throw new BusinessException(ResultCode.CUSTOMER_NOT_FOUND);
        }
        analyzeAndSave(customer);
    }

    private CustomerPortrait analyzeAndSave(Customer customer) {
        CustomerPortrait portrait = lambdaQuery()
                .eq(CustomerPortrait::getCustomerId, customer.getId())
                .one();

        if (portrait == null) {
            portrait = new CustomerPortrait();
            portrait.setCustomerId(customer.getId());
        }

        int orderCount = customer.getOrderCount() != null ? customer.getOrderCount() : 0;
        BigDecimal totalAmount = customer.getTotalAmount() != null ? customer.getTotalAmount() : BigDecimal.ZERO;

        if (orderCount > 0) {
            portrait.setAvgOrderAmount(totalAmount.divide(BigDecimal.valueOf(orderCount), 2, RoundingMode.HALF_UP));
        } else {
            portrait.setAvgOrderAmount(BigDecimal.ZERO);
        }

        if (customer.getLevel() != null && customer.getLevel() >= 3
                || orderCount >= 10
                || totalAmount.compareTo(new BigDecimal("10000")) >= 0) {
            portrait.setChurnRisk("低");
            portrait.setChurnProbability(new BigDecimal("0.1"));
        } else if (customer.getLastInteractionTime() != null
                && customer.getLastInteractionTime().isBefore(LocalDateTime.now().minusMonths(3))) {
            portrait.setChurnRisk("高");
            portrait.setChurnProbability(new BigDecimal("0.8"));
        } else if (customer.getLastInteractionTime() != null
                && customer.getLastInteractionTime().isBefore(LocalDateTime.now().minusMonths(1))) {
            portrait.setChurnRisk("中");
            portrait.setChurnProbability(new BigDecimal("0.4"));
        } else {
            portrait.setChurnRisk("低");
            portrait.setChurnProbability(new BigDecimal("0.15"));
        }

        BigDecimal customerValue = BigDecimal.ZERO;
        customerValue = customerValue.add(totalAmount.multiply(new BigDecimal("0.5")));
        customerValue = customerValue.add(BigDecimal.valueOf(orderCount * 100).multiply(new BigDecimal("0.3")));
        if (customer.getLevel() != null) {
            customerValue = customerValue.add(BigDecimal.valueOf(customer.getLevel() * 500).multiply(new BigDecimal("0.2")));
        }
        portrait.setCustomerValue(customerValue);

        BigDecimal clv = customerValue.multiply(new BigDecimal("3"));
        portrait.setCustomerLifetimeValue(clv);

        int rfmScore = 0;
        if (customer.getLastOrderTime() != null) {
            long days = java.time.temporal.ChronoUnit.DAYS.between(customer.getLastOrderTime().toLocalDate(), java.time.LocalDate.now());
            if (days <= 30) rfmScore += 5;
            else if (days <= 90) rfmScore += 4;
            else if (days <= 180) rfmScore += 3;
            else if (days <= 365) rfmScore += 2;
            else rfmScore += 1;
        }
        if (orderCount >= 20) rfmScore += 5;
        else if (orderCount >= 10) rfmScore += 4;
        else if (orderCount >= 5) rfmScore += 3;
        else if (orderCount >= 2) rfmScore += 2;
        else if (orderCount >= 1) rfmScore += 1;
        if (totalAmount.compareTo(new BigDecimal("50000")) >= 0) rfmScore += 5;
        else if (totalAmount.compareTo(new BigDecimal("20000")) >= 0) rfmScore += 4;
        else if (totalAmount.compareTo(new BigDecimal("10000")) >= 0) rfmScore += 3;
        else if (totalAmount.compareTo(new BigDecimal("5000")) >= 0) rfmScore += 2;
        else if (totalAmount.compareTo(BigDecimal.ZERO) > 0) rfmScore += 1;
        portrait.setRfmScore(rfmScore);

        if (portrait.getTotalVisitCount() == null) {
            portrait.setTotalVisitCount(0);
        }
        if (portrait.getAvgStayDuration() == null) {
            portrait.setAvgStayDuration(0);
        }
        if (portrait.getAvgOrderInterval() == null) {
            portrait.setAvgOrderInterval(BigDecimal.ZERO);
        }
        if (portrait.getPreferredChannel() == null) {
            portrait.setPreferredChannel("phone");
        }
        if (portrait.getPreferredTime() == null) {
            portrait.setPreferredTime("work");
        }
        if (portrait.getProductInterest() == null) {
            portrait.setProductInterest("");
        }
        if (portrait.getPriceSensitivity() == null) {
            portrait.setPriceSensitivity("medium");
        }

        portrait.setLastAnalysisTime(LocalDateTime.now());

        if (portrait.getId() != null) {
            updateById(portrait);
        } else {
            save(portrait);
        }

        return portrait;
    }

    private CustomerPortraitVO convertToVO(CustomerPortrait portrait) {
        CustomerPortraitVO vo = new CustomerPortraitVO();
        if (portrait != null) {
            BeanUtils.copyProperties(portrait, vo);
        }
        return vo;
    }
}
