package com.omnichannel.crm.service.marketing.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.common.exception.BusinessException;
import com.omnichannel.crm.entity.marketing.MarketingCampaign;
import com.omnichannel.crm.entity.marketing.MarketingCampaignStat;
import com.omnichannel.crm.mapper.marketing.MarketingCampaignMapper;
import com.omnichannel.crm.service.marketing.MarketingCampaignService;
import com.omnichannel.crm.service.marketing.MarketingCouponService;
import com.omnichannel.crm.service.marketing.MarketingCouponUserService;
import com.omnichannel.crm.service.marketing.MarketingAbTestService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class MarketingCampaignServiceImpl extends ServiceImpl<MarketingCampaignMapper, MarketingCampaign>
        implements MarketingCampaignService {

    @Resource
    private com.omnichannel.crm.mapper.marketing.MarketingCampaignStatMapper marketingCampaignStatMapper;

    @Override
    public Page<MarketingCampaign> pageList(PageQuery pageQuery, Map<String, Object> params) {
        LambdaQueryWrapper<MarketingCampaign> wrapper = new LambdaQueryWrapper<>();
        if (params != null) {
            if (params.get("campaignName") != null) {
                wrapper.like(MarketingCampaign::getCampaignName, params.get("campaignName"));
            }
            if (params.get("campaignType") != null) {
                wrapper.eq(MarketingCampaign::getCampaignType, params.get("campaignType"));
            }
            if (params.get("status") != null) {
                wrapper.eq(MarketingCampaign::getStatus, params.get("status"));
            }
            if (params.get("startTime") != null && params.get("endTime") != null) {
                wrapper.between(MarketingCampaign::getStartTime, params.get("startTime"), params.get("endTime"));
            }
        }
        wrapper.orderByDesc(MarketingCampaign::getCreateTime);
        return this.page(pageQuery.toPage(), wrapper);
    }

    @Override
    public MarketingCampaign getDetail(Long id) {
        MarketingCampaign campaign = this.getById(id);
        if (campaign == null) {
            throw new BusinessException("活动不存在");
        }
        return campaign;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createCampaign(MarketingCampaign campaign) {
        if (campaign.getCampaignCode() == null) {
            campaign.setCampaignCode("CMP" + System.currentTimeMillis());
        }
        if (campaign.getStatus() == null) {
            campaign.setStatus("DRAFT");
        }
        return this.save(campaign);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCampaign(MarketingCampaign campaign) {
        MarketingCampaign exist = this.getById(campaign.getId());
        if (exist == null) {
            throw new BusinessException("活动不存在");
        }
        if (!"DRAFT".equals(exist.getStatus()) && !"REJECTED".equals(exist.getStatus())) {
            throw new BusinessException("当前状态不允许编辑");
        }
        return this.updateById(campaign);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCampaign(Long id) {
        MarketingCampaign campaign = this.getById(id);
        if (campaign == null) {
            throw new BusinessException("活动不存在");
        }
        if (!"DRAFT".equals(campaign.getStatus()) && !"REJECTED".equals(campaign.getStatus())) {
            throw new BusinessException("当前状态不允许删除");
        }
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean startCampaign(Long id) {
        MarketingCampaign campaign = this.getById(id);
        if (campaign == null) {
            throw new BusinessException("活动不存在");
        }
        if (!"APPROVED".equals(campaign.getStatus()) && !"PAUSED".equals(campaign.getStatus())) {
            throw new BusinessException("当前状态不允许启动");
        }
        campaign.setStatus("RUNNING");
        return this.updateById(campaign);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean pauseCampaign(Long id) {
        MarketingCampaign campaign = this.getById(id);
        if (campaign == null) {
            throw new BusinessException("活动不存在");
        }
        if (!"RUNNING".equals(campaign.getStatus())) {
            throw new BusinessException("活动未运行中，无法暂停");
        }
        campaign.setStatus("PAUSED");
        return this.updateById(campaign);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean endCampaign(Long id) {
        MarketingCampaign campaign = this.getById(id);
        if (campaign == null) {
            throw new BusinessException("活动不存在");
        }
        if (!"RUNNING".equals(campaign.getStatus()) && !"PAUSED".equals(campaign.getStatus())) {
            throw new BusinessException("当前状态不允许结束");
        }
        campaign.setStatus("FINISHED");
        campaign.setEndTime(LocalDateTime.now());
        return this.updateById(campaign);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitApproval(Long id) {
        MarketingCampaign campaign = this.getById(id);
        if (campaign == null) {
            throw new BusinessException("活动不存在");
        }
        if (!"DRAFT".equals(campaign.getStatus()) && !"REJECTED".equals(campaign.getStatus())) {
            throw new BusinessException("当前状态不允许提交审批");
        }
        campaign.setStatus("PENDING");
        return this.updateById(campaign);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approve(Long id, boolean pass, String remark) {
        MarketingCampaign campaign = this.getById(id);
        if (campaign == null) {
            throw new BusinessException("活动不存在");
        }
        if (!"PENDING".equals(campaign.getStatus())) {
            throw new BusinessException("当前状态不允许审批");
        }
        campaign.setStatus(pass ? "APPROVED" : "REJECTED");
        if (remark != null && campaign.getRemark() != null) {
            campaign.setRemark(campaign.getRemark() + ";审批意见:" + remark);
        } else if (remark != null) {
            campaign.setRemark("审批意见:" + remark);
        }
        return this.updateById(campaign);
    }

    @Override
    public Long estimateTargetCount(Long id) {
        MarketingCampaign campaign = this.getById(id);
        if (campaign == null) {
            throw new BusinessException("活动不存在");
        }
        return 0L;
    }

    @Override
    public Map<String, Object> getFunnelStats(Long id) {
        MarketingCampaign campaign = this.getById(id);
        if (campaign == null) {
            throw new BusinessException("活动不存在");
        }
        LambdaQueryWrapper<MarketingCampaignStat> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MarketingCampaignStat::getCampaignId, id);
        wrapper.isNull(MarketingCampaignStat::getAbGroup);
        List<MarketingCampaignStat> stats = marketingCampaignStatMapper.selectList(wrapper);

        int targetCount = stats.stream().mapToInt(MarketingCampaignStat::getTargetCount).sum();
        int sentCount = stats.stream().mapToInt(MarketingCampaignStat::getSentCount).sum();
        int deliveredCount = stats.stream().mapToInt(MarketingCampaignStat::getDeliveredCount).sum();
        int openCount = stats.stream().mapToInt(MarketingCampaignStat::getOpenCount).sum();
        int clickCount = stats.stream().mapToInt(MarketingCampaignStat::getClickCount).sum();
        int conversionCount = stats.stream().mapToInt(MarketingCampaignStat::getConversionCount).sum();

        Map<String, Object> result = new LinkedHashMap<>();
        List<Map<String, Object>> funnelData = new ArrayList<>();

        addFunnelNode(funnelData, "目标人群", targetCount, 100.0);
        addFunnelNode(funnelData, "发送人数", sentCount, targetCount > 0 ? sentCount * 100.0 / targetCount : 0);
        addFunnelNode(funnelData, "送达人数", deliveredCount, targetCount > 0 ? deliveredCount * 100.0 / targetCount : 0);
        addFunnelNode(funnelData, "打开人数", openCount, targetCount > 0 ? openCount * 100.0 / targetCount : 0);
        addFunnelNode(funnelData, "点击人数", clickCount, targetCount > 0 ? clickCount * 100.0 / targetCount : 0);
        addFunnelNode(funnelData, "转化人数", conversionCount, targetCount > 0 ? conversionCount * 100.0 / targetCount : 0);

        result.put("funnelData", funnelData);
        result.put("conversionRate", sentCount > 0 ? conversionCount * 100.0 / sentCount : 0);
        result.put("totalRevenue", stats.stream().mapToDouble(s -> s.getRevenue() != null ? s.getRevenue().doubleValue() : 0).sum());
        result.put("totalCost", stats.stream().mapToDouble(s -> s.getCost() != null ? s.getCost().doubleValue() : 0).sum());
        return result;
    }

    private void addFunnelNode(List<Map<String, Object>> list, String name, int value, double rate) {
        Map<String, Object> node = new LinkedHashMap<>();
        node.put("name", name);
        node.put("value", value);
        node.put("rate", Math.round(rate * 100.0) / 100.0);
        list.add(node);
    }

    @Override
    public List<Map<String, Object>> getFunnelTrend(Long id, String granularity) {
        LambdaQueryWrapper<MarketingCampaignStat> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MarketingCampaignStat::getCampaignId, id);
        wrapper.orderByAsc(MarketingCampaignStat::getStatDate);
        List<MarketingCampaignStat> stats = marketingCampaignStatMapper.selectList(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (MarketingCampaignStat stat : stats) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("date", stat.getStatDate().toString());
            item.put("targetCount", stat.getTargetCount());
            item.put("sentCount", stat.getSentCount());
            item.put("deliveredCount", stat.getDeliveredCount());
            item.put("openCount", stat.getOpenCount());
            item.put("clickCount", stat.getClickCount());
            item.put("conversionCount", stat.getConversionCount());
            result.add(item);
        }
        return result;
    }
}
