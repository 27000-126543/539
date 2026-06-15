package com.omnichannel.crm.dto.channel;

import lombok.Data;

import java.io.Serializable;

@Data
public class RoutingContextDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long channelId;

    private String channelType;

    private String visitorProvince;

    private String visitorCity;

    private Long skillGroupId;

    private String intentCode;

    private Integer priority;

    private String text;
}
