package com.omnichannel.crm.service.channel;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.entity.channel.ChannelConfig;

import java.util.List;

public interface ChannelConfigService {

    IPage<ChannelConfig> page(PageQuery query, String channelType, String channelName, Integer enabled);

    ChannelConfig getById(Long id);

    boolean save(ChannelConfig entity);

    boolean update(ChannelConfig entity);

    boolean removeById(Long id);

    boolean enable(Long id);

    boolean disable(Long id);

    List<ChannelConfig> listEnabled();

    List<ChannelConfig> listEnabledByType(String channelType);
}
