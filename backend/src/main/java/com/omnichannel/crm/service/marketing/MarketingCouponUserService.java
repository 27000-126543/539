package com.omnichannel.crm.service.marketing;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.omnichannel.crm.common.dto.PageQuery;
import com.omnichannel.crm.entity.marketing.MarketingCouponUser;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface MarketingCouponUserService extends IService<MarketingCouponUser> {

    Page<MarketingCouponUser> pageList(PageQuery pageQuery, Map<String, Object> params);

    List<MarketingCouponUser> getCustomerCoupons(Long customerId, Integer status);

    MarketingCouponUser useCoupon(Long id, Long orderId, BigDecimal orderAmount);

    boolean lockCoupon(Long id, String lockReason);

    boolean unlockCoupon(Long id);

    boolean expireCoupons();

    Map<String, Object> getCustomerCouponStats(Long customerId);
}
