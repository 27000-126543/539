package com.omnichannel.crm.entity.system;

import com.baomidou.mybatisplus.annotation.TableName;
import com.omnichannel.crm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict_data")
public class SysDictData extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String dictType;

    private String dictLabel;

    private String dictValue;

    private String listClass;

    private Integer orderNum;

    private Integer isDefault;

    private Integer status;

    private String remark;
}
