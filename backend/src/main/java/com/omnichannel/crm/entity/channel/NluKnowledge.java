package com.omnichannel.crm.entity.channel;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("nlu_knowledge")
public class NluKnowledge extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long categoryId;

    private String title;

    private String question;

    private String answer;

    private String keywords;

    private String tags;

    private String auditStatus;

    private Long auditBy;

    private java.time.LocalDateTime auditTime;

    private String auditRemark;

    private Integer browseCount;

    private Integer usefulCount;

    private Integer uselessCount;

    private Integer enabled;

    private Integer sortOrder;

    private String remark;
}
