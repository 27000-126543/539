package com.omnichannel.crm.service.customer;

import com.baomidou.mybatisplus.extension.service.IService;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.dto.customer.*;
import com.omnichannel.crm.entity.customer.Customer;
import com.omnichannel.crm.vo.customer.Customer360ViewVO;
import com.omnichannel.crm.vo.customer.CustomerDashboardVO;
import com.omnichannel.crm.vo.customer.CustomerExportVO;
import com.omnichannel.crm.vo.customer.CustomerVO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CustomerService extends IService<Customer> {

    PageResult<CustomerVO> page(CustomerQueryDTO dto);

    CustomerVO detail(Long id);

    Long create(CustomerSaveDTO dto);

    void update(CustomerSaveDTO dto);

    void delete(Long id);

    void batchDelete(List<Long> ids);

    void assignOwner(CustomerAssignDTO dto);

    void batchTags(CustomerBatchTagDTO dto);

    void updateLevel(CustomerUpdateLevelDTO dto);

    CustomerDashboardVO dashboard();

    Customer360ViewVO get360View(Long customerId);

    List<CustomerExportVO> listForExport(CustomerQueryDTO dto);

    void exportExcel(CustomerQueryDTO dto, HttpServletResponse response);

    void importExcel(MultipartFile file);
}
