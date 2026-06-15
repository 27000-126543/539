package com.omnichannel.crm.vo.customer;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
public class CustomerDashboardVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long totalCustomers;

    private Long newToday;

    private Long newThisWeek;

    private Long newThisMonth;

    private Long activeCustomers;

    private Long churnCustomers;

    private Long highValueCustomers;

    private List<Map<String, Object>> levelDistribution;

    private List<Map<String, Object>> sourceDistribution;

    private List<Map<String, Object>> lifecycleDistribution;

    private List<Map<String, Object>> monthlyTrend;
}
