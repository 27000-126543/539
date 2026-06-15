package com.omnichannel.crm.dto.workorder;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
public class WorkOrderFlowUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "流程ID不能为空")
    private Long id;

    private String flowName;

    private String orderType;

    private String flowConfig;

    private String remark;

    private Integer status;
}
