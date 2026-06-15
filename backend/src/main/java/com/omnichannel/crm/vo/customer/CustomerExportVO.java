package com.omnichannel.crm.vo.customer;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CustomerExportVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ExcelProperty("客户编号")
    private String customerNo;

    @ExcelProperty("客户姓名")
    private String name;

    @ExcelProperty("性别")
    private String gender;

    @ExcelProperty("年龄")
    private Integer age;

    @ExcelProperty("手机号")
    private String mobile;

    @ExcelProperty("电话")
    private String telephone;

    @ExcelProperty("邮箱")
    private String email;

    @ExcelProperty("微信号")
    private String wechat;

    @ExcelProperty("客户等级")
    private String levelName;

    @ExcelProperty("生命周期")
    private String lifecycleName;

    @ExcelProperty("客户状态")
    private String statusName;

    @ExcelProperty("客户来源")
    private String sourceName;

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

    @ExcelProperty("累计消费")
    private BigDecimal totalAmount;

    @ExcelProperty("订单数")
    private Integer orderCount;

    @ExcelProperty("负责人")
    private String ownerName;

    @ExcelProperty("所属部门")
    private String deptName;

    @ExcelProperty("创建时间")
    private LocalDateTime createTime;
}
