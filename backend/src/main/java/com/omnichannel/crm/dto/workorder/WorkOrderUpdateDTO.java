package com.omnichannel.crm.dto.workorder;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class WorkOrderUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "工单ID不能为空")
    private Long id;

    private String title;

    private String category;

    private String type;

    private Integer priority;

    private Integer severity;

    private String description;

    private String attachments;

    private Long customerId;

    private Long contactId;

    private String source;

    private String sourceChannel;

    private Long ownerUserId;

    private Long ownerDeptId;

    private LocalDateTime expectedTime;

    private String slaLevel;

    private String stage;

    private String resolution;

    private String tags;
}
