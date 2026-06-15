package com.omnichannel.crm.dto.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
public class CustomerContactSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotNull(message = "客户ID不能为空")
    private Long customerId;

    @NotBlank(message = "联系人姓名不能为空")
    private String name;

    private String gender;

    private String position;

    private String mobile;

    private String telephone;

    private String email;

    private String wechat;

    private String qq;

    private Integer isPrimary;

    private Integer sort;

    private String remark;
}
