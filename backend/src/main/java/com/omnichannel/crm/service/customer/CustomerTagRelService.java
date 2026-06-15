package com.omnichannel.crm.service.customer;

import com.baomidou.mybatisplus.extension.service.IService;
import com.omnichannel.crm.entity.customer.CustomerTagRel;

import java.util.List;

public interface CustomerTagRelService extends IService<CustomerTagRel> {

    void bindTags(Long customerId, List<Long> tagIds, Integer autoTag);

    void unbindTags(Long customerId, List<Long> tagIds);

    void batchBind(List<Long> customerIds, List<Long> tagIds);

    void batchUnbind(List<Long> customerIds, List<Long> tagIds);

    List<CustomerTagRel> listByCustomerId(Long customerId);

    List<Long> listCustomerIdsByTagIds(List<Long> tagIds);

    void deleteByCustomerId(Long customerId);
}
