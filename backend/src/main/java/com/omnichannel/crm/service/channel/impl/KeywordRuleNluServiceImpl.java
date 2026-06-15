package com.omnichannel.crm.service.channel.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.omnichannel.crm.dto.channel.NluMatchResult;
import com.omnichannel.crm.entity.channel.NluIntent;
import com.omnichannel.crm.mapper.channel.NluIntentMapper;
import com.omnichannel.crm.service.channel.NluService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class KeywordRuleNluServiceImpl implements NluService {

    private final NluIntentMapper nluIntentMapper;

    @Override
    public NluMatchResult matchIntent(String text) {
        return matchIntent(text, null);
    }

    @Override
    public NluMatchResult matchIntent(String text, Long skillGroupId) {
        NluMatchResult result = new NluMatchResult();
        result.setMatched(false);

        if (StrUtil.isBlank(text)) {
            return result;
        }

        LambdaQueryWrapper<NluIntent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NluIntent::getEnabled, 1);
        wrapper.orderByDesc(NluIntent::getSortOrder);
        wrapper.orderByDesc(NluIntent::getId);

        List<NluIntent> intents = nluIntentMapper.selectList(wrapper);
        if (CollUtil.isEmpty(intents)) {
            return result;
        }

        String normalizedText = text.trim().toLowerCase();

        NluIntent bestMatch = null;
        double bestScore = 0.0;
        Map<String, Object> bestSlots = new HashMap<>();

        for (NluIntent intent : intents) {
            MatchOutcome outcome = calculateMatchScore(intent, normalizedText);
            double score = outcome.score;
            Map<String, Object> slots = outcome.slots;

            int threshold = intent.getMatchThreshold() != null ? intent.getMatchThreshold() : 50;
            if (score >= threshold && score > bestScore) {
                bestScore = score;
                bestMatch = intent;
                bestSlots = slots;
            }
        }

        if (bestMatch != null) {
            result.setMatched(true);
            result.setIntentCode(bestMatch.getIntentCode());
            result.setIntentName(bestMatch.getIntentName());
            result.setConfidence(bestScore / 100.0);
            result.setSlots(bestSlots);
            result.setReplyTemplate(bestMatch.getReplyTemplate());
            result.setReplyContent(renderTemplate(bestMatch.getReplyTemplate(), bestSlots));
        }

        return result;
    }

    private MatchOutcome calculateMatchScore(NluIntent intent, String text) {
        MatchOutcome outcome = new MatchOutcome();
        outcome.score = 0.0;
        outcome.slots = new HashMap<>();

        String keywords = intent.getKeywords();
        String matchRule = intent.getMatchRule();

        if (StrUtil.isNotBlank(keywords)) {
            String[] keywordArray = keywords.split("[,，、;；\\s]+");
            int totalKeywords = keywordArray.length;
            int matchedCount = 0;

            for (String keyword : keywordArray) {
                String trimmed = keyword.trim().toLowerCase();
                if (StrUtil.isNotBlank(trimmed) && text.contains(trimmed)) {
                    matchedCount++;
                }
            }

            if (totalKeywords > 0) {
                outcome.score = (matchedCount * 1.0 / totalKeywords) * 100;
            }
        }

        if (StrUtil.isNotBlank(matchRule)) {
            try {
                Pattern pattern = Pattern.compile(matchRule, Pattern.CASE_INSENSITIVE);
                Matcher matcher = pattern.matcher(text);
                if (matcher.find()) {
                    outcome.score = Math.max(outcome.score, 95.0);
                    for (int i = 1; i <= matcher.groupCount(); i++) {
                        outcome.slots.put("group" + i, matcher.group(i));
                    }
                }
            } catch (Exception e) {
                log.warn("正则表达式匹配失败，intent: {}, rule: {}, error: {}", 
                        intent.getIntentCode(), matchRule, e.getMessage());
            }
        }

        return outcome;
    }

    private String renderTemplate(String template, Map<String, Object> slots) {
        if (StrUtil.isBlank(template)) {
            return template;
        }
        String result = template;
        if (slots != null) {
            for (Map.Entry<String, Object> entry : slots.entrySet()) {
                String placeholder = "{" + entry.getKey() + "}";
                result = result.replace(placeholder, String.valueOf(entry.getValue() != null ? entry.getValue() : ""));
            }
        }
        return result;
    }

    private static class MatchOutcome {
        double score;
        Map<String, Object> slots;
    }
}
