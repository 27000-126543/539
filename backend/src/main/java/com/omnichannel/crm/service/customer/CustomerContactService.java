package com.omnichannel.crm.service.customer;

import com.baomidou.mybatisplus.extension.service.IService;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.dto.customer.CustomerContactQueryDTO;
import com.omnichannel.crm.dto.customer.CustomerContactSaveDTO;
import com.omnichannel.crm.entity.customer.CustomerContact;
import com.omnichannel.crm.vo.customer.CustomerContactVO;

import java.util.List;

public interface CustomerContactService extends IService<CustomerContact> {

    PageResult<CustomerContactVO> page(CustomerContactQueryDTO dto);

    List<CustomerContactVO> listByCustomerId(Long customerId);

    CustomerContactVO detail(Long id);

    Long create(CustomerContactSaveDTO dto);

    void update(CustomerContactSaveDTO dto);

    void delete(Long id);

    void setPrimary(Long id);
}
