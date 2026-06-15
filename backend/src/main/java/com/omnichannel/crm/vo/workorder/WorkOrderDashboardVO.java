package com.omnichannel.crm.vo.workorder;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
public class WorkOrderDashboardVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long totalCount;

    private Long draftCount;

    private Long pendingApprovalCount;

    private Long processingCount;

    private Long closedCount;

    private Long urgentCount;

    private Map<String, Object> statusDistribution;

    private List<Map<String, Object>> trendData;

    private Double slaComplianceRate;

    private Double avgHandleDuration;

    private Long slaCompliantCount;

    private Long totalClosedCount;
}
