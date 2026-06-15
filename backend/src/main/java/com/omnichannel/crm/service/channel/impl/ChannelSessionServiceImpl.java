package com.omnichannel.crm.service.channel.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.dto.channel.SessionStatsDTO;
import com.omnichannel.crm.entity.channel.ChannelSession;
import com.omnichannel.crm.entity.channel.SkillGroupUser;
import com.omnichannel.crm.mapper.channel.ChannelSessionMapper;
import com.omnichannel.crm.mapper.channel.SkillGroupUserMapper;
import com.omnichannel.crm.service.channel.ChannelSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChannelSessionServiceImpl implements ChannelSessionService {

    private final ChannelSessionMapper channelSessionMapper;
    private final SkillGroupUserMapper skillGroupUserMapper;

    @Override
    public IPage<ChannelSession> page(PageQuery query, String status, Long channelId, Long skillGroupId, Long agentUserId, String keyword) {
        LambdaQueryWrapper<ChannelSession> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(ChannelSession::getStatus, status);
        }
        if (channelId != null) {
            wrapper.eq(ChannelSession::getChannelId, channelId);
        }
        if (skillGroupId != null) {
            wrapper.eq(ChannelSession::getSkillGroupId, skillGroupId);
        }
        if (agentUserId != null) {
            wrapper.eq(ChannelSession::getAgentUserId, agentUserId);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(ChannelSession::getVisitorName, keyword)
                    .or().like(ChannelSession::getSessionNo, keyword)
                    .or().like(ChannelSession::getLastMessageContent, keyword));
        }
        wrapper.orderByDesc(ChannelSession::getLastMessageTime);
        wrapper.orderByDesc(ChannelSession::getId);
        return channelSessionMapper.selectPage(query.toPage(), wrapper);
    }

    @Override
    public ChannelSession detail(Long id) {
        return channelSessionMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChannelSession create(ChannelSession entity) {
        entity.setSessionNo("S" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
        if (StrUtil.isBlank(entity.getStatus())) {
            entity.setStatus("QUEUEING");
        }
        if (entity.getPriority() == null) {
            entity.setPriority(5);
        }
        entity.setUnreadCount(0);
        entity.setCreateTime(LocalDateTime.now());
        entity.setUpdateTime(LocalDateTime.now());
        channelSessionMapper.insert(entity);
        updateQueuePosition(entity.getSkillGroupId());
        return entity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignAgent(Long sessionId, Long agentUserId, String agentName) {
        ChannelSession entity = new ChannelSession();
        entity.setId(sessionId);
        entity.setAgentUserId(agentUserId);
        entity.setAgentName(agentName);
        entity.setAssignTime(LocalDateTime.now());
        entity.setStatus("ASSIGNED");
        boolean result = channelSessionMapper.updateById(entity) > 0;
        ChannelSession session = channelSessionMapper.selectById(sessionId);
        if (session != null) {
            updateQueuePosition(session.getSkillGroupId());
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean accept(Long sessionId, Long agentUserId) {
        ChannelSession entity = new ChannelSession();
        entity.setId(sessionId);
        entity.setAcceptTime(LocalDateTime.now());
        entity.setStatus("PROCESSING");
        boolean result = channelSessionMapper.updateById(entity) > 0;
        ChannelSession session = channelSessionMapper.selectById(sessionId);
        if (session != null && session.getSkillGroupId() != null) {
            updateQueuePosition(session.getSkillGroupId());
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean close(Long sessionId, Long userId, String closeReason) {
        ChannelSession entity = new ChannelSession();
        entity.setId(sessionId);
        entity.setCloseTime(LocalDateTime.now());
        entity.setCloseReason(closeReason);
        entity.setStatus("CLOSED");
        return channelSessionMapper.updateById(entity) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean transfer(Long sessionId, Long fromAgentId, Long toAgentId, String toAgentName, Long toSkillGroupId) {
        ChannelSession entity = channelSessionMapper.selectById(sessionId);
        if (entity == null) {
            return false;
        }
        ChannelSession update = new ChannelSession();
        update.setId(sessionId);
        update.setAgentUserId(toAgentId);
        update.setAgentName(toAgentName);
        if (toSkillGroupId != null) {
            update.setSkillGroupId(toSkillGroupId);
        }
        update.setAssignTime(LocalDateTime.now());
        update.setAcceptTime(null);
        update.setStatus("ASSIGNED");
        boolean result = channelSessionMapper.updateById(update) > 0;
        if (toSkillGroupId != null) {
            updateQueuePosition(toSkillGroupId);
        }
        if (entity.getSkillGroupId() != null && !entity.getSkillGroupId().equals(toSkillGroupId)) {
            updateQueuePosition(entity.getSkillGroupId());
        }
        return result;
    }

    @Override
    public IPage<ChannelSession> queueList(PageQuery query, Long skillGroupId) {
        LambdaQueryWrapper<ChannelSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChannelSession::getStatus, "QUEUEING");
        if (skillGroupId != null) {
            wrapper.eq(ChannelSession::getSkillGroupId, skillGroupId);
        }
        wrapper.orderByAsc(ChannelSession::getPriority);
        wrapper.orderByAsc(ChannelSession::getCreateTime);
        return channelSessionMapper.selectPage(query.toPage(), wrapper);
    }

    @Override
    public IPage<ChannelSession> mySessions(PageQuery query, Long agentUserId, String status) {
        LambdaQueryWrapper<ChannelSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChannelSession::getAgentUserId, agentUserId);
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(ChannelSession::getStatus, status);
        }
        wrapper.orderByDesc(ChannelSession::getLastMessageTime);
        wrapper.orderByDesc(ChannelSession::getId);
        return channelSessionMapper.selectPage(query.toPage(), wrapper);
    }

    @Override
    public SessionStatsDTO realtimeStats() {
        SessionStatsDTO stats = new SessionStatsDTO();

        LambdaQueryWrapper<SkillGroupUser> agentWrapper = new LambdaQueryWrapper<>();
        agentWrapper.eq(SkillGroupUser::getWorkStatus, "ONLINE");
        stats.setOnlineAgentCount(skillGroupUserMapper.selectCount(agentWrapper));

        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        LambdaQueryWrapper<ChannelSession> queueWrapper = new LambdaQueryWrapper<>();
        queueWrapper.eq(ChannelSession::getStatus, "QUEUEING");
        stats.setQueueingCount(channelSessionMapper.selectCount(queueWrapper));

        LambdaQueryWrapper<ChannelSession> processingWrapper = new LambdaQueryWrapper<>();
        processingWrapper.eq(ChannelSession::getStatus, "PROCESSING");
        processingWrapper.or().eq(ChannelSession::getStatus, "ASSIGNED");
        stats.setProcessingCount(channelSessionMapper.selectCount(processingWrapper));

        LambdaQueryWrapper<ChannelSession> totalWrapper = new LambdaQueryWrapper<>();
        totalWrapper.ge(ChannelSession::getCreateTime, todayStart);
        totalWrapper.le(ChannelSession::getCreateTime, todayEnd);
        stats.setTotalToday(channelSessionMapper.selectCount(totalWrapper));

        LambdaQueryWrapper<ChannelSession> closedWrapper = new LambdaQueryWrapper<>();
        closedWrapper.eq(ChannelSession::getStatus, "CLOSED");
        closedWrapper.ge(ChannelSession::getCloseTime, todayStart);
        closedWrapper.le(ChannelSession::getCloseTime, todayEnd);
        stats.setClosedToday(channelSessionMapper.selectCount(closedWrapper));

        return stats;
    }

    private void updateQueuePosition(Long skillGroupId) {
        LambdaQueryWrapper<ChannelSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChannelSession::getStatus, "QUEUEING");
        if (skillGroupId != null) {
            wrapper.eq(ChannelSession::getSkillGroupId, skillGroupId);
        }
        wrapper.orderByAsc(ChannelSession::getPriority);
        wrapper.orderByAsc(ChannelSession::getCreateTime);
        List<ChannelSession> sessions = channelSessionMapper.selectList(wrapper);
        int position = 1;
        for (ChannelSession session : sessions) {
            ChannelSession update = new ChannelSession();
            update.setId(session.getId());
            update.setQueuePosition(position++);
            channelSessionMapper.updateById(update);
        }
    }
}
