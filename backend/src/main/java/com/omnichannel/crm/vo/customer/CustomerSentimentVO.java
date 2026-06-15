package com.omnichannel.crm.vo.customer;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CustomerSentimentVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long customerId;

    private Long interactionId;

    private String source;

    private Integer sentimentType;

    private String sentimentTypeName;

    private BigDecimal confidence;

    private BigDecimal score;

    private String keywords;

    private String analysisResult;

    private LocalDateTime recordTime;
}
