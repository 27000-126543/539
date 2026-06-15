package com.omnichannel.crm.service.customer;

import com.baomidou.mybatisplus.extension.service.IService;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.dto.customer.CustomerTagQueryDTO;
import com.omnichannel.crm.dto.customer.CustomerTagSaveDTO;
import com.omnichannel.crm.entity.customer.Customer;
import com.omnichannel.crm.entity.customer.CustomerTag;
import com.omnichannel.crm.vo.customer.CustomerTagVO;

import java.util.List;

public interface CustomerTagService extends IService<CustomerTag> {

    PageResult<CustomerTagVO> page(CustomerTagQueryDTO dto);

    List<CustomerTagVO> listAll();

    List<CustomerTagVO> listByCustomerId(Long customerId);

    CustomerTagVO detail(Long id);

    Long create(CustomerTagSaveDTO dto);

    void update(CustomerTagSaveDTO dto);

    void delete(Long id);

    void enable(Long id);

    void disable(Long id);

    void evaluateAutoTags(Customer customer);
}
