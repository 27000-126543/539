package com.omnichannel.crm.dto.customer;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CustomerSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotBlank(message = "客户姓名不能为空")
    private String name;

    private String gender;

    private LocalDate birthday;

    private Integer age;

    private String mobile;

    private String telephone;

    private String email;

    private String wechat;

    private String qq;

    private String idCard;

    private String avatar;

    private Integer level;

    private String lifecycle;

    private Integer status;

    private String source;

    private String industry;

    private String region;

    private String address;

    private String company;

    private String position;

    private BigDecimal totalAmount;

    private Integer orderCount;

    private Long ownerId;

    private String ownerName;

    private Long deptId;

    private String deptName;

    private String remark;
}
