package com.omnichannel.crm.service.channel;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.dto.channel.SessionStatsDTO;
import com.omnichannel.crm.entity.channel.ChannelSession;

import java.util.List;

public interface ChannelSessionService {

    IPage<ChannelSession> page(PageQuery query, String status, Long channelId, Long skillGroupId, Long agentUserId, String keyword);

    ChannelSession detail(Long id);

    ChannelSession create(ChannelSession entity);

    boolean assignAgent(Long sessionId, Long agentUserId, String agentName);

    boolean accept(Long sessionId, Long agentUserId);

    boolean close(Long sessionId, Long userId, String closeReason);

    boolean transfer(Long sessionId, Long fromAgentId, Long toAgentId, String toAgentName, Long toSkillGroupId);

    IPage<ChannelSession> queueList(PageQuery query, Long skillGroupId);

    IPage<ChannelSession> mySessions(PageQuery query, Long agentUserId, String status);

    SessionStatsDTO realtimeStats();
}
