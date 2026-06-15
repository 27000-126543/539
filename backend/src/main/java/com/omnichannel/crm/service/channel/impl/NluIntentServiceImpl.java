package com.omnichannel.crm.service.channel.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.dto.channel.NluMatchResult;
import com.omnichannel.crm.entity.channel.NluIntent;
import com.omnichannel.crm.mapper.channel.NluIntentMapper;
import com.omnichannel.crm.service.channel.NluIntentService;
import com.omnichannel.crm.service.channel.NluService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NluIntentServiceImpl implements NluIntentService {

    private final NluIntentMapper nluIntentMapper;
    private final NluService nluService;

    @Override
    public IPage<NluIntent> page(PageQuery query, String category, String intentName, Integer enabled) {
        LambdaQueryWrapper<NluIntent> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(category)) {
            wrapper.eq(NluIntent::getCategory, category);
        }
        if (StrUtil.isNotBlank(intentName)) {
            wrapper.like(NluIntent::getIntentName, intentName);
        }
        if (enabled != null) {
            wrapper.eq(NluIntent::getEnabled, enabled);
        }
        wrapper.orderByDesc(NluIntent::getSortOrder);
        wrapper.orderByDesc(NluIntent::getId);
        return nluIntentMapper.selectPage(query.toPage(), wrapper);
    }

    @Override
    public NluIntent getById(Long id) {
        return nluIntentMapper.selectById(id);
    }

    @Override
    public boolean save(NluIntent entity) {
        if (entity.getEnabled() == null) {
            entity.setEnabled(1);
        }
        if (entity.getSortOrder() == null) {
            entity.setSortOrder(0);
        }
        if (entity.getMatchThreshold() == null) {
            entity.setMatchThreshold(50);
        }
        return nluIntentMapper.insert(entity) > 0;
    }

    @Override
    public boolean update(NluIntent entity) {
        return nluIntentMapper.updateById(entity) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        return nluIntentMapper.deleteById(id) > 0;
    }

    @Override
    public boolean enable(Long id) {
        NluIntent entity = new NluIntent();
        entity.setId(id);
        entity.setEnabled(1);
        return nluIntentMapper.updateById(entity) > 0;
    }

    @Override
    public boolean disable(Long id) {
        NluIntent entity = new NluIntent();
        entity.setId(id);
        entity.setEnabled(0);
        return nluIntentMapper.updateById(entity) > 0;
    }

    @Override
    public NluMatchResult matchByText(String text) {
        return nluService.matchIntent(text);
    }

    @Override
    public List<NluIntent> listEnabled() {
        LambdaQueryWrapper<NluIntent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NluIntent::getEnabled, 1);
        wrapper.orderByDesc(NluIntent::getSortOrder);
        wrapper.orderByDesc(NluIntent::getId);
        return nluIntentMapper.selectList(wrapper);
    }
}
