package com.omnichannel.crm.entity.channel;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("channel_message")
public class ChannelMessage extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long sessionId;

    private String sessionNo;

    private Long channelId;

    private String messageType;

    private String contentType;

    private String content;

    private String mediaUrl;

    private String mediaName;

    private Long mediaSize;

    private String mediaDuration;

    private Integer width;

    private Integer height;

    private String senderType;

    private Long senderId;

    private String senderName;

    private String senderAvatar;

    private String receiverType;

    private Long receiverId;

    private String receiverName;

    private Integer readStatus;

    private LocalDateTime readTime;

    private Integer recallStatus;

    private LocalDateTime recallTime;

    private Long recallBy;

    private String clientMsgId;

    private Long parentMsgId;

    private String quotedContent;

    private Integer recommendFlag;

    private Long recommendId;
}
