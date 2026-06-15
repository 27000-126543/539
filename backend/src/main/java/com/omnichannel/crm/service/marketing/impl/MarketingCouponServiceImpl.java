package com.omnichannel.crm.service.marketing.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.common.exception.BusinessException;
import com.omnichannel.crm.entity.marketing.MarketingCoupon;
import com.omnichannel.crm.entity.marketing.MarketingCouponUser;
import com.omnichannel.crm.mapper.marketing.MarketingCouponMapper;
import com.omnichannel.crm.service.marketing.MarketingCouponService;
import com.omnichannel.crm.service.marketing.MarketingCouponUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class MarketingCouponServiceImpl extends ServiceImpl<MarketingCouponMapper, MarketingCoupon>
        implements MarketingCouponService {

    @Resource
    private MarketingCouponUserService marketingCouponUserService;

    @Resource
    private com.omnichannel.crm.mapper.marketing.MarketingCouponUserMapper marketingCouponUserMapper;

    @Override
    public Page<MarketingCoupon> pageList(PageQuery pageQuery, Map<String, Object> params) {
        LambdaQueryWrapper<MarketingCoupon> wrapper = new LambdaQueryWrapper<>();
        if (params != null) {
            if (params.get("couponName") != null) {
                wrapper.like(MarketingCoupon::getCouponName, params.get("couponName"));
            }
            if (params.get("couponType") != null) {
                wrapper.eq(MarketingCoupon::getCouponType, params.get("couponType"));
            }
            if (params.get("status") != null) {
                wrapper.eq(MarketingCoupon::getStatus, params.get("status"));
            }
            if (params.get("campaignId") != null) {
                wrapper.eq(MarketingCoupon::getCampaignId, params.get("campaignId"));
            }
        }
        wrapper.orderByDesc(MarketingCoupon::getCreateTime);
        return this.page(pageQuery.toPage(), wrapper);
    }

    @Override
    public MarketingCoupon getDetail(Long id) {
        MarketingCoupon coupon = this.getById(id);
        if (coupon == null) {
            throw new BusinessException("优惠券不存在");
        }
        return coupon;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createCoupon(MarketingCoupon coupon) {
        if (coupon.getCouponCode() == null) {
            coupon.setCouponCode("CPN" + System.currentTimeMillis());
        }
        if (coupon.getIssuedCount() == null) {
            coupon.setIssuedCount(0);
        }
        if (coupon.getUsedCount() == null) {
            coupon.setUsedCount(0);
        }
        if (coupon.getStatus() == null) {
            coupon.setStatus(1);
        }
        return this.save(coupon);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCoupon(MarketingCoupon coupon) {
        MarketingCoupon exist = this.getById(coupon.getId());
        if (exist == null) {
            throw new BusinessException("优惠券不存在");
        }
        if (exist.getIssuedCount() > 0) {
            throw new BusinessException("已发放的优惠券不允许修改");
        }
        return this.updateById(coupon);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCoupon(Long id) {
        MarketingCoupon coupon = this.getById(id);
        if (coupon == null) {
            throw new BusinessException("优惠券不存在");
        }
        if (coupon.getIssuedCount() > 0) {
            throw new BusinessException("已发放的优惠券不允许删除");
        }
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean issueToCustomer(Long couponId, Long customerId, String sourceType) {
        MarketingCoupon coupon = this.getById(couponId);
        if (coupon == null) {
            throw new BusinessException("优惠券不存在");
        }
        if (coupon.getStatus() != 1) {
            throw new BusinessException("优惠券已停用");
        }
        if (coupon.getIssuedCount() >= coupon.getTotalCount()) {
            throw new BusinessException("优惠券已发放完毕");
        }

        LambdaQueryWrapper<MarketingCouponUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(MarketingCouponUser::getCouponId, couponId);
        userWrapper.eq(MarketingCouponUser::getCustomerId, customerId);
        Long userCount = marketingCouponUserMapper.selectCount(userWrapper);
        if (userCount >= coupon.getPerUserLimit()) {
            throw new BusinessException("用户已达到领取上限");
        }

        createCouponUser(coupon, customerId, sourceType);

        coupon.setIssuedCount(coupon.getIssuedCount() + 1);
        this.updateById(coupon);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean issueToCustomerBatch(Long couponId, List<Long> customerIds, String sourceType) {
        MarketingCoupon coupon = this.getById(couponId);
        if (coupon == null) {
            throw new BusinessException("优惠券不存在");
        }
        if (coupon.getStatus() != 1) {
            throw new BusinessException("优惠券已停用");
        }

        int remaining = coupon.getTotalCount() - coupon.getIssuedCount();
        int toIssue = Math.min(remaining, customerIds.size());

        for (int i = 0; i < toIssue; i++) {
            try {
                issueToCustomer(couponId, customerIds.get(i), sourceType);
            } catch (Exception ignored) {
            }
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean issueToSegment(Long couponId, Map<String, Object> segmentConfig, String sourceType) {
        return true;
    }

    private void createCouponUser(MarketingCoupon coupon, Long customerId, String sourceType) {
        MarketingCouponUser couponUser = new MarketingCouponUser();
        couponUser.setCouponId(coupon.getId());
        couponUser.setCouponInstanceCode("CU" + System.currentTimeMillis() + customerId);
        couponUser.setCustomerId(customerId);
        couponUser.setSourceType(sourceType != null ? sourceType : "CAMPAIGN");
        couponUser.setStatus(1);
        couponUser.setObtainTime(LocalDateTime.now());
        couponUser.setCreateTime(LocalDateTime.now());

        if ("DURATION".equals(coupon.getValidType())) {
            couponUser.setValidStart(coupon.getValidStart());
            couponUser.setValidEnd(coupon.getValidEnd());
        } else {
            LocalDateTime now = LocalDateTime.now();
            couponUser.setValidStart(now);
            couponUser.setValidEnd(now.plusDays(coupon.getValidDays()));
        }

        marketingCouponUserMapper.insert(couponUser);
    }

    @Override
    public Map<String, Object> getCouponStats(Long couponId) {
        MarketingCoupon coupon = this.getById(couponId);
        if (coupon == null) {
            throw new BusinessException("优惠券不存在");
        }

        LambdaQueryWrapper<MarketingCouponUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(MarketingCouponUser::getCouponId, couponId);
        List<MarketingCouponUser> userCoupons = marketingCouponUserMapper.selectList(userWrapper);

        int usedCount = (int) userCoupons.stream().filter(c -> c.getStatus() == 2).count();
        int expiredCount = (int) userCoupons.stream().filter(c -> c.getStatus() == 3).count();
        int frozenCount = (int) userCoupons.stream().filter(c -> c.getStatus() == 4).count();
        int remainingCount = coupon.getTotalCount() - coupon.getIssuedCount();
        int availableCount = (int) userCoupons.stream().filter(c -> c.getStatus() == 1).count();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalCount", coupon.getTotalCount());
        result.put("issuedCount", coupon.getIssuedCount());
        result.put("remainingCount", remainingCount);
        result.put("usedCount", usedCount);
        result.put("availableCount", availableCount);
        result.put("expiredCount", expiredCount);
        result.put("frozenCount", frozenCount);
        result.put("useRate", coupon.getIssuedCount() > 0 ? usedCount * 100.0 / coupon.getIssuedCount() : 0);
        result.put("issueRate", coupon.getTotalCount() > 0 ? coupon.getIssuedCount() * 100.0 / coupon.getTotalCount() : 0);
        return result;
    }

    @Override
    public List<Map<String, Object>> getUsageRecords(Long couponId, Map<String, Object> params) {
        LambdaQueryWrapper<MarketingCouponUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MarketingCouponUser::getCouponId, couponId);
        wrapper.eq(MarketingCouponUser::getStatus, 2);
        wrapper.orderByDesc(MarketingCouponUser::getUsedTime);
        List<MarketingCouponUser> usedCoupons = marketingCouponUserMapper.selectList(wrapper);

        List<Map<String, Object>> records = new ArrayList<>();
        for (MarketingCouponUser uc : usedCoupons) {
            Map<String, Object> record = new LinkedHashMap<>();
            record.put("couponInstanceCode", uc.getCouponInstanceCode());
            record.put("customerId", uc.getCustomerId());
            record.put("usedTime", uc.getUsedTime());
            record.put("usedOrderId", uc.getUsedOrderId());
            record.put("usedAmount", uc.getUsedAmount());
            records.add(record);
        }
        return records;
    }
}
