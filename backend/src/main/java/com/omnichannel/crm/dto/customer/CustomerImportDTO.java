package com.omnichannel.crm.dto.customer;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class CustomerImportDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ExcelProperty("客户姓名")
    private String name;

    @ExcelProperty("性别")
    private String gender;

    @ExcelProperty("手机号")
    private String mobile;

    @ExcelProperty("电话")
    private String telephone;

    @ExcelProperty("邮箱")
    private String email;

    @ExcelProperty("微信号")
    private String wechat;

    @ExcelProperty("客户等级")
    private Integer level;

    @ExcelProperty("客户来源")
    private String source;

    @ExcelProperty("所属行业")
    private String industry;

    @ExcelProperty("所在地区")
    private String region;

    @ExcelProperty("详细地址")
    private String address;

    @ExcelProperty("公司名称")
    private String company;

    @ExcelProperty("职位")
    private String position;

    @ExcelProperty("负责人")
    private String ownerName;

    @ExcelProperty("备注")
    private String remark;
}
