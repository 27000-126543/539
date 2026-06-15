package com.omnichannel.crm.service.customer;

import com.baomidou.mybatisplus.extension.service.IService;
import com.omnichannel.crm.entity.customer.CustomerPortrait;
import com.omnichannel.crm.vo.customer.Customer360ViewVO;
import com.omnichannel.crm.vo.customer.CustomerPortraitVO;

public interface CustomerPortraitService extends IService<CustomerPortrait> {

    CustomerPortraitVO getByCustomerId(Long customerId);

    CustomerPortraitVO updatePortrait(CustomerPortrait portrait);

    void analyzePortrait(Long customerId);
}
