package com.omnichannel.crm.dto.customer;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class CustomerBatchTagDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotEmpty(message = "客户ID列表不能为空")
    private List<Long> customerIds;

    @NotEmpty(message = "标签ID列表不能为空")
    private List<Long> tagIds;

    private Integer operationType;
}
