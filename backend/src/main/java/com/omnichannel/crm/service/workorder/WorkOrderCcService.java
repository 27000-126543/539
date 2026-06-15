package com.omnichannel.crm.service.workorder;

import com.baomidou.mybatisplus.extension.service.IService;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.dto.workorder.WorkOrderCcDTO;
import com.omnichannel.crm.entity.workorder.WorkOrderCc;
import com.omnichannel.crm.vo.workorder.WorkOrderCcVO;

import java.util.List;

public interface WorkOrderCcService extends IService<WorkOrderCc> {

    void sendCc(WorkOrderCcDTO dto);

    void sendCc(Long workOrderId, List<Long> ccUserIds, String ccReason);

    void markAsRead(Long id);

    PageResult<WorkOrderCcVO> getMyCcList(Integer isRead, Long current, Long pageSize);

    List<WorkOrderCcVO> getCcListByWorkOrder(Long workOrderId);
}
