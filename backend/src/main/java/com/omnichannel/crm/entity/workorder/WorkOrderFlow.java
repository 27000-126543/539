package com.omnichannel.crm.entity.workorder;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("work_order_flow")
public class WorkOrderFlow extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String flowName;

    private String flowCode;

    private String orderType;

    private Integer version;

    private Integer status;

    private String flowConfig;

    private String remark;
}
