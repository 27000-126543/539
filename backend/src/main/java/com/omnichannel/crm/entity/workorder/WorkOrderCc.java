package com.omnichannel.crm.entity.workorder;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("work_order_cc")
public class WorkOrderCc extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long workOrderId;

    private Long ccUserId;

    private String ccReason;

    private Integer isRead;

    private LocalDateTime readTime;
}
