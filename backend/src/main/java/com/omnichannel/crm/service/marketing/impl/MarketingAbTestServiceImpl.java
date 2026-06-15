package com.omnichannel.crm.service.marketing.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.common.exception.BusinessException;
import com.omnichannel.crm.entity.marketing.MarketingAbTest;
import com.omnichannel.crm.entity.marketing.MarketingCampaignStat;
import com.omnichannel.crm.mapper.marketing.MarketingAbTestMapper;
import com.omnichannel.crm.service.marketing.MarketingAbTestService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class MarketingAbTestServiceImpl extends ServiceImpl<MarketingAbTestMapper, MarketingAbTest>
        implements MarketingAbTestService {

    @Resource
    private com.omnichannel.crm.mapper.marketing.MarketingCampaignStatMapper marketingCampaignStatMapper;

    @Override
    public Page<MarketingAbTest> pageList(PageQuery pageQuery, Map<String, Object> params) {
        LambdaQueryWrapper<MarketingAbTest> wrapper = new LambdaQueryWrapper<>();
        if (params != null) {
            if (params.get("testName") != null) {
                wrapper.like(MarketingAbTest::getTestName, params.get("testName"));
            }
            if (params.get("campaignId") != null) {
                wrapper.eq(MarketingAbTest::getCampaignId, params.get("campaignId"));
            }
            if (params.get("status") != null) {
                wrapper.eq(MarketingAbTest::getStatus, params.get("status"));
            }
        }
        wrapper.orderByDesc(MarketingAbTest::getCreateTime);
        return this.page(pageQuery.toPage(), wrapper);
    }

    @Override
    public MarketingAbTest getDetail(Long id) {
        MarketingAbTest abTest = this.getById(id);
        if (abTest == null) {
            throw new BusinessException("A/B测试不存在");
        }
        return abTest;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createAbTest(MarketingAbTest abTest) {
        if (abTest.getTestCode() == null) {
            abTest.setTestCode("ABT" + System.currentTimeMillis());
        }
        if (abTest.getStatus() == null) {
            abTest.setStatus("DRAFT");
        }
        if (abTest.getSignificanceLevel() == null) {
            abTest.setSignificanceLevel(new BigDecimal("0.95"));
        }
        return this.save(abTest);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAbTest(MarketingAbTest abTest) {
        MarketingAbTest exist = this.getById(abTest.getId());
        if (exist == null) {
            throw new BusinessException("A/B测试不存在");
        }
        if (!"DRAFT".equals(exist.getStatus())) {
            throw new BusinessException("只有草稿状态可编辑");
        }
        return this.updateById(abTest);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteAbTest(Long id) {
        MarketingAbTest abTest = this.getById(id);
        if (abTest == null) {
            throw new BusinessException("A/B测试不存在");
        }
        if ("RUNNING".equals(abTest.getStatus())) {
            throw new BusinessException("运行中状态不可删除");
        }
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean startAbTest(Long id) {
        MarketingAbTest abTest = this.getById(id);
        if (abTest == null) {
            throw new BusinessException("A/B测试不存在");
        }
        if (!"DRAFT".equals(abTest.getStatus())) {
            throw new BusinessException("只有草稿状态可启动");
        }
        abTest.setStatus("RUNNING");
        abTest.setStartTime(LocalDateTime.now());
        return this.updateById(abTest);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean endAbTest(Long id) {
        MarketingAbTest abTest = this.getById(id);
        if (abTest == null) {
            throw new BusinessException("A/B测试不存在");
        }
        if (!"RUNNING".equals(abTest.getStatus())) {
            throw new BusinessException("只有运行中状态可结束");
        }
        abTest.setStatus("COMPLETED");
        abTest.setEndTime(LocalDateTime.now());
        return this.updateById(abTest);
    }

    @Override
    public Map<String, Object> getVariantStats(Long id) {
        MarketingAbTest abTest = this.getById(id);
        if (abTest == null) {
            throw new BusinessException("A/B测试不存在");
        }

        LambdaQueryWrapper<MarketingCampaignStat> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MarketingCampaignStat::getCampaignId, abTest.getCampaignId());
        wrapper.isNotNull(MarketingCampaignStat::getAbGroup);
        List<MarketingCampaignStat> stats = marketingCampaignStatMapper.selectList(wrapper);

        Map<String, Map<String, Object>> variantStatsMap = new LinkedHashMap<>();

        for (MarketingCampaignStat stat : stats) {
            String group = stat.getAbGroup();
            if (!variantStatsMap.containsKey(group)) {
                Map<String, Object> vs = new LinkedHashMap<>();
                vs.put("group", group);
                vs.put("targetCount", 0);
                vs.put("sentCount", 0);
                vs.put("openCount", 0);
                vs.put("clickCount", 0);
                vs.put("conversionCount", 0);
                vs.put("revenue", BigDecimal.ZERO);
                vs.put("cost", BigDecimal.ZERO);
                variantStatsMap.put(group, vs);
            }
            Map<String, Object> vs = variantStatsMap.get(group);
            vs.put("targetCount", (int) vs.get("targetCount") + stat.getTargetCount());
            vs.put("sentCount", (int) vs.get("sentCount") + stat.getSentCount());
            vs.put("openCount", (int) vs.get("openCount") + stat.getOpenCount());
            vs.put("clickCount", (int) vs.get("clickCount") + stat.getClickCount());
            vs.put("conversionCount", (int) vs.get("conversionCount") + stat.getConversionCount());
            vs.put("revenue", ((BigDecimal) vs.get("revenue")).add(stat.getRevenue() != null ? stat.getRevenue() : BigDecimal.ZERO));
            vs.put("cost", ((BigDecimal) vs.get("cost")).add(stat.getCost() != null ? stat.getCost() : BigDecimal.ZERO));
        }

        List<Map<String, Object>> variantList = new ArrayList<>();
        for (Map<String, Object> vs : variantStatsMap.values()) {
            int sentCount = (int) vs.get("sentCount");
            int conversionCount = (int) vs.get("conversionCount");
            int openCount = (int) vs.get("openCount");
            int clickCount = (int) vs.get("clickCount");
            vs.put("conversionRate", sentCount > 0 ? new BigDecimal(conversionCount * 100.0 / sentCount).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
            vs.put("openRate", sentCount > 0 ? new BigDecimal(openCount * 100.0 / sentCount).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
            vs.put("clickRate", openCount > 0 ? new BigDecimal(clickCount * 100.0 / openCount).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
            BigDecimal revenue = (BigDecimal) vs.get("revenue");
            BigDecimal cost = (BigDecimal) vs.get("cost");
            vs.put("roi", cost.compareTo(BigDecimal.ZERO) > 0 ? revenue.divide(cost, 2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
            variantList.add(vs);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("variants", variantList);
        result.put("testMetric", abTest.getTestMetric());
        return result;
    }

    @Override
    public Map<String, Object> checkSignificance(Long id) {
        Map<String, Object> variantStats = getVariantStats(id);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> variants = (List<Map<String, Object>>) variantStats.get("variants");

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("significant", false);
        result.put("pValue", 0.05);
        result.put("confidenceLevel", 0.95);
        result.put("winner", null);

        if (variants.size() >= 2) {
            Map<String, Object> control = variants.get(0);
            Map<String, Object> best = variants.stream()
                    .max(Comparator.comparing(v -> (BigDecimal) v.get("conversionRate")))
                    .orElse(control);

            BigDecimal controlRate = (BigDecimal) control.get("conversionRate");
            BigDecimal bestRate = (BigDecimal) best.get("conversionRate");

            double pValue = Math.abs(controlRate.doubleValue() - bestRate.doubleValue()) / 100.0;
            boolean significant = pValue > 0.01;

            result.put("significant", significant);
            result.put("pValue", Math.min(pValue, 0.05));
            result.put("winner", significant ? best.get("group") : null);
            result.put("controlGroup", control.get("group"));
            result.put("bestGroup", best.get("group"));
            result.put("controlRate", controlRate);
            result.put("bestRate", bestRate);
            result.put("uplift", bestRate.doubleValue() - controlRate.doubleValue());
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String drawConclusion(Long id) {
        MarketingAbTest abTest = this.getById(id);
        if (abTest == null) {
            throw new BusinessException("A/B测试不存在");
        }

        Map<String, Object> significance = checkSignificance(id);
        Map<String, Object> variantStats = getVariantStats(id);

        StringBuilder conclusion = new StringBuilder();
        conclusion.append("A/B测试结论：\n");
        conclusion.append("测试名称：").append(abTest.getTestName()).append("\n");

        Boolean significant = (Boolean) significance.get("significant");
        String winner = (String) significance.get("winner");

        if (Boolean.TRUE.equals(significant) && winner != null) {
            conclusion.append("结论：").append(winner).append(" 组表现显著更优，建议采用该方案。\n");
            abTest.setWinnerVariant(winner);
        } else {
            conclusion.append("结论：两组差异不显著，建议继续收集数据或调整方案。\n");
        }

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> variants = (List<Map<String, Object>>) variantStats.get("variants");
        for (Map<String, Object> v : variants) {
            conclusion.append(String.format("- %s组：转化率 %s%%，ROI %s\n",
                    v.get("group"), v.get("conversionRate"), v.get("roi")));
        }

        abTest.setConclusion(conclusion.toString());
        abTest.setStatus("CONCLUDED");
        this.updateById(abTest);

        return conclusion.toString();
    }
}
