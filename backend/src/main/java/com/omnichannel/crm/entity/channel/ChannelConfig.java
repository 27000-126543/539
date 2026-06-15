package com.omnichannel.crm.entity.channel;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("channel_config")
public class ChannelConfig extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String channelCode;

    private String channelName;

    private String channelType;

    private String appId;

    private String appSecret;

    private String token;

    private String encodingAesKey;

    private String webhookUrl;

    private String callbackUrl;

    private Integer enabled;

    private String remark;
}
