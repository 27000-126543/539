package com.omnichannel.crm.service.channel;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.entity.channel.NluKnowledge;

import java.util.List;

public interface NluKnowledgeService {

    IPage<NluKnowledge> page(PageQuery query, Long categoryId, String title, String auditStatus, Integer enabled);

    NluKnowledge getById(Long id);

    boolean save(NluKnowledge entity);

    boolean update(NluKnowledge entity);

    boolean removeById(Long id);

    boolean audit(Long id, Long auditBy, String auditStatus, String auditRemark);

    List<NluKnowledge> search(String keyword, Integer limit);

    boolean incrementBrowse(Long id);

    boolean feedback(Long id, boolean useful);
}
