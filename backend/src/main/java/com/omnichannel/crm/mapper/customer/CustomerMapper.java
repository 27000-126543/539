package com.omnichannel.crm.mapper.customer;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.omnichannel.crm.entity.customer.Customer;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface CustomerMapper extends BaseMapper<Customer> {

    IPage<Customer> selectPageWithDataPermission(Page<Customer> page,
                                                  @Param("mobile") String mobile,
                                                  @Param("name") String name,
                                                  @Param("level") Integer level,
                                                  @Param("source") String source,
                                                  @Param("lifecycle") String lifecycle,
                                                  @Param("tagIds") List<Long> tagIds,
                                                  @Param("ownerId") Long ownerId,
                                                  @Param("deptId") Long deptId,
                                                  @Param("dataScope") Integer dataScope);

    List<Map<String, Object>> selectDashboardStats(@Param("ownerId") Long ownerId,
                                                    @Param("deptId") Long deptId,
                                                    @Param("dataScope") Integer dataScope);

    List<Map<String, Object>> selectLevelDistribution(@Param("ownerId") Long ownerId,
                                                       @Param("deptId") Long deptId,
                                                       @Param("dataScope") Integer dataScope);

    List<Map<String, Object>> selectSourceDistribution(@Param("ownerId") Long ownerId,
                                                        @Param("deptId") Long deptId,
                                                        @Param("dataScope") Integer dataScope);

    List<Map<String, Object>> selectLifecycleDistribution(@Param("ownerId") Long ownerId,
                                                           @Param("deptId") Long deptId,
                                                           @Param("dataScope") Integer dataScope);

    List<Map<String, Object>> selectMonthlyTrend(@Param("ownerId") Long ownerId,
                                                  @Param("deptId") Long deptId,
                                                  @Param("dataScope") Integer dataScope,
                                                  @Param("months") Integer months);
}
