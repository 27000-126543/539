package com.omnichannel.crm.dto.customer;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CustomerInteractionSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotNull(message = "客户ID不能为空")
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
