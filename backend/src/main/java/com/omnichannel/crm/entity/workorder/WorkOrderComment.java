package com.omnichannel.crm.entity.workorder;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("work_order_comment")
public class WorkOrderComment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long workOrderId;

    private String content;

    private String attachments;

    private Long replyToId;

    private Integer isInternal;
}
