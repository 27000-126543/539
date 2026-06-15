package com.omnichannel.crm.mapper.customer;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.omnichannel.crm.entity.customer.CustomerInteraction;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface CustomerInteractionMapper extends BaseMapper<CustomerInteraction> {

    List<Map<String, Object>> selectChannelStats(@Param("customerId") Long customerId,
                                                  @Param("startTime") LocalDateTime startTime,
                                                  @Param("endTime") LocalDateTime endTime);

    List<Map<String, Object>> selectTimeStats(@Param("customerId") Long customerId,
                                               @Param("startTime") LocalDateTime startTime,
                                               @Param("endTime") LocalDateTime endTime,
                                               @Param("groupBy") String groupBy);
}
