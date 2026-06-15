package com.omnichannel.crm.entity.channel;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("nlu_intent")
public class NluIntent extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String intentCode;

    private String intentName;

    private String category;

    private String keywords;

    private String matchRule;

    private Integer matchThreshold;

    private String replyTemplate;

    private String slotConfig;

    private Integer enabled;

    private Integer sortOrder;

    private String remark;
}
