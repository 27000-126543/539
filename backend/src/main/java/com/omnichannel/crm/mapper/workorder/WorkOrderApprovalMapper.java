package com.omnichannel.crm.mapper.workorder;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.omnichannel.crm.entity.workorder.WorkOrderApproval;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface WorkOrderApprovalMapper extends BaseMapper<WorkOrderApproval> {

    List<WorkOrderApproval> selectPendingApprovals(@Param("userId") Long userId,
                                                   @Param("deptIds") List<Long> deptIds);

    List<WorkOrderApproval> selectMyApproved(@Param("userId") Long userId);

    List<WorkOrderApproval> selectParallelApprovals(@Param("workOrderId") Long workOrderId,
                                                    @Param("nodeId") String nodeId);
}
