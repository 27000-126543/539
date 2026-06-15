package com.omnichannel.crm.entity.channel;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("agent_recommend")
public class AgentRecommend extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long sessionId;

    private Long messageId;

    private String recommendType;

    private String recommendSource;

    private Long sourceId;

    private String sourceTitle;

    private String recommendContent;

    private Integer matchScore;

    private Integer adoptFlag;

    private java.time.LocalDateTime adoptTime;

    private Integer usefulFlag;

    private String remark;
}
