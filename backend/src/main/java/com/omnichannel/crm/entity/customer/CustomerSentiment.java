package com.omnichannel.crm.entity.customer;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("crm_customer_sentiment")
public class CustomerSentiment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long customerId;

    private Long interactionId;

    private String source;

    private Integer sentimentType;

    private BigDecimal confidence;

    private BigDecimal score;

    private String keywords;

    private String analysisResult;

    private LocalDateTime recordTime;
}
