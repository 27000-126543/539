package com.omnichannel.crm.entity.channel;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("channel_session")
public class ChannelSession extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String sessionNo;

    private Long channelId;

    private String channelType;

    private String visitorId;

    private String visitorName;

    private String visitorAvatar;

    private String visitorIp;

    private String visitorProvince;

    private String visitorCity;

    private String visitorDevice;

    private String visitorBrowser;

    private Long skillGroupId;

    private Long agentUserId;

    private String agentName;

    private String status;

    private Integer priority;

    private LocalDateTime assignTime;

    private LocalDateTime acceptTime;

    private LocalDateTime closeTime;

    private Integer queuePosition;

    private Long lastMessageId;

    private String lastMessageContent;

    private LocalDateTime lastMessageTime;

    private Integer unreadCount;

    private String closeReason;

    private String fromPage;

    private String searchKeyword;

    private String remark;
}
