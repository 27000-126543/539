package com.omnichannel.crm.vo.customer;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CustomerPortraitVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long customerId;

    private BigDecimal avgOrderAmount;

    private BigDecimal avgOrderInterval;

    private Integer totalVisitCount;

    private Integer avgStayDuration;

    private String preferredChannel;

    private String preferredTime;

    private String productInterest;

    private String priceSensitivity;

    private String churnRisk;

    private BigDecimal churnProbability;

    private BigDecimal customerValue;

    private BigDecimal customerLifetimeValue;

    private Integer rfmScore;

    private String tags;

    private LocalDateTime lastAnalysisTime;
}
