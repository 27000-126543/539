package com.omnichannel.crm.service.marketing;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.entity.marketing.MarketingCoupon;

import java.util.List;
import java.util.Map;

public interface MarketingCouponService extends IService<MarketingCoupon> {

    Page<MarketingCoupon> pageList(PageQuery pageQuery, Map<String, Object> params);

    MarketingCoupon getDetail(Long id);

    boolean createCoupon(MarketingCoupon coupon);

    boolean updateCoupon(MarketingCoupon coupon);

    boolean deleteCoupon(Long id);

    boolean issueToCustomer(Long couponId, Long customerId, String sourceType);

    boolean issueToCustomerBatch(Long couponId, List<Long> customerIds, String sourceType);

    boolean issueToSegment(Long couponId, Map<String, Object> segmentConfig, String sourceType);

    Map<String, Object> getCouponStats(Long couponId);

    List<Map<String, Object>> getUsageRecords(Long couponId, Map<String, Object> params);
}
