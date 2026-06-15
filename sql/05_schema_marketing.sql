-- =============================================
-- 营销自动化与数据分析模块
-- =============================================

USE omnichannel_crm;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS marketing_campaign;
CREATE TABLE marketing_campaign (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '活动ID',
    campaign_code   VARCHAR(50)     NOT NULL                   COMMENT '活动编码',
    campaign_name   VARCHAR(200)    NOT NULL                   COMMENT '活动名称',
    campaign_type   VARCHAR(30)     NOT NULL                   COMMENT '活动类型',
    objective       VARCHAR(500)    DEFAULT NULL               COMMENT '活动目标',
    channels        JSON            DEFAULT NULL               COMMENT '使用渠道',
    target_segment  JSON            DEFAULT NULL               COMMENT '目标人群定义',
    exclude_segment JSON            DEFAULT NULL               COMMENT '排除人群',
    content_config  JSON            DEFAULT NULL               COMMENT '内容配置',
    trigger_type    VARCHAR(30)     NOT NULL DEFAULT 'MANUAL'  COMMENT '触发方式',
    trigger_config  JSON            DEFAULT NULL               COMMENT '触发配置',
    start_time      DATETIME        NOT NULL                   COMMENT '开始时间',
    end_time        DATETIME        NOT NULL                   COMMENT '结束时间',
    ab_test_enabled TINYINT         NOT NULL DEFAULT 0         COMMENT '是否开启A/B测试(1是 0否)',
    ab_test_config  JSON            DEFAULT NULL               COMMENT 'A/B测试配置',
    budget          DECIMAL(18,2)   DEFAULT NULL               COMMENT '预算',
    owner_user_id   BIGINT          DEFAULT NULL               COMMENT '负责人ID',
    status          VARCHAR(30)     NOT NULL DEFAULT 'DRAFT'   COMMENT '状态',
    tags            VARCHAR(500)    DEFAULT NULL               COMMENT '标签',
    remark          VARCHAR(1000)   DEFAULT NULL               COMMENT '备注',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_campaign_code (campaign_code),
    KEY idx_status (status),
    KEY idx_start_time (start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='营销活动表';

DROP TABLE IF EXISTS marketing_campaign_stat;
CREATE TABLE marketing_campaign_stat (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT 'ID',
    campaign_id     BIGINT          NOT NULL                   COMMENT '活动ID',
    stat_date       DATE            NOT NULL                   COMMENT '统计日期',
    target_count    INT             NOT NULL DEFAULT 0         COMMENT '目标人数',
    sent_count      INT             NOT NULL DEFAULT 0         COMMENT '发送人数',
    delivered_count INT             NOT NULL DEFAULT 0         COMMENT '送达人数',
    open_count      INT             NOT NULL DEFAULT 0         COMMENT '打开人数',
    click_count     INT             NOT NULL DEFAULT 0         COMMENT '点击人数',
    conversion_count INT            NOT NULL DEFAULT 0         COMMENT '转化人数',
    response_count  INT             NOT NULL DEFAULT 0         COMMENT '响应人数',
    revenue         DECIMAL(18,2)   NOT NULL DEFAULT 0         COMMENT '产生营收',
    cost            DECIMAL(18,2)   NOT NULL DEFAULT 0         COMMENT '产生成本',
    ab_group        VARCHAR(30)     DEFAULT NULL               COMMENT 'A/B测试分组',
    extra_stats     JSON            DEFAULT NULL               COMMENT '扩展统计',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_campaign_date (campaign_id, stat_date, ab_group)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='营销活动统计表';

DROP TABLE IF EXISTS marketing_coupon;
CREATE TABLE marketing_coupon (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '优惠券ID',
    coupon_code     VARCHAR(50)     NOT NULL                   COMMENT '券编码',
    coupon_name     VARCHAR(200)    NOT NULL                   COMMENT '券名称',
    coupon_type     VARCHAR(30)     NOT NULL                   COMMENT '券类型',
    face_value      DECIMAL(18,2)   NOT NULL DEFAULT 0         COMMENT '面值/折扣值',
    discount_rate   DECIMAL(5,2)    DEFAULT NULL               COMMENT '折扣率(0-1)',
    min_order_amount DECIMAL(18,2)  NOT NULL DEFAULT 0         COMMENT '最低使用金额',
    deduct_limit    DECIMAL(18,2)   DEFAULT NULL               COMMENT '最高优惠上限',
    total_count     INT             NOT NULL DEFAULT 0         COMMENT '发放总量',
    issued_count    INT             NOT NULL DEFAULT 0         COMMENT '已发放数量',
    used_count      INT             NOT NULL DEFAULT 0         COMMENT '已使用数量',
    per_user_limit  INT             NOT NULL DEFAULT 1         COMMENT '每人限领数量',
    applicable_scope VARCHAR(30)    NOT NULL DEFAULT 'ALL'     COMMENT '适用范围',
    valid_type      VARCHAR(20)     NOT NULL DEFAULT 'DURATION' COMMENT '有效期类型',
    valid_start     DATETIME        DEFAULT NULL               COMMENT '有效期开始',
    valid_end       DATETIME        DEFAULT NULL               COMMENT '有效期结束',
    valid_days      INT             DEFAULT NULL               COMMENT '领取后有效天数',
    campaign_id     BIGINT          DEFAULT NULL               COMMENT '所属活动ID',
    can_transfer    TINYINT         NOT NULL DEFAULT 0         COMMENT '是否可转赠',
    can_stack       TINYINT         NOT NULL DEFAULT 0         COMMENT '是否可叠加',
    usage_rules     VARCHAR(1000)   DEFAULT NULL               COMMENT '使用规则',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1启用 0停用)',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_coupon_code (coupon_code),
    KEY idx_campaign_id (campaign_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

DROP TABLE IF EXISTS marketing_coupon_user;
CREATE TABLE marketing_coupon_user (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT 'ID',
    coupon_id       BIGINT          NOT NULL                   COMMENT '券ID',
    coupon_instance_code VARCHAR(64) NOT NULL                  COMMENT '券实例编码',
    customer_id     BIGINT          NOT NULL                   COMMENT '客户ID',
    source_type     VARCHAR(30)     NOT NULL                   COMMENT '来源',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1未使用 2已使用 3已过期 4已冻结)',
    obtain_time     DATETIME        NOT NULL                   COMMENT '获取时间',
    valid_start     DATETIME        NOT NULL                   COMMENT '有效期开始',
    valid_end       DATETIME        NOT NULL                   COMMENT '有效期结束',
    used_time       DATETIME        DEFAULT NULL               COMMENT '使用时间',
    used_order_id   BIGINT          DEFAULT NULL               COMMENT '使用订单ID',
    used_amount     DECIMAL(18,2)   DEFAULT NULL               COMMENT '实际优惠金额',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_instance_code (coupon_instance_code),
    KEY idx_coupon_id (coupon_id),
    KEY idx_customer_id (customer_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户优惠券表';

DROP TABLE IF EXISTS marketing_trigger;
CREATE TABLE marketing_trigger (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '触发器ID',
    trigger_code    VARCHAR(50)     NOT NULL                   COMMENT '触发器编码',
    trigger_name    VARCHAR(200)    NOT NULL                   COMMENT '触发器名称',
    trigger_type    VARCHAR(30)     NOT NULL                   COMMENT '触发事件类型',
    trigger_event   VARCHAR(50)     NOT NULL                   COMMENT '触发事件',
    event_condition JSON            DEFAULT NULL               COMMENT '事件条件',
    actions         JSON            NOT NULL                   COMMENT '执行动作列表',
    delay_config    JSON            DEFAULT NULL               COMMENT '延迟执行配置',
    is_repeatable   TINYINT         NOT NULL DEFAULT 0         COMMENT '是否可重复触发(1是 0否)',
    max_trigger_count INT           DEFAULT NULL               COMMENT '最大触发次数',
    cool_down_minutes INT           DEFAULT NULL               COMMENT '冷却时间(分钟)',
    priority        INT             NOT NULL DEFAULT 0         COMMENT '优先级',
    campaign_id     BIGINT          DEFAULT NULL               COMMENT '关联活动ID',
    remark          VARCHAR(500)    DEFAULT NULL               COMMENT '备注',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1启用 0停用)',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_trigger_code (trigger_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='营销触发规则表';

DROP TABLE IF EXISTS marketing_trigger_log;
CREATE TABLE marketing_trigger_log (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT 'ID',
    trigger_id      BIGINT          NOT NULL                   COMMENT '触发器ID',
    customer_id     BIGINT          NOT NULL                   COMMENT '触发客户ID',
    event_data      JSON            DEFAULT NULL               COMMENT '触发事件数据',
    action_results  JSON            DEFAULT NULL               COMMENT '动作执行结果',
    batch_id        VARCHAR(64)     DEFAULT NULL               COMMENT '执行批次ID',
    status          TINYINT         NOT NULL                   COMMENT '状态(1成功 2失败 3部分成功)',
    error_msg       VARCHAR(1000)   DEFAULT NULL               COMMENT '错误信息',
    trigger_time    DATETIME        NOT NULL                   COMMENT '触发时间',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_trigger_id (trigger_id),
    KEY idx_customer_id (customer_id),
    KEY idx_trigger_time (trigger_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='营销触发日志表';

DROP TABLE IF EXISTS marketing_ab_test;
CREATE TABLE marketing_ab_test (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '测试ID',
    test_code       VARCHAR(50)     NOT NULL                   COMMENT '测试编码',
    test_name       VARCHAR(200)    NOT NULL                   COMMENT '测试名称',
    campaign_id     BIGINT          NOT NULL                   COMMENT '关联活动ID',
    test_metric     VARCHAR(50)     NOT NULL                   COMMENT '评估指标',
    variants        JSON            NOT NULL                   COMMENT '测试变体配置',
    traffic_split   JSON            NOT NULL                   COMMENT '流量分配配置',
    significance_level DECIMAL(5,2) DEFAULT 0.95               COMMENT '显著性水平',
    start_time      DATETIME        NOT NULL                   COMMENT '开始时间',
    end_time        DATETIME        DEFAULT NULL               COMMENT '结束时间',
    winner_variant  VARCHAR(50)     DEFAULT NULL               COMMENT '获胜变体',
    status          VARCHAR(30)     NOT NULL DEFAULT 'DRAFT'   COMMENT '状态',
    conclusion      TEXT            DEFAULT NULL               COMMENT '测试结论',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_test_code (test_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='A/B测试表';

DROP TABLE IF EXISTS stat_overview;
CREATE TABLE stat_overview (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT 'ID',
    stat_date       DATE            NOT NULL                   COMMENT '统计日期',
    stat_dimension  VARCHAR(30)     NOT NULL                   COMMENT '统计维度',
    dimension_value VARCHAR(100)    DEFAULT NULL               COMMENT '维度值',
    total_sessions  INT             NOT NULL DEFAULT 0         COMMENT '总会话数',
    total_messages  INT             NOT NULL DEFAULT 0         COMMENT '总消息数',
    total_workorders INT            NOT NULL DEFAULT 0         COMMENT '总工单数',
    total_customers INT             NOT NULL DEFAULT 0         COMMENT '总客户数',
    new_customers   INT             NOT NULL DEFAULT 0         COMMENT '新增客户数',
    avg_response_time INT           DEFAULT NULL               COMMENT '平均响应时间(秒)',
    avg_handle_time INT             DEFAULT NULL               COMMENT '平均处理时长(秒)',
    satisfaction_score DECIMAL(5,2) DEFAULT NULL               COMMENT '满意度评分',
    resolution_rate DECIMAL(5,2)    DEFAULT NULL               COMMENT '首次解决率(%)',
    churn_count     INT             NOT NULL DEFAULT 0         COMMENT '流失客户数',
    conversion_count INT            NOT NULL DEFAULT 0         COMMENT '转化数',
    extra_data      JSON            DEFAULT NULL               COMMENT '扩展数据',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_stat_dimension (stat_date, stat_dimension, dimension_value)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='综合统计表';

DROP TABLE IF EXISTS stat_channel_daily;
CREATE TABLE stat_channel_daily (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT 'ID',
    stat_date       DATE            NOT NULL                   COMMENT '统计日期',
    channel_type    VARCHAR(30)     NOT NULL                   COMMENT '渠道类型',
    channel_id      BIGINT          DEFAULT NULL               COMMENT '渠道ID',
    inbound_count   INT             NOT NULL DEFAULT 0         COMMENT '呼入数量',
    outbound_count  INT             NOT NULL DEFAULT 0         COMMENT '呼出数量',
    queuing_count   INT             NOT NULL DEFAULT 0         COMMENT '排队数量',
    avg_queuing_time INT            DEFAULT NULL               COMMENT '平均排队时长(秒)',
    avg_response_time INT           DEFAULT NULL               COMMENT '平均响应时长(秒)',
    avg_handle_time INT             DEFAULT NULL               COMMENT '平均处理时长(秒)',
    completed_count INT             NOT NULL DEFAULT 0         COMMENT '已完成会话数',
    transferred_count INT           NOT NULL DEFAULT 0         COMMENT '转接会话数',
    timeout_count   INT             NOT NULL DEFAULT 0         COMMENT '超时会话数',
    satisfaction_score DECIMAL(5,2) DEFAULT NULL               COMMENT '满意度评分',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_channel_date (stat_date, channel_type, channel_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='渠道日统计表';

DROP TABLE IF EXISTS stat_agent_daily;
CREATE TABLE stat_agent_daily (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT 'ID',
    stat_date       DATE            NOT NULL                   COMMENT '统计日期',
    user_id         BIGINT          NOT NULL                   COMMENT '坐席ID',
    dept_id         BIGINT          DEFAULT NULL               COMMENT '部门ID',
    login_duration  INT             NOT NULL DEFAULT 0         COMMENT '登录时长(秒)',
    busy_duration   INT             NOT NULL DEFAULT 0         COMMENT '忙碌时长(秒)',
    idle_duration   INT             NOT NULL DEFAULT 0         COMMENT '空闲时长(秒)',
    rest_duration   INT             NOT NULL DEFAULT 0         COMMENT '小休时长(秒)',
    handled_sessions INT            NOT NULL DEFAULT 0         COMMENT '处理会话数',
    handled_messages INT            NOT NULL DEFAULT 0         COMMENT '处理消息数',
    avg_first_response INT          DEFAULT NULL               COMMENT '平均首次响应(秒)',
    avg_response_time INT           DEFAULT NULL               COMMENT '平均响应时长(秒)',
    avg_handle_time INT             DEFAULT NULL               COMMENT '平均处理时长(秒)',
    satisfaction_score DECIMAL(5,2) DEFAULT NULL               COMMENT '满意度评分',
    evaluation_count INT            NOT NULL DEFAULT 0         COMMENT '评价数',
    transferred_out INT             NOT NULL DEFAULT 0         COMMENT '转出会话数',
    transferred_in  INT             NOT NULL DEFAULT 0         COMMENT '转入会话数',
    resolution_count INT            NOT NULL DEFAULT 0         COMMENT '直接解决数',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_agent_date (stat_date, user_id),
    KEY idx_dept_id (dept_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='坐席日统计表';

DROP TABLE IF EXISTS stat_workorder_daily;
CREATE TABLE stat_workorder_daily (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT 'ID',
    stat_date       DATE            NOT NULL                   COMMENT '统计日期',
    stat_dimension  VARCHAR(30)     NOT NULL                   COMMENT '统计维度',
    dimension_value VARCHAR(100)    DEFAULT NULL               COMMENT '维度值',
    created_count   INT             NOT NULL DEFAULT 0         COMMENT '新增工单数',
    completed_count INT             NOT NULL DEFAULT 0         COMMENT '已完工单数',
    closed_count    INT             NOT NULL DEFAULT 0         COMMENT '已关闭工单数',
    rejected_count  INT             NOT NULL DEFAULT 0         COMMENT '已驳回工单数',
    processing_count INT            NOT NULL DEFAULT 0         COMMENT '处理中工单数',
    overdue_count   INT             NOT NULL DEFAULT 0         COMMENT '超时工单数',
    avg_handle_duration INT         DEFAULT NULL               COMMENT '平均处理时长(小时)',
    avg_approval_duration INT       DEFAULT NULL               COMMENT '平均审批时长(小时)',
    first_resolution_rate DECIMAL(5,2) DEFAULT NULL           COMMENT '一次性解决率(%)',
    satisfaction_score DECIMAL(5,2) DEFAULT NULL              COMMENT '满意度评分',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_workorder_stat (stat_date, stat_dimension, dimension_value)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单日统计表';

SET FOREIGN_KEY_CHECKS = 1;
