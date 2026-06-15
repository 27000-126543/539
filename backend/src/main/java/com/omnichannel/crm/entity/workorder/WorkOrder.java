package com.omnichannel.crm.entity.workorder;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("work_order")
public class WorkOrder extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String orderNo;

    private String title;

    private String category;

    private String type;

    private Integer priority;

    private Integer severity;

    private String description;

    private String attachments;

    private Long customerId;

    private Long contactId;

    private String source;

    private String sourceChannel;

    private Long submitUserId;

    private Long submitDeptId;

    private Long ownerUserId;

    private Long ownerDeptId;

    private LocalDateTime expectedTime;

    private String slaLevel;

    private String status;

    private String stage;

    private String resolution;

    private Integer satisfaction;

    private String satisfactionFeedback;

    private String tags;
}
