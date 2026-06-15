package com.omnichannel.crm.dto.workorder;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class WorkOrderSignDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "审批ID不能为空")
    private Long approvalId;

    @NotBlank(message = "加签类型不能为空")
    private String signType;

    @NotEmpty(message = "加签人员不能为空")
    private List<Long> signUserIds;

    private String reason;
}
