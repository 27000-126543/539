package com.omnichannel.crm.dto.customer;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CustomerSentimentQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long customerId;

    private Integer sentimentType;

    private String source;

    private LocalDateTime startTime;

    private LocalDateTime endTime;
}
