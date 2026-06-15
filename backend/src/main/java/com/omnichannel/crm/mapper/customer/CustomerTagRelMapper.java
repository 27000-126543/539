package com.omnichannel.crm.mapper.customer;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.omnichannel.crm.entity.customer.CustomerTagRel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CustomerTagRelMapper extends BaseMapper<CustomerTagRel> {

    int batchInsert(@Param("list") List<CustomerTagRel> list);

    int deleteByCustomerIdAndTagIds(@Param("customerId") Long customerId,
                                     @Param("tagIds") List<Long> tagIds);

    List<Long> selectCustomerIdsByTagIds(@Param("tagIds") List<Long> tagIds);
}
