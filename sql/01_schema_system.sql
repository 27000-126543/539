-- =============================================
-- 全渠道客户交互管理平台 - 系统权限模块建表脚本
-- MySQL 8.0+
-- =============================================

CREATE DATABASE IF NOT EXISTS omnichannel_crm DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE omnichannel_crm;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS sys_dept;
CREATE TABLE sys_dept (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '部门ID',
    parent_id       BIGINT          NOT NULL DEFAULT 0         COMMENT '父部门ID',
    ancestors       VARCHAR(500)    NOT NULL DEFAULT ''        COMMENT '祖级列表',
    dept_name       VARCHAR(100)    NOT NULL                   COMMENT '部门名称',
    dept_code       VARCHAR(50)     NOT NULL                   COMMENT '部门编码',
    order_num       INT             NOT NULL DEFAULT 0         COMMENT '显示顺序',
    leader          VARCHAR(50)     DEFAULT NULL               COMMENT '负责人',
    phone           VARCHAR(20)     DEFAULT NULL               COMMENT '联系电话',
    email           VARCHAR(100)    DEFAULT NULL               COMMENT '邮箱',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1正常 0停用)',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dept_code (dept_code),
    KEY idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

DROP TABLE IF EXISTS sys_post;
CREATE TABLE sys_post (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '岗位ID',
    post_code       VARCHAR(50)     NOT NULL                   COMMENT '岗位编码',
    post_name       VARCHAR(100)    NOT NULL                   COMMENT '岗位名称',
    order_num       INT             NOT NULL DEFAULT 0         COMMENT '显示顺序',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1正常 0停用)',
    remark          VARCHAR(500)    DEFAULT NULL               COMMENT '备注',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_post_code (post_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='岗位表';

DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '用户ID',
    username        VARCHAR(50)     NOT NULL                   COMMENT '用户名',
    nickname        VARCHAR(50)     NOT NULL                   COMMENT '用户昵称',
    password        VARCHAR(200)    NOT NULL                   COMMENT '密码',
    dept_id         BIGINT          DEFAULT NULL               COMMENT '部门ID',
    post_id         BIGINT          DEFAULT NULL               COMMENT '岗位ID',
    gender          TINYINT         DEFAULT 0                  COMMENT '性别(0未知 1男 2女)',
    avatar          VARCHAR(500)    DEFAULT NULL               COMMENT '头像',
    mobile          VARCHAR(20)     DEFAULT NULL               COMMENT '手机号',
    email           VARCHAR(100)    DEFAULT NULL               COMMENT '邮箱',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1正常 0停用)',
    login_ip        VARCHAR(50)     DEFAULT NULL               COMMENT '最后登录IP',
    login_time      DATETIME        DEFAULT NULL               COMMENT '最后登录时间',
    pwd_update_time DATETIME        DEFAULT NULL               COMMENT '密码最后更新时间',
    data_scope      TINYINT         NOT NULL DEFAULT 1         COMMENT '数据范围(1全部 2本部门及以下 3本部门 4仅本人 5自定义)',
    remark          VARCHAR(500)    DEFAULT NULL               COMMENT '备注',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_dept_id (dept_id),
    KEY idx_mobile (mobile)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '角色ID',
    role_name       VARCHAR(50)     NOT NULL                   COMMENT '角色名称',
    role_code       VARCHAR(50)     NOT NULL                   COMMENT '角色编码',
    role_key        VARCHAR(50)     NOT NULL                   COMMENT '角色标识',
    order_num       INT             NOT NULL DEFAULT 0         COMMENT '显示顺序',
    data_scope      TINYINT         NOT NULL DEFAULT 1         COMMENT '数据范围(1全部 2本部门及以下 3本部门 4仅本人 5自定义)',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1正常 0停用)',
    remark          VARCHAR(500)    DEFAULT NULL               COMMENT '备注',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code),
    UNIQUE KEY uk_role_key (role_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '菜单ID',
    parent_id       BIGINT          NOT NULL DEFAULT 0         COMMENT '父菜单ID',
    menu_name       VARCHAR(50)     NOT NULL                   COMMENT '菜单名称',
    menu_type       CHAR(1)         NOT NULL                   COMMENT '菜单类型(M目录 C菜单 F按钮)',
    path            VARCHAR(200)    DEFAULT NULL               COMMENT '路由地址',
    component       VARCHAR(255)    DEFAULT NULL               COMMENT '组件路径',
    perms           VARCHAR(100)    DEFAULT NULL               COMMENT '权限标识',
    icon            VARCHAR(100)    DEFAULT NULL               COMMENT '图标',
    order_num       INT             NOT NULL DEFAULT 0         COMMENT '显示顺序',
    visible         TINYINT         NOT NULL DEFAULT 1         COMMENT '显示状态(1显示 0隐藏)',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1正常 0停用)',
    is_frame        TINYINT         NOT NULL DEFAULT 0         COMMENT '是否外链(1是 0否)',
    is_cache        TINYINT         NOT NULL DEFAULT 1         COMMENT '是否缓存(1是 0否)',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    user_id         BIGINT          NOT NULL                   COMMENT '用户ID',
    role_id         BIGINT          NOT NULL                   COMMENT '角色ID',
    PRIMARY KEY (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    role_id         BIGINT          NOT NULL                   COMMENT '角色ID',
    menu_id         BIGINT          NOT NULL                   COMMENT '菜单ID',
    PRIMARY KEY (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

DROP TABLE IF EXISTS sys_role_dept;
CREATE TABLE sys_role_dept (
    role_id         BIGINT          NOT NULL                   COMMENT '角色ID',
    dept_id         BIGINT          NOT NULL                   COMMENT '部门ID',
    PRIMARY KEY (role_id, dept_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色部门关联表(数据权限)';

DROP TABLE IF EXISTS sys_dict_type;
CREATE TABLE sys_dict_type (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '字典类型ID',
    dict_name       VARCHAR(100)    NOT NULL                   COMMENT '字典名称',
    dict_type       VARCHAR(100)    NOT NULL                   COMMENT '字典类型',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1正常 0停用)',
    remark          VARCHAR(500)    DEFAULT NULL               COMMENT '备注',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dict_type (dict_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典类型表';

DROP TABLE IF EXISTS sys_dict_data;
CREATE TABLE sys_dict_data (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '字典数据ID',
    dict_type       VARCHAR(100)    NOT NULL                   COMMENT '字典类型',
    dict_label      VARCHAR(200)    NOT NULL                   COMMENT '字典标签',
    dict_value      VARCHAR(200)    NOT NULL                   COMMENT '字典键值',
    list_class      VARCHAR(100)    DEFAULT NULL               COMMENT '样式属性',
    order_num       INT             NOT NULL DEFAULT 0         COMMENT '显示顺序',
    is_default      TINYINT         NOT NULL DEFAULT 0         COMMENT '是否默认(1是 0否)',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1正常 0停用)',
    remark          VARCHAR(500)    DEFAULT NULL               COMMENT '备注',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_dict_type (dict_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典数据表';

DROP TABLE IF EXISTS sys_oper_log;
CREATE TABLE sys_oper_log (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '日志ID',
    title           VARCHAR(100)    DEFAULT NULL               COMMENT '模块标题',
    business_type   VARCHAR(30)     DEFAULT 'OTHER'            COMMENT '业务类型(INSERT UPDATE DELETE OTHER)',
    method          VARCHAR(200)    DEFAULT NULL               COMMENT '方法名称',
    request_method  VARCHAR(10)     DEFAULT NULL               COMMENT '请求方式',
    oper_url        VARCHAR(500)    DEFAULT NULL               COMMENT '请求URL',
    oper_ip         VARCHAR(50)     DEFAULT NULL               COMMENT '操作IP',
    oper_location   VARCHAR(100)    DEFAULT NULL               COMMENT '操作地点',
    oper_param      TEXT            DEFAULT NULL               COMMENT '请求参数',
    json_result     TEXT            DEFAULT NULL               COMMENT '返回参数',
    user_id         BIGINT          DEFAULT NULL               COMMENT '用户ID',
    username        VARCHAR(50)     DEFAULT NULL               COMMENT '用户名',
    dept_id         BIGINT          DEFAULT NULL               COMMENT '部门ID',
    cost_time       BIGINT          DEFAULT NULL               COMMENT '消耗时间(ms)',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1成功 0失败)',
    error_msg       VARCHAR(2000)   DEFAULT NULL               COMMENT '错误消息',
    oper_time       DATETIME        NOT NULL                   COMMENT '操作时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_oper_time (oper_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

DROP TABLE IF EXISTS sys_login_log;
CREATE TABLE sys_login_log (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '访问ID',
    user_id         BIGINT          DEFAULT NULL               COMMENT '用户ID',
    username        VARCHAR(50)     DEFAULT NULL               COMMENT '用户名',
    login_ip        VARCHAR(50)     DEFAULT NULL               COMMENT '登录IP',
    login_location  VARCHAR(100)    DEFAULT NULL               COMMENT '登录地点',
    browser         VARCHAR(50)     DEFAULT NULL               COMMENT '浏览器',
    os              VARCHAR(50)     DEFAULT NULL               COMMENT '操作系统',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '登录状态(1成功 0失败)',
    msg             VARCHAR(1000)   DEFAULT NULL               COMMENT '提示消息',
    login_time      DATETIME        NOT NULL                   COMMENT '登录时间',
    PRIMARY KEY (id),
    KEY idx_login_time (login_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

SET FOREIGN_KEY_CHECKS = 1;
