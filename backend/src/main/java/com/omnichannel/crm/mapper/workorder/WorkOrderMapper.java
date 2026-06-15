package com.omnichannel.crm.mapper.workorder;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.omnichannel.crm.entity.workorder.WorkOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface WorkOrderMapper extends BaseMapper<WorkOrder> {

    List<Map<String, Object>> selectStatusCount(@Param("deptIds") List<Long> deptIds);

    List<Map<String, Object>> selectTrendData(@Param("startTime") LocalDateTime startTime,
                                              @Param("endTime") LocalDateTime endTime,
                                              @Param("deptIds") List<Long> deptIds);

    Long countSlaCompliant(@Param("deptIds") List<Long> deptIds);

    Long countTotalClosed(@Param("deptIds") List<Long> deptIds);

    Double selectAvgHandleDuration(@Param("deptIds") List<Long> deptIds);
}
