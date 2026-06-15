package com.omnichannel.crm.service.channel;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.dto.channel.NluMatchResult;
import com.omnichannel.crm.entity.channel.NluIntent;

import java.util.List;

public interface NluIntentService {

    IPage<NluIntent> page(PageQuery query, String category, String intentName, Integer enabled);

    NluIntent getById(Long id);

    boolean save(NluIntent entity);

    boolean update(NluIntent entity);

    boolean removeById(Long id);

    boolean enable(Long id);

    boolean disable(Long id);

    NluMatchResult matchByText(String text);

    List<NluIntent> listEnabled();
}
