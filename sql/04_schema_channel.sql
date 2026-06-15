-- =============================================
-- 全渠道消息接入与智能路由模块
-- =============================================

USE omnichannel_crm;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS channel_config;
CREATE TABLE channel_config (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '渠道ID',
    channel_code    VARCHAR(50)     NOT NULL                   COMMENT '渠道编码',
    channel_name    VARCHAR(100)    NOT NULL                   COMMENT '渠道名称',
    channel_type    VARCHAR(30)     NOT NULL                   COMMENT '渠道类型',
    provider        VARCHAR(50)     DEFAULT NULL               COMMENT '服务商',
    config_data     JSON            DEFAULT NULL               COMMENT '渠道配置',
    webhook_url     VARCHAR(500)    DEFAULT NULL               COMMENT 'Webhook地址',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1启用 0停用)',
    is_inbound      TINYINT         NOT NULL DEFAULT 1         COMMENT '是否支持呼入',
    is_outbound     TINYINT         NOT NULL DEFAULT 1         COMMENT '是否支持呼出',
    auto_reply_config JSON          DEFAULT NULL               COMMENT '自动回复配置',
    work_time_config JSON           DEFAULT NULL               COMMENT '工作时间配置',
    sort            INT             NOT NULL DEFAULT 0         COMMENT '排序',
    remark          VARCHAR(500)    DEFAULT NULL               COMMENT '备注',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_channel_code (channel_code),
    KEY idx_channel_type (channel_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='渠道配置表';

DROP TABLE IF EXISTS channel_session;
CREATE TABLE channel_session (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '会话ID',
    session_id      VARCHAR(64)     NOT NULL                   COMMENT '会话唯一标识',
    channel_id      BIGINT          NOT NULL                   COMMENT '渠道ID',
    channel_type    VARCHAR(30)     NOT NULL                   COMMENT '渠道类型',
    channel_user_id VARCHAR(100)    DEFAULT NULL               COMMENT '渠道侧用户ID',
    customer_id     BIGINT          DEFAULT NULL               COMMENT '客户ID',
    subject         VARCHAR(500)    DEFAULT NULL               COMMENT '会话主题',
    first_message   TEXT            DEFAULT NULL               COMMENT '首条消息',
    intent          VARCHAR(100)    DEFAULT NULL               COMMENT '识别意图',
    intent_score    DECIMAL(5,2)    DEFAULT NULL               COMMENT '意图置信度',
    sentiment       DECIMAL(5,2)    DEFAULT NULL               COMMENT '情感评分',
    priority        TINYINT         NOT NULL DEFAULT 2         COMMENT '优先级',
    routing_rule_id BIGINT          DEFAULT NULL               COMMENT '使用的路由规则ID',
    assigned_agent_id BIGINT        DEFAULT NULL               COMMENT '分配坐席ID',
    assigned_group_id BIGINT        DEFAULT NULL               COMMENT '分配技能组ID',
    assign_time     DATETIME        DEFAULT NULL               COMMENT '分配时间',
    accept_time     DATETIME        DEFAULT NULL               COMMENT '接受时间',
    status          VARCHAR(30)     NOT NULL DEFAULT 'QUEUING' COMMENT '状态',
    duration        INT             DEFAULT NULL               COMMENT '会话时长(秒)',
    message_count   INT             NOT NULL DEFAULT 0         COMMENT '消息数',
    satisfaction    TINYINT         DEFAULT NULL               COMMENT '满意度',
    close_type      VARCHAR(30)     DEFAULT NULL               COMMENT '关闭类型',
    close_reason    VARCHAR(500)    DEFAULT NULL               COMMENT '关闭原因',
    start_time      DATETIME        NOT NULL                   COMMENT '开始时间',
    end_time        DATETIME        DEFAULT NULL               COMMENT '结束时间',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_session_id (session_id),
    KEY idx_channel_id (channel_id),
    KEY idx_customer_id (customer_id),
    KEY idx_assigned_agent_id (assigned_agent_id),
    KEY idx_status (status),
    KEY idx_start_time (start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='渠道会话表';

DROP TABLE IF EXISTS channel_message;
CREATE TABLE channel_message (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '消息ID',
    message_id      VARCHAR(64)     NOT NULL                   COMMENT '消息唯一标识',
    session_id      VARCHAR(64)     NOT NULL                   COMMENT '所属会话ID',
    channel_id      BIGINT          NOT NULL                   COMMENT '渠道ID',
    channel_type    VARCHAR(30)     NOT NULL                   COMMENT '渠道类型',
    customer_id     BIGINT          DEFAULT NULL               COMMENT '客户ID',
    direction       TINYINT         NOT NULL                   COMMENT '方向(1客户发 2坐席发 3系统 4机器人)',
    sender_type     TINYINT         NOT NULL                   COMMENT '发送者类型',
    sender_id       VARCHAR(100)    DEFAULT NULL               COMMENT '发送者ID',
    sender_name     VARCHAR(100)    DEFAULT NULL               COMMENT '发送者名称',
    receiver_id     VARCHAR(100)    DEFAULT NULL               COMMENT '接收者ID',
    receiver_name   VARCHAR(100)    DEFAULT NULL               COMMENT '接收者名称',
    message_type    VARCHAR(30)     NOT NULL                   COMMENT '消息类型',
    content         TEXT            DEFAULT NULL               COMMENT '消息内容',
    attachments     JSON            DEFAULT NULL               COMMENT '附件列表',
    extra_data      JSON            DEFAULT NULL               COMMENT '扩展数据',
    intent          VARCHAR(100)    DEFAULT NULL               COMMENT '识别意图',
    intent_score    DECIMAL(5,2)    DEFAULT NULL               COMMENT '意图置信度',
    sentiment       DECIMAL(5,2)    DEFAULT NULL               COMMENT '情感评分',
    reply_to_id     BIGINT          DEFAULT NULL               COMMENT '回复的消息ID',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1成功 2发送中 3失败 4撤回 5删除)',
    fail_reason     VARCHAR(500)    DEFAULT NULL               COMMENT '失败原因',
    is_read         TINYINT         NOT NULL DEFAULT 0         COMMENT '是否已读(1是 0否)',
    read_time       DATETIME        DEFAULT NULL               COMMENT '阅读时间',
    send_time       DATETIME        NOT NULL                   COMMENT '发送时间',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_message_id (message_id),
    KEY idx_session_id (session_id),
    KEY idx_customer_id (customer_id),
    KEY idx_send_time (send_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='渠道消息表';

DROP TABLE IF EXISTS nlu_intent;
CREATE TABLE nlu_intent (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '意图ID',
    intent_code     VARCHAR(50)     NOT NULL                   COMMENT '意图编码',
    intent_name     VARCHAR(100)    NOT NULL                   COMMENT '意图名称',
    description     VARCHAR(500)    DEFAULT NULL               COMMENT '描述',
    training_samples JSON           DEFAULT NULL               COMMENT '训练样本',
    keywords        VARCHAR(1000)   DEFAULT NULL               COMMENT '关键词',
    reply_template  TEXT            DEFAULT NULL               COMMENT '回复模板',
    kb_ids          VARCHAR(1000)   DEFAULT NULL               COMMENT '关联知识库ID',
    suggest_actions JSON            DEFAULT NULL               COMMENT '建议操作',
    priority        INT             NOT NULL DEFAULT 0         COMMENT '优先级',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1启用 0停用)',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_intent_code (intent_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='NLU意图定义表';

DROP TABLE IF EXISTS nlu_knowledge;
CREATE TABLE nlu_knowledge (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '知识ID',
    kb_code         VARCHAR(50)     NOT NULL                   COMMENT '知识库编码',
    category_id     BIGINT          DEFAULT NULL               COMMENT '分类ID',
    question        VARCHAR(500)    NOT NULL                   COMMENT '问题/标题',
    answer          TEXT            NOT NULL                   COMMENT '答案/内容',
    keywords        VARCHAR(1000)   DEFAULT NULL               COMMENT '关键词',
    similar_questions JSON          DEFAULT NULL               COMMENT '相似问题',
    tags            VARCHAR(500)    DEFAULT NULL               COMMENT '标签',
    view_count      INT             NOT NULL DEFAULT 0         COMMENT '浏览次数',
    use_count       INT             NOT NULL DEFAULT 0         COMMENT '使用次数',
    helpful_count   INT             NOT NULL DEFAULT 0         COMMENT '有用次数',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1审核通过 2待审核 3已停用)',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_question (question(200)),
    KEY idx_kb_code (kb_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识库表';

DROP TABLE IF EXISTS routing_rule;
CREATE TABLE routing_rule (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '规则ID',
    rule_name       VARCHAR(200)    NOT NULL                   COMMENT '规则名称',
    rule_code       VARCHAR(100)    NOT NULL                   COMMENT '规则编码',
    channel_type    VARCHAR(30)     DEFAULT NULL               COMMENT '适用渠道类型',
    priority        INT             NOT NULL DEFAULT 0         COMMENT '优先级(越大越高)',
    match_conditions JSON           NOT NULL                   COMMENT '匹配条件',
    routing_type    VARCHAR(30)     NOT NULL                   COMMENT '路由类型',
    routing_targets JSON            DEFAULT NULL               COMMENT '路由目标配置',
    fallback_type   VARCHAR(30)     DEFAULT 'QUEUE'            COMMENT '失败降级策略',
    fallback_config JSON            DEFAULT NULL               COMMENT '降级配置',
    remark          VARCHAR(500)    DEFAULT NULL               COMMENT '备注',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1启用 0停用)',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_rule_code (rule_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='智能路由规则表';

DROP TABLE IF EXISTS skill_group;
CREATE TABLE skill_group (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '技能组ID',
    group_code      VARCHAR(50)     NOT NULL                   COMMENT '技能组编码',
    group_name      VARCHAR(100)    NOT NULL                   COMMENT '技能组名称',
    description     VARCHAR(500)    DEFAULT NULL               COMMENT '描述',
    skills          JSON            DEFAULT NULL               COMMENT '技能列表',
    queue_size      INT             NOT NULL DEFAULT 0         COMMENT '当前排队数',
    max_queue_size  INT             NOT NULL DEFAULT 100       COMMENT '最大排队数',
    queue_timeout   INT             NOT NULL DEFAULT 300       COMMENT '排队超时时间(秒)',
    leader_user_id  BIGINT          DEFAULT NULL               COMMENT '组长ID',
    sort            INT             NOT NULL DEFAULT 0         COMMENT '排序',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1启用 0停用)',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_group_code (group_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='技能组表';

DROP TABLE IF EXISTS skill_group_user;
CREATE TABLE skill_group_user (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT 'ID',
    group_id        BIGINT          NOT NULL                   COMMENT '技能组ID',
    user_id         BIGINT          NOT NULL                   COMMENT '坐席ID',
    skill_level     TINYINT         NOT NULL DEFAULT 3         COMMENT '技能等级(1-5)',
    max_concurrent  INT             NOT NULL DEFAULT 3         COMMENT '最大并发会话数',
    current_count   INT             NOT NULL DEFAULT 0         COMMENT '当前会话数',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1在线 0离线 2忙碌)',
    join_time       DATETIME        NOT NULL                   COMMENT '加入时间',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_group_user (group_id, user_id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='技能组成员表';

DROP TABLE IF EXISTS agent_recommend;
CREATE TABLE agent_recommend (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '推荐ID',
    session_id      VARCHAR(64)     NOT NULL                   COMMENT '会话ID',
    message_id      VARCHAR(64)     DEFAULT NULL               COMMENT '消息ID',
    customer_id     BIGINT          NOT NULL                   COMMENT '客户ID',
    agent_user_id   BIGINT          NOT NULL                   COMMENT '坐席ID',
    recommend_type  VARCHAR(30)     NOT NULL                   COMMENT '推荐类型',
    source          VARCHAR(30)     NOT NULL                   COMMENT '推荐来源',
    content         TEXT            NOT NULL                   COMMENT '推荐内容',
    match_score     DECIMAL(5,2)    DEFAULT NULL               COMMENT '匹配度',
    intent_code     VARCHAR(50)     DEFAULT NULL               COMMENT '关联意图',
    rank            INT             NOT NULL                   COMMENT '排序',
    is_used         TINYINT         NOT NULL DEFAULT 0         COMMENT '是否被采用(1是 0否)',
    use_time        DATETIME        DEFAULT NULL               COMMENT '采用时间',
    is_helpful      TINYINT         DEFAULT NULL               COMMENT '是否有用(1有 0无)',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_session_id (session_id),
    KEY idx_agent_user_id (agent_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='坐席推荐记录表';

SET FOREIGN_KEY_CHECKS = 1;
