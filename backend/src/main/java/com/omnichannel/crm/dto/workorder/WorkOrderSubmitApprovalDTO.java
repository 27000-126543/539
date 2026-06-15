package com.omnichannel.crm.dto.workorder;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class WorkOrderSubmitApprovalDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "工单ID不能为空")
    private Long workOrderId;

    private String opinion;

    private String approveFiles;

    private List<Long> ccUserIds;

    private String ccReason;
}
