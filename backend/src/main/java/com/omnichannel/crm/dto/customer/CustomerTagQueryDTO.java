package com.omnichannel.crm.dto.customer;

import com.omnichannel.crm.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CustomerTagQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String tagName;

    private String tagCode;

    private Integer status;

    private Integer type;

    private String category;
}
