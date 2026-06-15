package com.omnichannel.crm.service.workorder;

import com.baomidou.mybatisplus.extension.service.IService;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.dto.workorder.WorkOrderCommentCreateDTO;
import com.omnichannel.crm.entity.workorder.WorkOrderComment;
import com.omnichannel.crm.vo.workorder.WorkOrderCommentVO;

import java.util.List;

public interface WorkOrderCommentService extends IService<WorkOrderComment> {

    WorkOrderCommentVO create(WorkOrderCommentCreateDTO dto);

    void delete(Long id);

    PageResult<WorkOrderCommentVO> pageQuery(Long workOrderId, Integer isInternal, Long current, Long pageSize);

    List<WorkOrderCommentVO> getCommentsByWorkOrder(Long workOrderId, Integer isInternal);
}
