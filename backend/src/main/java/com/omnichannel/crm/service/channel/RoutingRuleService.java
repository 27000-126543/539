package com.omnichannel.crm.service.channel;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.dto.channel.RoutingContextDTO;
import com.omnichannel.crm.dto.channel.RoutingDecisionDTO;
import com.omnichannel.crm.entity.channel.RoutingRule;

import java.util.List;

public interface RoutingRuleService {

    IPage<RoutingRule> page(PageQuery query, String ruleType, String ruleName, Integer enabled);

    RoutingRule getById(Long id);

    boolean save(RoutingRule entity);

    boolean update(RoutingRule entity);

    boolean removeById(Long id);

    boolean enable(Long id);

    boolean disable(Long id);

    RoutingDecisionDTO execute(RoutingContextDTO context);

    List<RoutingRule> listEnabled();
}
