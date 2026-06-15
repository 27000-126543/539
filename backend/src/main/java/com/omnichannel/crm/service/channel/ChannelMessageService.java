package com.omnichannel.crm.service.channel;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.entity.channel.ChannelMessage;

import java.util.List;

public interface ChannelMessageService {

    IPage<ChannelMessage> page(PageQuery query, Long sessionId, String senderType, String messageType, Integer readStatus);

    ChannelMessage sendMessage(ChannelMessage message);

    boolean recallMessage(Long messageId, Long recallBy);

    boolean markRead(Long sessionId, Long userId, String userType);

    List<ChannelMessage> history(Long sessionId, Integer limit, Long beforeMsgId);

    void pushWebSocket(Long sessionId, ChannelMessage message);
}
