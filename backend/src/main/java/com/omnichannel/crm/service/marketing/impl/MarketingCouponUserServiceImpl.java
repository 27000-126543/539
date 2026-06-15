package com.omnichannel.crm.service.marketing.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.common.exception.BusinessException;
import com.omnichannel.crm.entity.marketing.MarketingCoupon;
import com.omnichannel.crm.entity.marketing.MarketingCouponUser;
import com.omnichannel.crm.mapper.marketing.MarketingCouponUserMapper;
import com.omnichannel.crm.service.marketing.MarketingCouponService;
import com.omnichannel.crm.service.marketing.MarketingCouponUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class MarketingCouponUserServiceImpl extends ServiceImpl<MarketingCouponUserMapper, MarketingCouponUser>
        implements MarketingCouponUserService {

    @Resource
    private com.omnichannel.crm.mapper.marketing.MarketingCouponMapper marketingCouponMapper;

    @Resource
    private MarketingCouponService marketingCouponService;

    @Override
    public Page<MarketingCouponUser> pageList(PageQuery pageQuery, Map<String, Object> params) {
        LambdaQueryWrapper<MarketingCouponUser> wrapper = new LambdaQueryWrapper<>();
        if (params != null) {
            if (params.get("couponId") != null) {
                wrapper.eq(MarketingCouponUser::getCouponId, params.get("couponId"));
            }
            if (params.get("customerId") != null) {
                wrapper.eq(MarketingCouponUser::getCustomerId, params.get("customerId"));
            }
            if (params.get("status") != null) {
                wrapper.eq(MarketingCouponUser::getStatus, params.get("status"));
            }
        }
        wrapper.orderByDesc(MarketingCouponUser::getCreateTime);
        return this.page(pageQuery.toPage(), wrapper);
    }

    @Override
    public List<MarketingCouponUser> getCustomerCoupons(Long customerId, Integer status) {
        LambdaQueryWrapper<MarketingCouponUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MarketingCouponUser::getCustomerId, customerId);
        if (status != null) {
            wrapper.eq(MarketingCouponUser::getStatus, status);
        }
        wrapper.orderByDesc(MarketingCouponUser::getObtainTime);
        return this.list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MarketingCouponUser useCoupon(Long id, Long orderId, BigDecimal orderAmount) {
        MarketingCouponUser couponUser = this.getById(id);
        if (couponUser == null) {
            throw new BusinessException("优惠券不存在");
        }
        if (couponUser.getStatus() != 1) {
            throw new BusinessException("优惠券状态不可用");
        }
        if (LocalDateTime.now().isAfter(couponUser.getValidEnd())) {
            throw new BusinessException("优惠券已过期");
        }
        if (LocalDateTime.now().isBefore(couponUser.getValidStart())) {
            throw new BusinessException("优惠券尚未生效");
        }

        MarketingCoupon coupon = marketingCouponMapper.selectById(couponUser.getCouponId());
        if (coupon == null) {
            throw new BusinessException("优惠券模板不存在");
        }
        if (orderAmount.compareTo(coupon.getMinOrderAmount()) < 0) {
            throw new BusinessException("订单金额不满足最低使用条件");
        }

        BigDecimal discountAmount = calculateDiscount(coupon, orderAmount);

        couponUser.setStatus(2);
        couponUser.setUsedTime(LocalDateTime.now());
        couponUser.setUsedOrderId(orderId);
        couponUser.setUsedAmount(discountAmount);
        this.updateById(couponUser);

        LambdaUpdateWrapper<MarketingCoupon> couponUpdate = new LambdaUpdateWrapper<>();
        couponUpdate.eq(MarketingCoupon::getId, coupon.getId());
        couponUpdate.setSql("used_count = used_count + 1");
        marketingCouponMapper.update(null, couponUpdate);

        return couponUser;
    }

    private BigDecimal calculateDiscount(MarketingCoupon coupon, BigDecimal orderAmount) {
        BigDecimal discount;
        if ("CASH".equals(coupon.getCouponType())) {
            discount = coupon.getFaceValue();
        } else if ("DISCOUNT".equals(coupon.getCouponType())) {
            discount = orderAmount.multiply(BigDecimal.ONE.subtract(coupon.getDiscountRate()));
            if (coupon.getDeductLimit() != null && discount.compareTo(coupon.getDeductLimit()) > 0) {
                discount = coupon.getDeductLimit();
            }
        } else {
            discount = coupon.getFaceValue();
        }
        if (discount.compareTo(orderAmount) > 0) {
            discount = orderAmount;
        }
        return discount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean lockCoupon(Long id, String lockReason) {
        MarketingCouponUser couponUser = this.getById(id);
        if (couponUser == null) {
            throw new BusinessException("优惠券不存在");
        }
        if (couponUser.getStatus() != 1) {
            throw new BusinessException("只有未使用的优惠券才能冻结");
        }
        couponUser.setStatus(4);
        return this.updateById(couponUser);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unlockCoupon(Long id) {
        MarketingCouponUser couponUser = this.getById(id);
        if (couponUser == null) {
            throw new BusinessException("优惠券不存在");
        }
        if (couponUser.getStatus() != 4) {
            throw new BusinessException("只有冻结状态的优惠券才能解冻");
        }
        couponUser.setStatus(1);
        return this.updateById(couponUser);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean expireCoupons() {
        LambdaUpdateWrapper<MarketingCouponUser> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(MarketingCouponUser::getStatus, 1);
        wrapper.lt(MarketingCouponUser::getValidEnd, LocalDateTime.now());
        wrapper.set(MarketingCouponUser::getStatus, 3);
        return this.update(wrapper);
    }

    @Override
    public Map<String, Object> getCustomerCouponStats(Long customerId) {
        List<MarketingCouponUser> coupons = getCustomerCoupons(customerId, null);

        int totalCount = coupons.size();
        int availableCount = (int) coupons.stream().filter(c -> c.getStatus() == 1).count();
        int usedCount = (int) coupons.stream().filter(c -> c.getStatus() == 2).count();
        int expiredCount = (int) coupons.stream().filter(c -> c.getStatus() == 3).count();
        int frozenCount = (int) coupons.stream().filter(c -> c.getStatus() == 4).count();

        BigDecimal totalSaved = coupons.stream()
                .filter(c -> c.getStatus() == 2 && c.getUsedAmount() != null)
                .map(MarketingCouponUser::getUsedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalCount", totalCount);
        result.put("availableCount", availableCount);
        result.put("usedCount", usedCount);
        result.put("expiredCount", expiredCount);
        result.put("frozenCount", frozenCount);
        result.put("totalSaved", totalSaved);
        return result;
    }
}
