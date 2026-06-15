package com.omnichannel.crm.service.channel;

import com.omnichannel.crm.entity.channel.AgentRecommend;

import java.util.List;

public interface AgentRecommendService {

    List<AgentRecommend> generate(Long sessionId, String userMessage, Integer limit);

    AgentRecommend getById(Long id);

    boolean markAdopt(Long id, Long userId);

    boolean feedback(Long id, Integer usefulFlag);
}
