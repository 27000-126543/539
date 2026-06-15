package com.omnichannel.crm.dto.workorder;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
public class WorkOrderCloseDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "工单ID不能为空")
    private Long workOrderId;

    @NotBlank(message = "解决方案不能为空")
    private String resolution;
}
