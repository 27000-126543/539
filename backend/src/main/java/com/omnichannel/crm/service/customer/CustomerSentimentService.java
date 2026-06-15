package com.omnichannel.crm.service.customer;

import com.baomidou.mybatisplus.extension.service.IService;
import com.omnichannel.crm.dto.customer.CustomerSentimentQueryDTO;
import com.omnichannel.crm.entity.customer.CustomerSentiment;
import com.omnichannel.crm.vo.customer.CustomerSentimentVO;

import java.util.List;
import java.util.Map;

public interface CustomerSentimentService extends IService<CustomerSentiment> {

    void saveSentiment(CustomerSentiment sentiment);

    List<CustomerSentimentVO> listByCustomerId(Long customerId);

    List<Map<String, Object>> sentimentTrend(CustomerSentimentQueryDTO dto);

    List<Map<String, Object>> sentimentDistribution(CustomerSentimentQueryDTO dto);
}
