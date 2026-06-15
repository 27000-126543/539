package com.omnichannel.crm.dto.system;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
public class RefreshTokenDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "刷新Token不能为空")
    private String refreshToken;
}
