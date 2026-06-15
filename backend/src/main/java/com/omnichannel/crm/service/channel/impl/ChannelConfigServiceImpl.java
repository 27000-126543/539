package com.omnichannel.crm.service.channel.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.entity.channel.ChannelConfig;
import com.omnichannel.crm.mapper.channel.ChannelConfigMapper;
import com.omnichannel.crm.service.channel.ChannelConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChannelConfigServiceImpl implements ChannelConfigService {

    private final ChannelConfigMapper channelConfigMapper;

    @Override
    public IPage<ChannelConfig> page(PageQuery query, String channelType, String channelName, Integer enabled) {
        LambdaQueryWrapper<ChannelConfig> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(channelType)) {
            wrapper.eq(ChannelConfig::getChannelType, channelType);
        }
        if (StrUtil.isNotBlank(channelName)) {
            wrapper.like(ChannelConfig::getChannelName, channelName);
        }
        if (enabled != null) {
            wrapper.eq(ChannelConfig::getEnabled, enabled);
        }
        wrapper.orderByDesc(ChannelConfig::getId);
        return channelConfigMapper.selectPage(query.toPage(), wrapper);
    }

    @Override
    public ChannelConfig getById(Long id) {
        return channelConfigMapper.selectById(id);
    }

    @Override
    public boolean save(ChannelConfig entity) {
        if (entity.getEnabled() == null) {
            entity.setEnabled(1);
        }
        return channelConfigMapper.insert(entity) > 0;
    }

    @Override
    public boolean update(ChannelConfig entity) {
        return channelConfigMapper.updateById(entity) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        return channelConfigMapper.deleteById(id) > 0;
    }

    @Override
    public boolean enable(Long id) {
        ChannelConfig entity = new ChannelConfig();
        entity.setId(id);
        entity.setEnabled(1);
        return channelConfigMapper.updateById(entity) > 0;
    }

    @Override
    public boolean disable(Long id) {
        ChannelConfig entity = new ChannelConfig();
        entity.setId(id);
        entity.setEnabled(0);
        return channelConfigMapper.updateById(entity) > 0;
    }

    @Override
    public List<ChannelConfig> listEnabled() {
        LambdaQueryWrapper<ChannelConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChannelConfig::getEnabled, 1);
        wrapper.orderByDesc(ChannelConfig::getId);
        return channelConfigMapper.selectList(wrapper);
    }

    @Override
    public List<ChannelConfig> listEnabledByType(String channelType) {
        LambdaQueryWrapper<ChannelConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChannelConfig::getEnabled, 1);
        if (StrUtil.isNotBlank(channelType)) {
            wrapper.eq(ChannelConfig::getChannelType, channelType);
        }
        wrapper.orderByDesc(ChannelConfig::getId);
        return channelConfigMapper.selectList(wrapper);
    }
}
