package com.omnichannel.crm.vo.system;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SysMenuVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long parentId;

    private String menuName;

    private String menuType;

    private String path;

    private String component;

    private String perms;

    private String icon;

    private Integer orderNum;

    private Integer visible;

    private Integer status;

    private Integer isFrame;

    private Integer isCache;

    private LocalDateTime createTime;

    private List<SysMenuVO> children;
}
