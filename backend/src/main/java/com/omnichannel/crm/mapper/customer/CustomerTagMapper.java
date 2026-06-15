package com.omnichannel.crm.mapper.customer;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.omnichannel.crm.entity.customer.CustomerTag;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CustomerTagMapper extends BaseMapper<CustomerTag> {

    List<CustomerTag> selectTagsByCustomerId(@Param("customerId") Long customerId);

    List<CustomerTag> selectAutoTags();
}
