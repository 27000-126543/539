package com.omnichannel.crm.entity.channel;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("skill_group_user")
public class SkillGroupUser extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long skillGroupId;

    private Long userId;

    private String userName;

    private Integer isLeader;

    private String workStatus;

    private String remark;
}
