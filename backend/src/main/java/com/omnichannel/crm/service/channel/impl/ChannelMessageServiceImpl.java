package com.omnichannel.crm.service.channel.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.entity.channel.ChannelMessage;
import com.omnichannel.crm.entity.channel.ChannelSession;
import com.omnichannel.crm.mapper.channel.ChannelMessageMapper;
import com.omnichannel.crm.mapper.channel.ChannelSessionMapper;
import com.omnichannel.crm.service.channel.ChannelMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChannelMessageServiceImpl implements ChannelMessageService {

    private final ChannelMessageMapper channelMessageMapper;
    private final ChannelSessionMapper channelSessionMapper;

    @Override
    public IPage<ChannelMessage> page(PageQuery query, Long sessionId, String senderType, String messageType, Integer readStatus) {
        LambdaQueryWrapper<ChannelMessage> wrapper = new LambdaQueryWrapper<>();
        if (sessionId != null) {
            wrapper.eq(ChannelMessage::getSessionId, sessionId);
        }
        if (StrUtil.isNotBlank(senderType)) {
            wrapper.eq(ChannelMessage::getSenderType, senderType);
        }
        if (StrUtil.isNotBlank(messageType)) {
            wrapper.eq(ChannelMessage::getMessageType, messageType);
        }
        if (readStatus != null) {
            wrapper.eq(ChannelMessage::getReadStatus, readStatus);
        }
        wrapper.orderByDesc(ChannelMessage::getId);
        return channelMessageMapper.selectPage(query.toPage(), wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChannelMessage sendMessage(ChannelMessage message) {
        message.setReadStatus(0);
        message.setRecallStatus(0);
        message.setCreateTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());
        channelMessageMapper.insert(message);

        if (message.getSessionId() != null) {
            ChannelSession session = new ChannelSession();
            session.setId(message.getSessionId());
            session.setLastMessageId(message.getId());
            session.setLastMessageContent(message.getContent());
            session.setLastMessageTime(LocalDateTime.now());
            if ("VISITOR".equals(message.getSenderType())) {
                session.setUnreadCount(session.getUnreadCount() != null ? session.getUnreadCount() + 1 : 1);
            }
            channelSessionMapper.updateById(session);
        }

        pushWebSocket(message.getSessionId(), message);
        return message;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean recallMessage(Long messageId, Long recallBy) {
        ChannelMessage message = channelMessageMapper.selectById(messageId);
        if (message == null) {
            return false;
        }
        ChannelMessage update = new ChannelMessage();
        update.setId(messageId);
        update.setRecallStatus(1);
        update.setRecallTime(LocalDateTime.now());
        update.setRecallBy(recallBy);
        update.setContent("消息已撤回");
        boolean result = channelMessageMapper.updateById(update) > 0;

        if (result && message.getSessionId() != null) {
            pushWebSocket(message.getSessionId(), update);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markRead(Long sessionId, Long userId, String userType) {
        LambdaQueryWrapper<ChannelMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChannelMessage::getSessionId, sessionId);
        wrapper.eq(ChannelMessage::getReadStatus, 0);
        if ("AGENT".equals(userType)) {
            wrapper.eq(ChannelMessage::getSenderType, "VISITOR");
        } else {
            wrapper.eq(ChannelMessage::getSenderType, "AGENT");
        }
        List<ChannelMessage> messages = channelMessageMapper.selectList(wrapper);
        for (ChannelMessage msg : messages) {
            ChannelMessage update = new ChannelMessage();
            update.setId(msg.getId());
            update.setReadStatus(1);
            update.setReadTime(LocalDateTime.now());
            channelMessageMapper.updateById(update);
        }

        if ("AGENT".equals(userType)) {
            ChannelSession session = new ChannelSession();
            session.setId(sessionId);
            session.setUnreadCount(0);
            channelSessionMapper.updateById(session);
        }
        return true;
    }

    @Override
    public List<ChannelMessage> history(Long sessionId, Integer limit, Long beforeMsgId) {
        if (sessionId == null) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<ChannelMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChannelMessage::getSessionId, sessionId);
        if (beforeMsgId != null) {
            wrapper.lt(ChannelMessage::getId, beforeMsgId);
        }
        wrapper.orderByDesc(ChannelMessage::getId);
        wrapper.last("LIMIT " + (limit != null && limit > 0 ? limit : 50));
        List<ChannelMessage> result = channelMessageMapper.selectList(wrapper);
        Collections.reverse(result);
        return result;
    }

    @Override
    public void pushWebSocket(Long sessionId, ChannelMessage message) {
        log.info("WebSocket推送消息，sessionId: {}, messageId: {}", sessionId, message.getId());
    }
}
