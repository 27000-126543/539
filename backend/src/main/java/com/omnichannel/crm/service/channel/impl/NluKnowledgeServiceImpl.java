package com.omnichannel.crm.service.channel.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.entity.channel.NluKnowledge;
import com.omnichannel.crm.mapper.channel.NluKnowledgeMapper;
import com.omnichannel.crm.service.channel.NluKnowledgeService;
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
public class NluKnowledgeServiceImpl implements NluKnowledgeService {

    private final NluKnowledgeMapper nluKnowledgeMapper;

    @Override
    public IPage<NluKnowledge> page(PageQuery query, Long categoryId, String title, String auditStatus, Integer enabled) {
        LambdaQueryWrapper<NluKnowledge> wrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) {
            wrapper.eq(NluKnowledge::getCategoryId, categoryId);
        }
        if (StrUtil.isNotBlank(title)) {
            wrapper.like(NluKnowledge::getTitle, title);
        }
        if (StrUtil.isNotBlank(auditStatus)) {
            wrapper.eq(NluKnowledge::getAuditStatus, auditStatus);
        }
        if (enabled != null) {
            wrapper.eq(NluKnowledge::getEnabled, enabled);
        }
        wrapper.orderByDesc(NluKnowledge::getSortOrder);
        wrapper.orderByDesc(NluKnowledge::getId);
        return nluKnowledgeMapper.selectPage(query.toPage(), wrapper);
    }

    @Override
    public NluKnowledge getById(Long id) {
        return nluKnowledgeMapper.selectById(id);
    }

    @Override
    public boolean save(NluKnowledge entity) {
        if (entity.getEnabled() == null) {
            entity.setEnabled(1);
        }
        if (entity.getSortOrder() == null) {
            entity.setSortOrder(0);
        }
        if (StrUtil.isBlank(entity.getAuditStatus())) {
            entity.setAuditStatus("PENDING");
        }
        if (entity.getBrowseCount() == null) {
            entity.setBrowseCount(0);
        }
        if (entity.getUsefulCount() == null) {
            entity.setUsefulCount(0);
        }
        if (entity.getUselessCount() == null) {
            entity.setUselessCount(0);
        }
        return nluKnowledgeMapper.insert(entity) > 0;
    }

    @Override
    public boolean update(NluKnowledge entity) {
        return nluKnowledgeMapper.updateById(entity) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        return nluKnowledgeMapper.deleteById(id) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean audit(Long id, Long auditBy, String auditStatus, String auditRemark) {
        NluKnowledge entity = new NluKnowledge();
        entity.setId(id);
        entity.setAuditStatus(auditStatus);
        entity.setAuditBy(auditBy);
        entity.setAuditTime(LocalDateTime.now());
        entity.setAuditRemark(auditRemark);
        return nluKnowledgeMapper.updateById(entity) > 0;
    }

    @Override
    public List<NluKnowledge> search(String keyword, Integer limit) {
        if (StrUtil.isBlank(keyword)) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<NluKnowledge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NluKnowledge::getEnabled, 1);
        wrapper.eq(NluKnowledge::getAuditStatus, "APPROVED");
        wrapper.and(w -> w.like(NluKnowledge::getTitle, keyword)
                .or().like(NluKnowledge::getQuestion, keyword)
                .or().like(NluKnowledge::getKeywords, keyword)
                .or().like(NluKnowledge::getAnswer, keyword)
                .or().like(NluKnowledge::getTags, keyword));
        wrapper.orderByDesc(NluKnowledge::getSortOrder);
        wrapper.orderByDesc(NluKnowledge::getBrowseCount);
        wrapper.last("LIMIT " + (limit != null && limit > 0 ? limit : 20));
        return nluKnowledgeMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean incrementBrowse(Long id) {
        NluKnowledge entity = nluKnowledgeMapper.selectById(id);
        if (entity == null) {
            return false;
        }
        NluKnowledge update = new NluKnowledge();
        update.setId(id);
        update.setBrowseCount((entity.getBrowseCount() != null ? entity.getBrowseCount() : 0) + 1);
        return nluKnowledgeMapper.updateById(update) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean feedback(Long id, boolean useful) {
        NluKnowledge entity = nluKnowledgeMapper.selectById(id);
        if (entity == null) {
            return false;
        }
        NluKnowledge update = new NluKnowledge();
        update.setId(id);
        if (useful) {
            update.setUsefulCount((entity.getUsefulCount() != null ? entity.getUsefulCount() : 0) + 1);
        } else {
            update.setUselessCount((entity.getUselessCount() != null ? entity.getUselessCount() : 0) + 1);
        }
        return nluKnowledgeMapper.updateById(update) > 0;
    }
}
