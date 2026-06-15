package com.omnichannel.crm.service.channel.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.omnichannel.crm.dto.channel.NluMatchResult;
import com.omnichannel.crm.entity.channel.AgentRecommend;
import com.omnichannel.crm.entity.channel.ChannelMessage;
import com.omnichannel.crm.entity.channel.ChannelSession;
import com.omnichannel.crm.entity.channel.NluKnowledge;
import com.omnichannel.crm.mapper.channel.AgentRecommendMapper;
import com.omnichannel.crm.mapper.channel.ChannelMessageMapper;
import com.omnichannel.crm.mapper.channel.ChannelSessionMapper;
import com.omnichannel.crm.service.channel.AgentRecommendService;
import com.omnichannel.crm.service.channel.NluKnowledgeService;
import com.omnichannel.crm.service.channel.NluService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgentRecommendServiceImpl implements AgentRecommendService {

    private final AgentRecommendMapper agentRecommendMapper;
    private final NluKnowledgeService nluKnowledgeService;
    private final NluService nluService;
    private final ChannelSessionMapper channelSessionMapper;
    private final ChannelMessageMapper channelMessageMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<AgentRecommend> generate(Long sessionId, String userMessage, Integer limit) {
        if (sessionId == null || StrUtil.isBlank(userMessage)) {
            return Collections.emptyList();
        }

        int maxCount = limit != null && limit > 0 ? limit : 5;
        List<AgentRecommend> recommends = new ArrayList<>();
        Set<String> deduplicate = new HashSet<>();

        ChannelSession session = channelSessionMapper.selectById(sessionId);
        Long skillGroupId = session != null ? session.getSkillGroupId() : null;

        NluMatchResult nluResult = nluService.matchIntent(userMessage, skillGroupId);
        if (nluResult.isMatched() && StrUtil.isNotBlank(nluResult.getReplyContent())) {
            String content = nluResult.getReplyContent();
            if (!deduplicate.contains(content)) {
                deduplicate.add(content);
                AgentRecommend recommend = new AgentRecommend();
                recommend.setSessionId(sessionId);
                recommend.setRecommendType("INTENT");
                recommend.setRecommendSource("INTENT_TEMPLATE");
                recommend.setSourceTitle(nluResult.getIntentName());
                recommend.setRecommendContent(content);
                recommend.setMatchScore((int) (nluResult.getConfidence() * 100));
                recommend.setAdoptFlag(0);
                recommend.setUsefulFlag(0);
                agentRecommendMapper.insert(recommend);
                recommends.add(recommend);
            }
        }

        List<NluKnowledge> knowledges = nluKnowledgeService.search(userMessage, maxCount);
        if (knowledges != null) {
            for (NluKnowledge knowledge : knowledges) {
                String content = knowledge.getAnswer();
                if (StrUtil.isNotBlank(content) && !deduplicate.contains(content)) {
                    deduplicate.add(content);
                    AgentRecommend recommend = new AgentRecommend();
                    recommend.setSessionId(sessionId);
                    recommend.setRecommendType("KNOWLEDGE");
                    recommend.setRecommendSource("KNOWLEDGE_BASE");
                    recommend.setSourceId(knowledge.getId());
                    recommend.setSourceTitle(knowledge.getTitle());
                    recommend.setRecommendContent(content);
                    recommend.setMatchScore(calculateKnowledgeScore(userMessage, knowledge));
                    recommend.setAdoptFlag(0);
                    recommend.setUsefulFlag(0);
                    agentRecommendMapper.insert(recommend);
                    recommends.add(recommend);
                }
                if (recommends.size() >= maxCount) {
                    break;
                }
            }
        }

        if (recommends.size() < maxCount) {
            List<ChannelMessage> historyMessages = findSimilarHistoryMessages(sessionId, userMessage, maxCount - recommends.size());
            if (historyMessages != null) {
                for (ChannelMessage msg : historyMessages) {
                    String content = msg.getContent();
                    if (StrUtil.isNotBlank(content) && !deduplicate.contains(content) && "AGENT".equals(msg.getSenderType())) {
                        deduplicate.add(content);
                        AgentRecommend recommend = new AgentRecommend();
                        recommend.setSessionId(sessionId);
                        recommend.setMessageId(msg.getId());
                        recommend.setRecommendType("HISTORY");
                        recommend.setRecommendSource("HISTORY_MESSAGE");
                        recommend.setSourceTitle("历史相似回复");
                        recommend.setRecommendContent(content);
                        recommend.setMatchScore(60);
                        recommend.setAdoptFlag(0);
                        recommend.setUsefulFlag(0);
                        agentRecommendMapper.insert(recommend);
                        recommends.add(recommend);
                    }
                    if (recommends.size() >= maxCount) {
                        break;
                    }
                }
            }
        }

        recommends.sort((a, b) -> {
            int scoreA = a.getMatchScore() != null ? a.getMatchScore() : 0;
            int scoreB = b.getMatchScore() != null ? b.getMatchScore() : 0;
            return Integer.compare(scoreB, scoreA);
        });

        return recommends;
    }

    @Override
    public AgentRecommend getById(Long id) {
        return agentRecommendMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAdopt(Long id, Long userId) {
        AgentRecommend entity = new AgentRecommend();
        entity.setId(id);
        entity.setAdoptFlag(1);
        entity.setAdoptTime(LocalDateTime.now());
        return agentRecommendMapper.updateById(entity) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean feedback(Long id, Integer usefulFlag) {
        AgentRecommend entity = new AgentRecommend();
        entity.setId(id);
        entity.setUsefulFlag(usefulFlag);
        return agentRecommendMapper.updateById(entity) > 0;
    }

    private int calculateKnowledgeScore(String text, NluKnowledge knowledge) {
        if (StrUtil.isBlank(text) || knowledge == null) {
            return 0;
        }
        int score = 50;
        String normalized = text.toLowerCase();
        if (StrUtil.isNotBlank(knowledge.getTitle()) && knowledge.getTitle().toLowerCase().contains(normalized)) {
            score += 30;
        }
        if (StrUtil.isNotBlank(knowledge.getQuestion()) && knowledge.getQuestion().toLowerCase().contains(normalized)) {
            score += 20;
        }
        if (StrUtil.isNotBlank(knowledge.getKeywords())) {
            String[] keywords = knowledge.getKeywords().split("[,，、;；\\s]+");
            for (String keyword : keywords) {
                if (StrUtil.isNotBlank(keyword) && normalized.contains(keyword.toLowerCase().trim())) {
                    score += 5;
                }
            }
        }
        return Math.min(score, 100);
    }

    private List<ChannelMessage> findSimilarHistoryMessages(Long sessionId, String text, int limit) {
        if (sessionId == null || limit <= 0) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<ChannelMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChannelMessage::getSenderType, "AGENT");
        wrapper.ne(ChannelMessage::getSessionId, sessionId);
        wrapper.orderByDesc(ChannelMessage::getId);
        wrapper.last("LIMIT " + limit * 3);
        return channelMessageMapper.selectList(wrapper);
    }
}
