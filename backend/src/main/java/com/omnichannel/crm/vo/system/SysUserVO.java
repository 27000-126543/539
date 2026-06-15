package com.omnichannel.crm.vo.system;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SysUserVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String username;

    private String nickname;

    private Long deptId;

    private String deptName;

    private Long postId;

    private String postName;

    private Integer gender;

    private String avatar;

    private String mobile;

    private String email;

    private Integer status;

    private Integer dataScope;

    private String remark;

    private LocalDateTime createTime;

    private List<Long> roleIds;
}
