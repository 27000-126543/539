package com.omnichannel.crm.service.channel;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.dto.channel.AgentWorkStatsDTO;
import com.omnichannel.crm.entity.channel.SkillGroup;
import com.omnichannel.crm.entity.channel.SkillGroupUser;

import java.util.List;

public interface SkillGroupService {

    IPage<SkillGroup> page(PageQuery query, String groupName, String groupType, Integer enabled);

    SkillGroup getById(Long id);

    boolean save(SkillGroup entity);

    boolean update(SkillGroup entity);

    boolean removeById(Long id);

    IPage<SkillGroupUser> pageGroupUsers(PageQuery query, Long skillGroupId, String workStatus, String keyword);

    boolean addUser(Long skillGroupId, Long userId, String userName, Integer isLeader);

    boolean removeUser(Long id);

    boolean updateUserWorkStatus(Long userId, String workStatus);

    AgentWorkStatsDTO workStats(Long skillGroupId);

    List<SkillGroupUser> listGroupUsers(Long skillGroupId);

    List<SkillGroupUser> listAvailableAgents(Long skillGroupId);
}
