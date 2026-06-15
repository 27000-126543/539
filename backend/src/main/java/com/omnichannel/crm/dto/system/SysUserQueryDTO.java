package com.omnichannel.crm.dto.system;

import com.omnichannel.crm.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class SysUserQueryDTO extends PageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    private String username;

    private String nickname;

    private String mobile;

    private Integer status;

    private Long deptId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;
}
