package com.omnichannel.crm.vo.customer;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CustomerInteractionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long customerId;

    private String customerName;

    private String channel;

    private String channelName;

    private String type;

    private String typeName;

    private String direction;

    private String directionName;

    private String subject;

    private String content;

    private Integer duration;

    private Integer sentiment;

    private String sentimentName;

    private String result;

    private LocalDateTime interactionTime;

    private Long operatorId;

    private String operatorName;

    private String attachment;

    private String remark;

    private LocalDateTime createTime;
}
