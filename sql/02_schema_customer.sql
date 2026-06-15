-- =============================================
-- 客户全生命周期管理模块
-- =============================================

USE omnichannel_crm;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS customer;
CREATE TABLE customer (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '客户ID',
    customer_no     VARCHAR(32)     NOT NULL                   COMMENT '客户编号',
    customer_name   VARCHAR(200)    NOT NULL                   COMMENT '客户名称',
    customer_type   TINYINT         NOT NULL DEFAULT 1         COMMENT '客户类型(1个人 2企业)',
    gender          TINYINT         DEFAULT 0                  COMMENT '性别(0未知 1男 2女)',
    age             INT             DEFAULT NULL               COMMENT '年龄',
    birthday        DATE            DEFAULT NULL               COMMENT '生日',
    mobile          VARCHAR(20)     DEFAULT NULL               COMMENT '手机号',
    phone           VARCHAR(20)     DEFAULT NULL               COMMENT '座机',
    email           VARCHAR(100)    DEFAULT NULL               COMMENT '邮箱',
    wechat          VARCHAR(100)    DEFAULT NULL               COMMENT '微信号',
    qq              VARCHAR(20)     DEFAULT NULL               COMMENT 'QQ号',
    level           TINYINT         NOT NULL DEFAULT 1         COMMENT '客户等级(1-5星)',
    source          VARCHAR(50)     DEFAULT NULL               COMMENT '客户来源',
    industry        VARCHAR(100)    DEFAULT NULL               COMMENT '所属行业',
    region          VARCHAR(200)    DEFAULT NULL               COMMENT '所在地区',
    address         VARCHAR(500)    DEFAULT NULL               COMMENT '详细地址',
    identity_card   VARCHAR(50)     DEFAULT NULL               COMMENT '身份证号',
    total_amount    DECIMAL(18,2)   NOT NULL DEFAULT 0         COMMENT '累计消费金额',
    total_orders    INT             NOT NULL DEFAULT 0         COMMENT '累计订单数',
    last_consume_time DATETIME      DEFAULT NULL               COMMENT '最后消费时间',
    first_contact_time DATETIME     DEFAULT NULL               COMMENT '首次接触时间',
    avatar          VARCHAR(500)    DEFAULT NULL               COMMENT '头像URL',
    sentiment_score DECIMAL(5,2)    DEFAULT NULL               COMMENT '情感倾向评分(-1到1)',
    lifecycle_stage VARCHAR(30)     DEFAULT 'POTENTIAL'        COMMENT '生命周期阶段',
    owner_user_id   BIGINT          DEFAULT NULL               COMMENT '负责人ID',
    owner_dept_id   BIGINT          DEFAULT NULL               COMMENT '负责部门ID',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1正常 0冻结)',
    tags            VARCHAR(1000)   DEFAULT NULL               COMMENT '标签(逗号分隔)',
    remark          VARCHAR(1000)   DEFAULT NULL               COMMENT '备注',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_customer_no (customer_no),
    KEY idx_mobile (mobile),
    KEY idx_owner_user_id (owner_user_id),
    KEY idx_owner_dept_id (owner_dept_id),
    KEY idx_level (level),
    KEY idx_lifecycle_stage (lifecycle_stage)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户主表';

DROP TABLE IF EXISTS customer_tag;
CREATE TABLE customer_tag (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '标签ID',
    tag_name        VARCHAR(100)    NOT NULL                   COMMENT '标签名称',
    tag_color       VARCHAR(20)     DEFAULT NULL               COMMENT '标签颜色',
    tag_type        TINYINT         NOT NULL DEFAULT 1         COMMENT '标签类型(1手动 2自动 3系统)',
    rule_config     JSON            DEFAULT NULL               COMMENT '自动标签规则配置',
    user_count      INT             NOT NULL DEFAULT 0         COMMENT '使用人数',
    sort            INT             NOT NULL DEFAULT 0         COMMENT '排序',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1启用 0停用)',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_tag_name (tag_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户标签表';

DROP TABLE IF EXISTS customer_tag_rel;
CREATE TABLE customer_tag_rel (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT 'ID',
    customer_id     BIGINT          NOT NULL                   COMMENT '客户ID',
    tag_id          BIGINT          NOT NULL                   COMMENT '标签ID',
    source_type     TINYINT         NOT NULL DEFAULT 1         COMMENT '来源类型(1手动 2自动 3导入)',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_customer_tag (customer_id, tag_id),
    KEY idx_tag_id (tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户标签关联表';

DROP TABLE IF EXISTS customer_contact;
CREATE TABLE customer_contact (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '联系人ID',
    customer_id     BIGINT          NOT NULL                   COMMENT '客户ID',
    contact_name    VARCHAR(50)     NOT NULL                   COMMENT '联系人姓名',
    position        VARCHAR(100)    DEFAULT NULL               COMMENT '职位',
    gender          TINYINT         DEFAULT 0                  COMMENT '性别(0未知 1男 2女)',
    mobile          VARCHAR(20)     DEFAULT NULL               COMMENT '手机',
    phone           VARCHAR(20)     DEFAULT NULL               COMMENT '座机',
    email           VARCHAR(100)    DEFAULT NULL               COMMENT '邮箱',
    wechat          VARCHAR(100)    DEFAULT NULL               COMMENT '微信号',
    is_primary      TINYINT         NOT NULL DEFAULT 0         COMMENT '是否主要联系人(1是 0否)',
    birthday        DATE            DEFAULT NULL               COMMENT '生日',
    remark          VARCHAR(500)    DEFAULT NULL               COMMENT '备注',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_customer_id (customer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户联系人表';

DROP TABLE IF EXISTS customer_interaction;
CREATE TABLE customer_interaction (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '交互ID',
    interaction_no  VARCHAR(32)     NOT NULL                   COMMENT '交互编号',
    customer_id     BIGINT          NOT NULL                   COMMENT '客户ID',
    channel_type    VARCHAR(30)     NOT NULL                   COMMENT '渠道类型',
    direction       TINYINT         NOT NULL                   COMMENT '方向(1呼入 2呼出)',
    subject         VARCHAR(500)    DEFAULT NULL               COMMENT '主题',
    content         TEXT            DEFAULT NULL               COMMENT '交互内容',
    intent          VARCHAR(100)    DEFAULT NULL               COMMENT '识别意图',
    intent_score    DECIMAL(5,2)    DEFAULT NULL               COMMENT '意图置信度',
    sentiment       DECIMAL(5,2)    DEFAULT NULL               COMMENT '情感评分(-1到1)',
    priority        TINYINT         NOT NULL DEFAULT 2         COMMENT '优先级(1低 2中 3高 4紧急)',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1进行中 2已完成 3已关闭)',
    duration        INT             DEFAULT NULL               COMMENT '持续时长(秒)',
    agent_user_id   BIGINT          DEFAULT NULL               COMMENT '处理坐席ID',
    work_order_id   BIGINT          DEFAULT NULL               COMMENT '关联工单ID',
    start_time      DATETIME        NOT NULL                   COMMENT '开始时间',
    end_time        DATETIME        DEFAULT NULL               COMMENT '结束时间',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_interaction_no (interaction_no),
    KEY idx_customer_id (customer_id),
    KEY idx_channel_type (channel_type),
    KEY idx_agent_user_id (agent_user_id),
    KEY idx_start_time (start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户交互记录表';

DROP TABLE IF EXISTS customer_sentiment;
CREATE TABLE customer_sentiment (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT 'ID',
    customer_id     BIGINT          NOT NULL                   COMMENT '客户ID',
    interaction_id  BIGINT          DEFAULT NULL               COMMENT '关联交互ID',
    sentiment_score DECIMAL(5,2)    NOT NULL                   COMMENT '情感分数(-1到1)',
    sentiment_label VARCHAR(20)     NOT NULL                   COMMENT '情感标签',
    keywords        VARCHAR(500)    DEFAULT NULL               COMMENT '关键词',
    data_source     VARCHAR(30)     NOT NULL                   COMMENT '数据来源',
    analyze_time    DATETIME        NOT NULL                   COMMENT '分析时间',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_customer_id (customer_id),
    KEY idx_analyze_time (analyze_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户情感分析记录表';

DROP TABLE IF EXISTS customer_portrait;
CREATE TABLE customer_portrait (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT 'ID',
    customer_id     BIGINT          NOT NULL                   COMMENT '客户ID',
    portrait_data   JSON            DEFAULT NULL               COMMENT '画像数据',
    preferences     JSON            DEFAULT NULL               COMMENT '偏好分析',
    consume_ability VARCHAR(30)     DEFAULT NULL               COMMENT '消费能力等级',
    churn_risk      DECIMAL(5,2)    DEFAULT NULL               COMMENT '流失风险概率',
    churn_risk_level VARCHAR(20)    DEFAULT NULL               COMMENT '流失风险等级',
    value_score     DECIMAL(5,2)    DEFAULT NULL               COMMENT '客户价值评分',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_customer_id (customer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户画像表';

SET FOREIGN_KEY_CHECKS = 1;
