package com.omnichannel.crm.dto.workorder;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

@Data
public class WorkOrderFlowCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "流程名称不能为空")
    private String flowName;

    @NotBlank(message = "流程编码不能为空")
    private String flowCode;

    @NotBlank(message = "适用工单类型不能为空")
    private String orderType;

    @NotBlank(message = "流程配置不能为空")
    private String flowConfig;

    private String remark;
}
