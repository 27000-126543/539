package com.omnichannel.crm.dto.customer;

import com.omnichannel.crm.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class CustomerQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String mobile;

    private String name;

    private Integer level;

    private String source;

    private String lifecycle;

    private Integer status;

    private List<Long> tagIds;

    private String industry;

    private String region;

    private Long ownerId;

    private Long deptId;
}
