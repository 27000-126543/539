package com.omnichannel.crm.vo.customer;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CustomerContactVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long customerId;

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

    private LocalDateTime createTime;
}
