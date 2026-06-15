package com.omnichannel.crm.dto.workorder;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
public class WorkOrderTransferDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "工单ID不能为空")
    private Long workOrderId;

    @NotNull(message = "转办人ID不能为空")
    private Long toUserId;

    @NotBlank(message = "转办原因不能为空")
    private String reason;
}
