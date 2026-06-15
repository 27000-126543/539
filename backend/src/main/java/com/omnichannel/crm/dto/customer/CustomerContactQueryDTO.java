package com.omnichannel.crm.dto.customer;

import com.omnichannel.crm.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CustomerContactQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private Long customerId;

    private String name;

    private String mobile;
}
