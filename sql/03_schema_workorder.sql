-- =============================================
-- 工单与多级审批流模块
-- =============================================

USE omnichannel_crm;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS work_order;
CREATE TABLE work_order (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '工单ID',
    order_no        VARCHAR(32)     NOT NULL                   COMMENT '工单编号',
    title           VARCHAR(500)    NOT NULL                   COMMENT '工单标题',
    category        VARCHAR(50)     NOT NULL                   COMMENT '工单分类',
    type            VARCHAR(30)     NOT NULL                   COMMENT '工单类型',
    priority        TINYINT         NOT NULL DEFAULT 2         COMMENT '优先级(1低 2中 3高 4紧急)',
    severity        TINYINT         NOT NULL DEFAULT 2         COMMENT '严重程度(1轻微 2一般 3严重 4致命)',
    description     TEXT            DEFAULT NULL               COMMENT '问题描述',
    attachments     JSON            DEFAULT NULL               COMMENT '附件列表',
    customer_id     BIGINT          NOT NULL                   COMMENT '客户ID',
    contact_id      BIGINT          DEFAULT NULL               COMMENT '联系人ID',
    source          VARCHAR(30)     NOT NULL                   COMMENT '工单来源',
    source_channel  VARCHAR(30)     DEFAULT NULL               COMMENT '来源渠道',
    submit_user_id  BIGINT          NOT NULL                   COMMENT '提交人ID',
    submit_dept_id  BIGINT          NOT NULL                   COMMENT '提交部门ID',
    owner_user_id   BIGINT          DEFAULT NULL               COMMENT '当前处理人ID',
    owner_dept_id   BIGINT          DEFAULT NULL               COMMENT '当前处理部门ID',
    expected_time   DATETIME        DEFAULT NULL               COMMENT '期望完成时间',
    sla_level       VARCHAR(20)     DEFAULT NULL               COMMENT 'SLA等级',
    status          VARCHAR(30)     NOT NULL DEFAULT 'DRAFT'   COMMENT '状态',
    stage           VARCHAR(30)     DEFAULT NULL               COMMENT '处理阶段',
    resolution      TEXT            DEFAULT NULL               COMMENT '解决方案',
    satisfaction    TINYINT         DEFAULT NULL               COMMENT '满意度(1-5星)',
    satisfaction_feedback VARCHAR(2000) DEFAULT NULL          COMMENT '满意度反馈',
    tags            VARCHAR(500)    DEFAULT NULL               COMMENT '标签',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_customer_id (customer_id),
    KEY idx_owner_user_id (owner_user_id),
    KEY idx_status (status),
    KEY idx_create_time (create_time),
    KEY idx_priority (priority),
    KEY idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单主表';

DROP TABLE IF EXISTS work_order_flow;
CREATE TABLE work_order_flow (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '流程ID',
    flow_name       VARCHAR(200)    NOT NULL                   COMMENT '流程名称',
    flow_code       VARCHAR(100)    NOT NULL                   COMMENT '流程编码',
    order_type      VARCHAR(30)     NOT NULL                   COMMENT '适用工单类型',
    version         INT             NOT NULL DEFAULT 1         COMMENT '版本号',
    status          TINYINT         NOT NULL DEFAULT 1         COMMENT '状态(1启用 0停用)',
    flow_config     JSON            NOT NULL                   COMMENT '流程节点配置',
    remark          VARCHAR(500)    DEFAULT NULL               COMMENT '备注',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_flow_code (flow_code, version)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单审批流程定义表';

DROP TABLE IF EXISTS work_order_approval;
CREATE TABLE work_order_approval (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '审批ID',
    work_order_id   BIGINT          NOT NULL                   COMMENT '工单ID',
    flow_id         BIGINT          NOT NULL                   COMMENT '流程定义ID',
    node_id         VARCHAR(100)    NOT NULL                   COMMENT '当前节点ID',
    node_name       VARCHAR(200)    NOT NULL                   COMMENT '当前节点名称',
    node_type       VARCHAR(30)     NOT NULL                   COMMENT '节点类型',
    node_index      INT             NOT NULL                   COMMENT '节点顺序',
    approver_type   VARCHAR(30)     NOT NULL                   COMMENT '审批人类型',
    approver_ids    VARCHAR(1000)   DEFAULT NULL               COMMENT '审批人ID列表',
    current_approver_user_id BIGINT DEFAULT NULL               COMMENT '当前实际审批人',
    parallel_type   VARCHAR(30)     DEFAULT 'SEQUENTIAL'       COMMENT '会签模式',
    pass_count      INT             DEFAULT NULL               COMMENT '通过人数',
    total_count     INT             DEFAULT NULL               COMMENT '总审批人数',
    min_pass_ratio  DECIMAL(5,2)    DEFAULT 1.00               COMMENT '最低通过比例',
    sign_status     VARCHAR(20)     DEFAULT NULL               COMMENT '加签转办状态',
    sign_user_ids   VARCHAR(1000)   DEFAULT NULL               COMMENT '加签人员ID列表',
    transfer_to_user_id BIGINT      DEFAULT NULL               COMMENT '转办给用户ID',
    transfer_reason VARCHAR(500)    DEFAULT NULL               COMMENT '转办原因',
    opinion         VARCHAR(2000)   DEFAULT NULL               COMMENT '审批意见',
    approve_files   JSON            DEFAULT NULL               COMMENT '审批附件',
    action          VARCHAR(20)     DEFAULT NULL               COMMENT '审批动作',
    status          VARCHAR(30)     NOT NULL DEFAULT 'PENDING' COMMENT '状态',
    started_at      DATETIME        NOT NULL                   COMMENT '开始时间',
    completed_at    DATETIME        DEFAULT NULL               COMMENT '完成时间',
    deadline        DATETIME        DEFAULT NULL               COMMENT '截止时间',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_work_order_id (work_order_id),
    KEY idx_status (status),
    KEY idx_current_approver (current_approver_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单审批记录表';

DROP TABLE IF EXISTS work_order_approval_log;
CREATE TABLE work_order_approval_log (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '日志ID',
    work_order_id   BIGINT          NOT NULL                   COMMENT '工单ID',
    approval_id     BIGINT          DEFAULT NULL               COMMENT '审批ID',
    node_id         VARCHAR(100)    DEFAULT NULL               COMMENT '节点ID',
    node_name       VARCHAR(200)    DEFAULT NULL               COMMENT '节点名称',
    operator_user_id BIGINT         NOT NULL                   COMMENT '操作人ID',
    operator_type   VARCHAR(30)     NOT NULL                   COMMENT '操作类型',
    target_user_ids VARCHAR(1000)   DEFAULT NULL               COMMENT '目标用户ID列表',
    action_detail   VARCHAR(2000)   DEFAULT NULL               COMMENT '操作说明',
    opinion         VARCHAR(2000)   DEFAULT NULL               COMMENT '意见内容',
    attachments     JSON            DEFAULT NULL               COMMENT '附件',
    extra_data      JSON            DEFAULT NULL               COMMENT '扩展数据',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_work_order_id (work_order_id),
    KEY idx_operator_user_id (operator_user_id),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单审批轨迹表';

DROP TABLE IF EXISTS work_order_cc;
CREATE TABLE work_order_cc (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT 'ID',
    work_order_id   BIGINT          NOT NULL                   COMMENT '工单ID',
    cc_user_id      BIGINT          NOT NULL                   COMMENT '抄送人ID',
    cc_reason       VARCHAR(500)    DEFAULT NULL               COMMENT '抄送原因',
    is_read         TINYINT         NOT NULL DEFAULT 0         COMMENT '是否已读(1是 0否)',
    read_time       DATETIME        DEFAULT NULL               COMMENT '阅读时间',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_work_order_id (work_order_id),
    KEY idx_cc_user_id (cc_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单抄送表';

DROP TABLE IF EXISTS work_order_comment;
CREATE TABLE work_order_comment (
    id              BIGINT          NOT NULL AUTO_INCREMENT    COMMENT '评论ID',
    work_order_id   BIGINT          NOT NULL                   COMMENT '工单ID',
    content         TEXT            NOT NULL                   COMMENT '评论内容',
    attachments     JSON            DEFAULT NULL               COMMENT '附件',
    reply_to_id     BIGINT          DEFAULT NULL               COMMENT '回复评论ID',
    is_internal     TINYINT         NOT NULL DEFAULT 1         COMMENT '是否内部评论(1内部 0对外)',
    create_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '创建人',
    create_time     DATETIME        NOT NULL                   COMMENT '创建时间',
    update_by       BIGINT          NOT NULL DEFAULT 0         COMMENT '更新人',
    update_time     DATETIME        NOT NULL                   COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0         COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_work_order_id (work_order_id),
    KEY idx_create_by (create_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单评论表';

SET FOREIGN_KEY_CHECKS = 1;
