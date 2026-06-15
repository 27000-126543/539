package com.omnichannel.crm.service.channel;

import com.omnichannel.crm.dto.channel.NluMatchResult;

public interface NluService {

    NluMatchResult matchIntent(String text);

    NluMatchResult matchIntent(String text, Long skillGroupId);
}
