package com.omnichannel.crm.dto.customer;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class CustomerUpdateLevelDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotEmpty(message = "客户ID列表不能为空")
    private List<Long> customerIds;

    private Integer level;

    private Integer status;

    private String lifecycle;
}
