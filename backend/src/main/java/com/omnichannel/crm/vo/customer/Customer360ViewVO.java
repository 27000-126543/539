package com.omnichannel.crm.vo.customer;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class Customer360ViewVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private CustomerVO customer;

    private CustomerPortraitVO portrait;

    private List<CustomerTagVO> tags;

    private List<CustomerContactVO> contacts;

    private List<CustomerInteractionVO> recentInteractions;

    private List<CustomerSentimentVO> recentSentiments;

    private Map<String, Object> consumptionStats;

    private Map<String, Object> interactionStats;

    private Map<String, Object> sentimentStats;
}
