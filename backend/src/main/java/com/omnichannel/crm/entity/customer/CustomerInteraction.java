package com.omnichannel.crm.entity.customer;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("crm_customer_interaction")
public class CustomerInteraction extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long customerId;

    private String customerName;

    private String channel;

    private String type;

    private String direction;

    private String subject;

    private String content;

    private Integer duration;

    private Integer sentiment;

    private String result;

    private LocalDateTime interactionTime;

    private Long operatorId;

    private String operatorName;

    private String attachment;

    private String remark;
}
