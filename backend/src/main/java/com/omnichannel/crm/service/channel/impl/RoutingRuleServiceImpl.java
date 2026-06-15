package com.omnichannel.crm.service.channel.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.dto.channel.RoutingContextDTO;
import com.omnichannel.crm.dto.channel.RoutingDecisionDTO;
import com.omnichannel.crm.entity.channel.RoutingRule;
import com.omnichannel.crm.mapper.channel.RoutingRuleMapper;
import com.omnichannel.crm.service.channel.RoutingRuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoutingRuleServiceImpl implements RoutingRuleService {

    private final RoutingRuleMapper routingRuleMapper;

    @Override
    public IPage<RoutingRule> page(PageQuery query, String ruleType, String ruleName, Integer enabled) {
        LambdaQueryWrapper<RoutingRule> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(ruleType)) {
            wrapper.eq(RoutingRule::getRuleType, ruleType);
        }
        if (StrUtil.isNotBlank(ruleName)) {
            wrapper.like(RoutingRule::getRuleName, ruleName);
        }
        if (enabled != null) {
            wrapper.eq(RoutingRule::getEnabled, enabled);
        }
        wrapper.orderByAsc(RoutingRule::getPriority);
        wrapper.orderByDesc(RoutingRule::getId);
        return routingRuleMapper.selectPage(query.toPage(), wrapper);
    }

    @Override
    public RoutingRule getById(Long id) {
        return routingRuleMapper.selectById(id);
    }

    @Override
    public boolean save(RoutingRule entity) {
        if (entity.getEnabled() == null) {
            entity.setEnabled(1);
        }
        if (entity.getPriority() == null) {
            entity.setPriority(100);
        }
        return routingRuleMapper.insert(entity) > 0;
    }

    @Override
    public boolean update(RoutingRule entity) {
        return routingRuleMapper.updateById(entity) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        return routingRuleMapper.deleteById(id) > 0;
    }

    @Override
    public boolean enable(Long id) {
        RoutingRule entity = new RoutingRule();
        entity.setId(id);
        entity.setEnabled(1);
        return routingRuleMapper.updateById(entity) > 0;
    }

    @Override
    public boolean disable(Long id) {
        RoutingRule entity = new RoutingRule();
        entity.setId(id);
        entity.setEnabled(0);
        return routingRuleMapper.updateById(entity) > 0;
    }

    @Override
    public RoutingDecisionDTO execute(RoutingContextDTO context) {
        RoutingDecisionDTO decision = new RoutingDecisionDTO();
        decision.setMatched(false);
        decision.setMessage("未匹配到路由规则，使用默认分配策略");

        List<RoutingRule> rules = listEnabled();
        if (rules == null || rules.isEmpty()) {
            return decision;
        }

        for (RoutingRule rule : rules) {
            if (matchRule(rule, context)) {
                decision.setMatched(true);
                decision.setRuleId(rule.getId());
                decision.setRuleName(rule.getRuleName());
                decision.setActionType(rule.getActionType());
                decision.setSkillGroupId(rule.getSkillGroupId());
                decision.setAssignUserId(rule.getAssignUserId());
                decision.setMessage("匹配规则: " + rule.getRuleName());
                return decision;
            }
        }

        return decision;
    }

    @Override
    public List<RoutingRule> listEnabled() {
        LambdaQueryWrapper<RoutingRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoutingRule::getEnabled, 1);
        wrapper.orderByAsc(RoutingRule::getPriority);
        wrapper.orderByDesc(RoutingRule::getId);
        return routingRuleMapper.selectList(wrapper);
    }

    private boolean matchRule(RoutingRule rule, RoutingContextDTO context) {
        if (context == null || rule == null) {
            return false;
        }
        String matchCondition = rule.getMatchCondition();
        String conditionValue = rule.getConditionValue();

        if (StrUtil.isBlank(matchCondition) || StrUtil.isBlank(conditionValue)) {
            return true;
        }

        try {
            switch (matchCondition) {
                case "CHANNEL_TYPE":
                    return conditionValue.equals(context.getChannelType());
                case "CHANNEL_ID":
                    return conditionValue.equals(String.valueOf(context.getChannelId()));
                case "VISITOR_PROVINCE":
                    return conditionValue.equals(context.getVisitorProvince());
                case "VISITOR_CITY":
                    return conditionValue.equals(context.getVisitorCity());
                case "INTENT_CODE":
                    return conditionValue.equals(context.getIntentCode());
                case "SKILL_GROUP":
                    return conditionValue.equals(String.valueOf(context.getSkillGroupId()));
                case "PRIORITY_GTE":
                    if (context.getPriority() != null) {
                        return context.getPriority() >= Integer.parseInt(conditionValue);
                    }
                    return false;
                case "PRIORITY_LTE":
                    if (context.getPriority() != null) {
                        return context.getPriority() <= Integer.parseInt(conditionValue);
                    }
                    return false;
                case "TEXT_CONTAINS":
                    if (StrUtil.isNotBlank(context.getText())) {
                        return context.getText().contains(conditionValue);
                    }
                    return false;
                default:
                    return false;
            }
        } catch (Exception e) {
            log.warn("路由规则匹配异常，ruleId: {}, condition: {}", rule.getId(), matchCondition, e);
            return false;
        }
    }
}
