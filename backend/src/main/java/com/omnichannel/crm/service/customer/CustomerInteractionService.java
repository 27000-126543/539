package com.omnichannel.crm.service.customer;

import com.baomidou.mybatisplus.extension.service.IService;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.dto.customer.CustomerInteractionQueryDTO;
import com.omnichannel.crm.dto.customer.CustomerInteractionSaveDTO;
import com.omnichannel.crm.entity.customer.CustomerInteraction;
import com.omnichannel.crm.vo.customer.CustomerInteractionVO;

import java.util.List;
import java.util.Map;

public interface CustomerInteractionService extends IService<CustomerInteraction> {

    PageResult<CustomerInteractionVO> page(CustomerInteractionQueryDTO dto);

    List<CustomerInteractionVO> listByCustomerId(Long customerId);

    CustomerInteractionVO detail(Long id);

    Long create(CustomerInteractionSaveDTO dto);

    void update(CustomerInteractionSaveDTO dto);

    void delete(Long id);

    List<Map<String, Object>> channelStats(Long customerId,
                                           java.time.LocalDateTime startTime,
                                           java.time.LocalDateTime endTime);

    List<Map<String, Object>> timeStats(Long customerId,
                                        java.time.LocalDateTime startTime,
                                        java.time.LocalDateTime endTime,
                                        String groupBy);
}
