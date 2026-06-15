package com.omnichannel.crm.mapper.customer;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.omnichannel.crm.entity.customer.CustomerSentiment;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface CustomerSentimentMapper extends BaseMapper<CustomerSentiment> {

    List<Map<String, Object>> selectSentimentTrend(@Param("customerId") Long customerId,
                                                    @Param("startTime") LocalDateTime startTime,
                                                    @Param("endTime") LocalDateTime endTime);

    List<Map<String, Object>> selectSentimentDistribution(@Param("customerId") Long customerId,
                                                           @Param("startTime") LocalDateTime startTime,
                                                           @Param("endTime") LocalDateTime endTime);
}
