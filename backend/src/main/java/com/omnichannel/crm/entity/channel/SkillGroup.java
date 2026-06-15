package com.omnichannel.crm.entity.channel;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("skill_group")
public class SkillGroup extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String groupCode;

    private String groupName;

    private String groupType;

    private Long parentId;

    private Integer sortOrder;

    private Integer enabled;

    private String remark;
}
