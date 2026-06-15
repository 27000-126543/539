package com.omnichannel.crm.vo.workorder;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class WorkOrderCcVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long workOrderId;

    private String orderNo;

    private String orderTitle;

    private Long ccUserId;

    private String ccUserName;

    private String ccReason;

    private Integer isRead;

    private LocalDateTime readTime;

    private LocalDateTime createTime;
}
