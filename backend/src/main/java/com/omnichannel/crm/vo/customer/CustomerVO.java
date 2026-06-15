package com.omnichannel.crm.vo.customer;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CustomerVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String customerNo;

    private String name;

    private String gender;

    private Integer age;

    private String mobile;

    private String telephone;

    private String email;

    private String wechat;

    private String avatar;

    private Integer level;

    private String levelName;

    private String lifecycle;

    private String lifecycleName;

    private Integer status;

    private String statusName;

    private String source;

    private String sourceName;

    private String industry;

    private String region;

    private String address;

    private String company;

    private String position;

    private BigDecimal totalAmount;

    private Integer orderCount;

    private LocalDateTime lastOrderTime;

    private LocalDateTime lastInteractionTime;

    private Long ownerId;

    private String ownerName;

    private Long deptId;

    private String deptName;

    private String remark;

    private List<CustomerTagVO> tags;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
