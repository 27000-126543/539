package com.omnichannel.crm.service.marketing;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.entity.marketing.MarketingAbTest;

import java.util.List;
import java.util.Map;

public interface MarketingAbTestService extends IService<MarketingAbTest> {

    Page<MarketingAbTest> pageList(PageQuery pageQuery, Map<String, Object> params);

    MarketingAbTest getDetail(Long id);

    boolean createAbTest(MarketingAbTest abTest);

    boolean updateAbTest(MarketingAbTest abTest);

    boolean deleteAbTest(Long id);

    boolean startAbTest(Long id);

    boolean endAbTest(Long id);

    Map<String, Object> getVariantStats(Long id);

    Map<String, Object> checkSignificance(Long id);

    String drawConclusion(Long id);
}
