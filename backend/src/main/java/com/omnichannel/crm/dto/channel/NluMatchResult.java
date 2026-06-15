package com.omnichannel.crm.dto.channel;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

@Data
public class NluMatchResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private boolean matched;

    private String intentCode;

    private String intentName;

    private Double confidence;

    private Map<String, Object> slots;

    private String replyTemplate;

    private String replyContent;
}
