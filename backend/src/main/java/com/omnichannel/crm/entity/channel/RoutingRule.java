package com.omnichannel.crm.entity.channel;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("routing_rule")
public class RoutingRule extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String ruleCode;

    private String ruleName;

    private String ruleType;

    private String matchCondition;

    private String conditionValue;

    private String actionType;

    private Long skillGroupId;

    private Long assignUserId;

    private Integer priority;

    private Integer enabled;

    private String remark;
}
