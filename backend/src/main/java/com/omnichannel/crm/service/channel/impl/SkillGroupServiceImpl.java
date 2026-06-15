package com.omnichannel.crm.service.channel.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.dto.channel.AgentWorkStatsDTO;
import com.omnichannel.crm.entity.channel.SkillGroup;
import com.omnichannel.crm.entity.channel.SkillGroupUser;
import com.omnichannel.crm.mapper.channel.SkillGroupMapper;
import com.omnichannel.crm.mapper.channel.SkillGroupUserMapper;
import com.omnichannel.crm.service.channel.SkillGroupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SkillGroupServiceImpl implements SkillGroupService {

    private final SkillGroupMapper skillGroupMapper;
    private final SkillGroupUserMapper skillGroupUserMapper;

    @Override
    public IPage<SkillGroup> page(PageQuery query, String groupName, String groupType, Integer enabled) {
        LambdaQueryWrapper<SkillGroup> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(groupName)) {
            wrapper.like(SkillGroup::getGroupName, groupName);
        }
        if (StrUtil.isNotBlank(groupType)) {
            wrapper.eq(SkillGroup::getGroupType, groupType);
        }
        if (enabled != null) {
            wrapper.eq(SkillGroup::getEnabled, enabled);
        }
        wrapper.orderByAsc(SkillGroup::getSortOrder);
        wrapper.orderByDesc(SkillGroup::getId);
        return skillGroupMapper.selectPage(query.toPage(), wrapper);
    }

    @Override
    public SkillGroup getById(Long id) {
        return skillGroupMapper.selectById(id);
    }

    @Override
    public boolean save(SkillGroup entity) {
        if (entity.getEnabled() == null) {
            entity.setEnabled(1);
        }
        if (entity.getSortOrder() == null) {
            entity.setSortOrder(0);
        }
        return skillGroupMapper.insert(entity) > 0;
    }

    @Override
    public boolean update(SkillGroup entity) {
        return skillGroupMapper.updateById(entity) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        LambdaQueryWrapper<SkillGroupUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(SkillGroupUser::getSkillGroupId, id);
        skillGroupUserMapper.delete(userWrapper);
        return skillGroupMapper.deleteById(id) > 0;
    }

    @Override
    public IPage<SkillGroupUser> pageGroupUsers(PageQuery query, Long skillGroupId, String workStatus, String keyword) {
        LambdaQueryWrapper<SkillGroupUser> wrapper = new LambdaQueryWrapper<>();
        if (skillGroupId != null) {
            wrapper.eq(SkillGroupUser::getSkillGroupId, skillGroupId);
        }
        if (StrUtil.isNotBlank(workStatus)) {
            wrapper.eq(SkillGroupUser::getWorkStatus, workStatus);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(SkillGroupUser::getUserName, keyword);
        }
        wrapper.orderByDesc(SkillGroupUser::getId);
        return skillGroupUserMapper.selectPage(query.toPage(), wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addUser(Long skillGroupId, Long userId, String userName, Integer isLeader) {
        LambdaQueryWrapper<SkillGroupUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SkillGroupUser::getSkillGroupId, skillGroupId);
        wrapper.eq(SkillGroupUser::getUserId, userId);
        Long exist = skillGroupUserMapper.selectCount(wrapper);
        if (exist != null && exist > 0) {
            return true;
        }
        SkillGroupUser entity = new SkillGroupUser();
        entity.setSkillGroupId(skillGroupId);
        entity.setUserId(userId);
        entity.setUserName(userName);
        entity.setIsLeader(isLeader != null ? isLeader : 0);
        entity.setWorkStatus("OFFLINE");
        return skillGroupUserMapper.insert(entity) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeUser(Long id) {
        return skillGroupUserMapper.deleteById(id) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUserWorkStatus(Long userId, String workStatus) {
        LambdaQueryWrapper<SkillGroupUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SkillGroupUser::getUserId, userId);
        List<SkillGroupUser> users = skillGroupUserMapper.selectList(wrapper);
        if (users == null || users.isEmpty()) {
            return false;
        }
        for (SkillGroupUser user : users) {
            SkillGroupUser update = new SkillGroupUser();
            update.setId(user.getId());
            update.setWorkStatus(workStatus);
            skillGroupUserMapper.updateById(update);
        }
        return true;
    }

    @Override
    public AgentWorkStatsDTO workStats(Long skillGroupId) {
        AgentWorkStatsDTO stats = new AgentWorkStatsDTO();

        LambdaQueryWrapper<SkillGroupUser> totalWrapper = new LambdaQueryWrapper<>();
        if (skillGroupId != null) {
            totalWrapper.eq(SkillGroupUser::getSkillGroupId, skillGroupId);
        }
        stats.setTotalCount(skillGroupUserMapper.selectCount(totalWrapper));

        String[] statuses = {"ONLINE", "OFFLINE", "BUSY"};
        for (String status : statuses) {
            LambdaQueryWrapper<SkillGroupUser> wrapper = new LambdaQueryWrapper<>();
            if (skillGroupId != null) {
                wrapper.eq(SkillGroupUser::getSkillGroupId, skillGroupId);
            }
            wrapper.eq(SkillGroupUser::getWorkStatus, status);
            Long count = skillGroupUserMapper.selectCount(wrapper);
            switch (status) {
                case "ONLINE":
                    stats.setOnlineCount(count);
                    break;
                case "OFFLINE":
                    stats.setOfflineCount(count);
                    break;
                case "BUSY":
                    stats.setBusyCount(count);
                    break;
            }
        }

        stats.setIdleCount((stats.getOnlineCount() != null ? stats.getOnlineCount() : 0L)
                - (stats.getBusyCount() != null ? stats.getBusyCount() : 0L));
        if (stats.getIdleCount() < 0) {
            stats.setIdleCount(0L);
        }

        return stats;
    }

    @Override
    public List<SkillGroupUser> listGroupUsers(Long skillGroupId) {
        if (skillGroupId == null) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<SkillGroupUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SkillGroupUser::getSkillGroupId, skillGroupId);
        wrapper.orderByDesc(SkillGroupUser::getIsLeader);
        wrapper.orderByAsc(SkillGroupUser::getId);
        return skillGroupUserMapper.selectList(wrapper);
    }

    @Override
    public List<SkillGroupUser> listAvailableAgents(Long skillGroupId) {
        if (skillGroupId == null) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<SkillGroupUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SkillGroupUser::getSkillGroupId, skillGroupId);
        wrapper.eq(SkillGroupUser::getWorkStatus, "ONLINE");
        wrapper.orderByDesc(SkillGroupUser::getIsLeader);
        wrapper.orderByAsc(SkillGroupUser::getId);
        return skillGroupUserMapper.selectList(wrapper);
    }
}
