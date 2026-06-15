-- =============================================
-- 初始化数据脚本
-- 默认管理员账号：admin / admin123
-- =============================================

USE omnichannel_crm;

-- 部门数据
INSERT INTO sys_dept (id, parent_id, ancestors, dept_name, dept_code, order_num, leader, phone, email, status, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 0, '0', '集团总部', 'HQ', 0, '张总', '13800000000', 'hq@omnichannel.com', 1, 0, NOW(), 0, NOW(), 0),
(2, 1, '0,1', '技术部', 'TECH', 1, '李经理', '13800000001', 'tech@omnichannel.com', 1, 0, NOW(), 0, NOW(), 0),
(3, 1, '0,1', '客服部', 'CS', 2, '王经理', '13800000002', 'cs@omnichannel.com', 1, 0, NOW(), 0, NOW(), 0),
(4, 1, '0,1', '市场部', 'MKT', 3, '赵经理', '13800000003', 'mkt@omnichannel.com', 1, 0, NOW(), 0, NOW(), 0),
(5, 3, '0,1,3', '在线客服组', 'CS_ONLINE', 1, '钱组长', '13800000004', 'cs_online@omnichannel.com', 1, 0, NOW(), 0, NOW(), 0),
(6, 3, '0,1,3', '电话客服组', 'CS_PHONE', 2, '孙组长', '13800000005', 'cs_phone@omnichannel.com', 1, 0, NOW(), 0, NOW(), 0),
(7, 2, '0,1,2', '研发组', 'DEV', 1, '周组长', '13800000006', 'dev@omnichannel.com', 1, 0, NOW(), 0, NOW(), 0),
(8, 2, '0,1,2', '运维组', 'OPS', 2, '吴组长', '13800000007', 'ops@omnichannel.com', 1, 0, NOW(), 0, NOW(), 0);

-- 岗位数据
INSERT INTO sys_post (id, post_code, post_name, order_num, status, remark, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'CEO', '首席执行官', 1, 1, 'CEO', 0, NOW(), 0, NOW(), 0),
(2, 'CTO', '技术总监', 2, 1, 'CTO', 0, NOW(), 0, NOW(), 0),
(3, 'DEPT_MANAGER', '部门经理', 3, 1, '部门负责人', 0, NOW(), 0, NOW(), 0),
(4, 'TEAM_LEADER', '组长', 4, 1, '小组负责人', 0, NOW(), 0, NOW(), 0),
(5, 'SENIOR_AGENT', '资深坐席', 5, 1, '高级客服', 0, NOW(), 0, NOW(), 0),
(6, 'AGENT', '客服坐席', 6, 1, '普通坐席', 0, NOW(), 0, NOW(), 0),
(7, 'DEVELOPER', '开发工程师', 7, 1, '研发人员', 0, NOW(), 0, NOW(), 0);

-- 角色数据
INSERT INTO sys_role (id, role_name, role_code, role_key, order_num, data_scope, status, remark, create_by, create_time, update_by, update_time, deleted) VALUES
(1, '超级管理员', 'ROLE_SUPER_ADMIN', 'admin', 1, 1, 1, '拥有所有权限', 0, NOW(), 0, NOW(), 0),
(2, '系统管理员', 'ROLE_ADMIN', 'system', 2, 2, 1, '系统管理权限', 0, NOW(), 0, NOW(), 0),
(3, '客服主管', 'ROLE_CS_MANAGER', 'cs_manager', 3, 2, 1, '客服部门管理', 0, NOW(), 0, NOW(), 0),
(4, '客服坐席', 'ROLE_AGENT', 'agent', 4, 4, 1, '普通客服坐席', 0, NOW(), 0, NOW(), 0),
(5, '市场经理', 'ROLE_MARKETING', 'marketing', 5, 2, 1, '市场营销人员', 0, NOW(), 0, NOW(), 0),
(6, '工单审批人', 'ROLE_APPROVER', 'approver', 6, 3, 1, '工单审批角色', 0, NOW(), 0, NOW(), 0),
(7, '数据分析', 'ROLE_ANALYST', 'analyst', 7, 1, 1, '数据分析权限', 0, NOW(), 0, NOW(), 0);

-- 菜单数据（按层级）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, visible, status, is_frame, is_cache, create_by, create_time, update_by, update_time, deleted) VALUES
-- 一级目录
(1, 0, '系统管理', 'M', '/system', NULL, NULL, 'Setting', 1, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(2, 0, '客户管理', 'M', '/customer', NULL, NULL, 'User', 2, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(3, 0, '工单中心', 'M', '/workorder', NULL, NULL, 'Tickets', 3, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(4, 0, '全渠道客服', 'M', '/channel', NULL, NULL, 'ChatDotRound', 4, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(5, 0, '营销自动化', 'M', '/marketing', NULL, NULL, 'Promotion', 5, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(6, 0, '报表中心', 'M', '/report', NULL, NULL, 'DataAnalysis', 6, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(7, 0, '监控大屏', 'M', '/dashboard', NULL, NULL, 'Monitor', 7, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),

-- 系统管理子菜单
(101, 1, '用户管理', 'C', 'user', 'system/user/index', 'system:user:list', 'User', 1, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(102, 1, '角色管理', 'C', 'role', 'system/role/index', 'system:role:list', 'Avatar', 2, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(103, 1, '菜单管理', 'C', 'menu', 'system/menu/index', 'system:menu:list', 'Menu', 3, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(104, 1, '部门管理', 'C', 'dept', 'system/dept/index', 'system:dept:list', 'OfficeBuilding', 4, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(105, 1, '岗位管理', 'C', 'post', 'system/post/index', 'system:post:list', 'Postcard', 5, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(106, 1, '字典管理', 'C', 'dict', 'system/dict/index', 'system:dict:list', 'Notebook', 6, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(107, 1, '操作日志', 'C', 'operlog', 'monitor/operlog/index', 'system:operlog:list', 'Document', 7, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(108, 1, '登录日志', 'C', 'loginlog', 'monitor/loginlog/index', 'system:loginlog:list', 'Clock', 8, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),

-- 客户管理子菜单
(201, 2, '客户列表', 'C', 'list', 'customer/list/index', 'customer:list', 'User', 1, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(202, 2, '客户标签', 'C', 'tag', 'customer/tag/index', 'customer:tag:list', 'CollectionTag', 2, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(203, 2, '交互记录', 'C', 'interaction', 'customer/interaction/index', 'customer:interaction:list', 'Histroy', 3, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(204, 2, '客户画像', 'C', 'portrait', 'customer/portrait/index', 'customer:portrait:view', 'View', 4, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),

-- 工单中心子菜单
(301, 3, '工单列表', 'C', 'list', 'workorder/list/index', 'workorder:list', 'Tickets', 1, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(302, 3, '待我审批', 'C', 'pending', 'workorder/pending/index', 'workorder:approval:list', 'Warning', 2, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(303, 3, '我发起的', 'C', 'my', 'workorder/my/index', 'workorder:my:list', 'DocumentAdd', 3, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(304, 3, '审批流程配置', 'C', 'flow', 'workorder/flow/index', 'workorder:flow:list', 'Workflow', 4, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),

-- 全渠道客服子菜单
(401, 4, '实时会话', 'C', 'session', 'channel/session/index', 'channel:session:list', 'ChatLineSquare', 1, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(402, 4, '渠道配置', 'C', 'config', 'channel/config/index', 'channel:config:list', 'SetUp', 2, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(403, 4, '智能路由', 'C', 'routing', 'channel/routing/index', 'channel:routing:list', 'Guide', 3, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(404, 4, '技能组管理', 'C', 'skillgroup', 'channel/skillgroup/index', 'channel:skillgroup:list', 'Stamp', 4, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(405, 4, '知识库', 'C', 'knowledge', 'channel/knowledge/index', 'nlu:knowledge:list', 'Files', 5, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(406, 4, '意图管理', 'C', 'intent', 'channel/intent/index', 'nlu:intent:list', 'MagicStick', 6, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),

-- 营销自动化子菜单
(501, 5, '营销活动', 'C', 'campaign', 'marketing/campaign/index', 'marketing:campaign:list', 'Present', 1, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(502, 5, '优惠券管理', 'C', 'coupon', 'marketing/coupon/index', 'marketing:coupon:list', 'Money', 2, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(503, 5, '触发规则', 'C', 'trigger', 'marketing/trigger/index', 'marketing:trigger:list', 'AlarmClock', 3, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(504, 5, 'A/B测试', 'C', 'abtest', 'marketing/abtest/index', 'marketing:abtest:list', 'DataBoard', 4, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),

-- 报表中心子菜单
(601, 6, '坐席报表', 'C', 'agent', 'report/agent/index', 'report:agent:view', 'User', 1, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(602, 6, '渠道报表', 'C', 'channel', 'report/channel/index', 'report:channel:view', 'Histogram', 2, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(603, 6, '工单报表', 'C', 'workorder', 'report/workorder/index', 'report:workorder:view', 'PieChart', 3, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(604, 6, '客户分析', 'C', 'customer', 'report/customer/index', 'report:customer:view', 'TrendCharts', 4, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(605, 6, '营销报表', 'C', 'marketing', 'report/marketing/index', 'report:marketing:view', 'DataLine', 5, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),

-- 监控大屏菜单
(701, 7, '实时监控', 'C', 'dashboard', 'dashboard/realtime/index', 'dashboard:view', 'Monitor', 1, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0);

-- 按钮级权限（用户管理）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, visible, status, is_frame, is_cache, create_by, create_time, update_by, update_time, deleted) VALUES
(1011, 101, '用户查询', 'F', '', '', 'system:user:query', '#', 1, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(1012, 101, '用户新增', 'F', '', '', 'system:user:add', '#', 2, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(1013, 101, '用户修改', 'F', '', '', 'system:user:edit', '#', 3, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(1014, 101, '用户删除', 'F', '', '', 'system:user:remove', '#', 4, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(1015, 101, '用户导出', 'F', '', '', 'system:user:export', '#', 5, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(1016, 101, '重置密码', 'F', '', '', 'system:user:resetPwd', '#', 6, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
-- 角色按钮
(1021, 102, '角色查询', 'F', '', '', 'system:role:query', '#', 1, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(1022, 102, '角色新增', 'F', '', '', 'system:role:add', '#', 2, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(1023, 102, '角色修改', 'F', '', '', 'system:role:edit', '#', 3, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(1024, 102, '角色删除', 'F', '', '', 'system:role:remove', '#', 4, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
-- 工单按钮
(3011, 301, '工单查询', 'F', '', '', 'workorder:query', '#', 1, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(3012, 301, '工单创建', 'F', '', '', 'workorder:add', '#', 2, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(3013, 301, '工单编辑', 'F', '', '', 'workorder:edit', '#', 3, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(3014, 301, '工单删除', 'F', '', '', 'workorder:remove', '#', 4, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(3015, 301, '工单审批', 'F', '', '', 'workorder:approval', '#', 5, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(3016, 301, '工单加签', 'F', '', '', 'workorder:addSign', '#', 6, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0),
(3017, 301, '工单转办', 'F', '', '', 'workorder:transfer', '#', 7, 1, 1, 0, 1, 0, NOW(), 0, NOW(), 0);

-- 超级管理员角色拥有所有菜单
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu;

-- 系统管理员角色（菜单：系统管理全部 + 监控）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2, 1), (2, 101), (2, 1011), (2, 1012), (2, 1013), (2, 1014), (2, 1015), (2, 1016),
(2, 102), (2, 1021), (2, 1022), (2, 1023), (2, 1024),
(2, 103), (2, 104), (2, 105), (2, 106), (2, 107), (2, 108),
(2, 7), (2, 701);

-- 客服主管（客户+工单+渠道+报表）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3, 2), (3, 201), (3, 202), (3, 203), (3, 204),
(3, 3), (3, 301), (3, 3011), (3, 3012), (3, 3013), (3, 3014), (3, 3015), (3, 3016), (3, 3017), (3, 302), (3, 303), (3, 304),
(3, 4), (3, 401), (3, 402), (3, 403), (3, 404), (3, 405), (3, 406),
(3, 6), (3, 601), (3, 602), (3, 603),
(3, 7), (3, 701);

-- 客服坐席（客户查询+工单+实时会话）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(4, 2), (4, 201), (4, 203),
(4, 3), (4, 301), (4, 3011), (4, 3012), (4, 303),
(4, 4), (4, 401), (4, 405);

-- 市场经理（客户+营销+报表）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(5, 2), (5, 201), (5, 202), (5, 204),
(5, 5), (5, 501), (5, 502), (5, 503), (5, 504),
(5, 6), (5, 604), (5, 605);

-- 工单审批人
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(6, 3), (6, 301), (6, 3011), (6, 3015), (6, 302);

-- 数据分析师（全部报表+监控+客户查看）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(7, 2), (7, 201), (7, 204),
(7, 6), (7, 601), (7, 602), (7, 603), (7, 604), (7, 605),
(7, 7), (7, 701);

-- 用户数据（默认密码 admin123，BCrypt 加密）
INSERT INTO sys_user (id, username, nickname, password, dept_id, post_id, gender, avatar, mobile, email, status, data_scope, remark, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'admin', '超级管理员', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 1, 1, 1, '', '13800000000', 'admin@omnichannel.com', 1, 1, '系统默认超级管理员', 0, NOW(), 0, NOW(), 0),
(2, 'system', '系统管理员', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 2, 3, 1, '', '13800000001', 'system@omnichannel.com', 1, 2, '', 1, NOW(), 0, NOW(), 0),
(3, 'cs_manager', '客服主管', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 3, 3, 2, '', '13800000002', 'cs_manager@omnichannel.com', 1, 2, '', 1, NOW(), 0, NOW(), 0),
(4, 'agent001', '张坐席', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 5, 6, 1, '', '13800000003', 'agent001@omnichannel.com', 1, 4, '', 1, NOW(), 0, NOW(), 0),
(5, 'agent002', '李坐席', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 5, 6, 2, '', '13800000004', 'agent002@omnichannel.com', 1, 4, '', 1, NOW(), 0, NOW(), 0),
(6, 'agent003', '王坐席', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 6, 5, 1, '', '13800000005', 'agent003@omnichannel.com', 1, 4, '', 1, NOW(), 0, NOW(), 0),
(7, 'marketing', '市场经理', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 4, 3, 1, '', '13800000006', 'marketing@omnichannel.com', 1, 2, '', 1, NOW(), 0, NOW(), 0),
(8, 'approver', '审批人01', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 1, 4, 2, '', '13800000007', 'approver@omnichannel.com', 1, 3, '', 1, NOW(), 0, NOW(), 0),
(9, 'analyst', '数据分析师', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 2, 7, 1, '', '13800000008', 'analyst@omnichannel.com', 1, 1, '', 1, NOW(), 0, NOW(), 0);

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 4),
(5, 4),
(6, 4),
(7, 5),
(8, 6),
(9, 7),
(3, 6);

-- 角色部门关联（数据权限自定义范围）
INSERT INTO sys_role_dept (role_id, dept_id) VALUES
(6, 3), (6, 4);

-- 字典类型
INSERT INTO sys_dict_type (id, dict_name, dict_type, status, remark, create_by, create_time, update_by, update_time, deleted) VALUES
(1, '用户性别', 'sys_user_sex', 1, '用户性别列表', 0, NOW(), 0, NOW(), 0),
(2, '菜单类型', 'sys_menu_type', 1, '菜单类型列表', 0, NOW(), 0, NOW(), 0),
(3, '系统开关', 'sys_normal_disable', 1, '系统开关列表', 0, NOW(), 0, NOW(), 0),
(4, '工单类型', 'work_order_type', 1, '工单类型列表', 0, NOW(), 0, NOW(), 0),
(5, '工单优先级', 'work_order_priority', 1, '工单优先级', 0, NOW(), 0, NOW(), 0),
(6, '工单状态', 'work_order_status', 1, '工单状态列表', 0, NOW(), 0, NOW(), 0),
(7, '渠道类型', 'channel_type', 1, '渠道类型列表', 0, NOW(), 0, NOW(), 0),
(8, '客户等级', 'customer_level', 1, '客户等级列表', 0, NOW(), 0, NOW(), 0),
(9, '客户类型', 'customer_type', 1, '客户类型', 0, NOW(), 0, NOW(), 0),
(10, '生命周期阶段', 'lifecycle_stage', 1, '客户生命周期阶段', 0, NOW(), 0, NOW(), 0),
(11, '审批动作', 'approval_action', 1, '审批动作', 0, NOW(), 0, NOW(), 0),
(12, '营销活动类型', 'campaign_type', 1, '营销活动类型', 0, NOW(), 0, NOW(), 0),
(13, '优惠券类型', 'coupon_type', 1, '优惠券类型', 0, NOW(), 0, NOW(), 0);

-- 字典数据
INSERT INTO sys_dict_data (id, dict_type, dict_label, dict_value, list_class, order_num, is_default, status, remark, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'sys_user_sex', '男', '1', '', 1, 1, 1, '性别男', 0, NOW(), 0, NOW(), 0),
(2, 'sys_user_sex', '女', '2', '', 2, 0, 1, '性别女', 0, NOW(), 0, NOW(), 0),
(3, 'sys_user_sex', '未知', '0', '', 3, 0, 1, '性别未知', 0, NOW(), 0, NOW(), 0),
(4, 'sys_menu_type', '目录', 'M', '', 1, 1, 1, '目录', 0, NOW(), 0, NOW(), 0),
(5, 'sys_menu_type', '菜单', 'C', '', 2, 0, 1, '菜单', 0, NOW(), 0, NOW(), 0),
(6, 'sys_menu_type', '按钮', 'F', '', 3, 0, 1, '按钮', 0, NOW(), 0, NOW(), 0),
(7, 'sys_normal_disable', '正常', '1', 'primary', 1, 1, 1, '正常状态', 0, NOW(), 0, NOW(), 0),
(8, 'sys_normal_disable', '停用', '0', 'danger', 2, 0, 1, '停用状态', 0, NOW(), 0, NOW(), 0),
(9, 'work_order_type', '服务请求', 'SERVICE', '', 1, 1, 1, '', 0, NOW(), 0, NOW(), 0),
(10, 'work_order_type', '投诉', 'COMPLAINT', '', 2, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(11, 'work_order_type', '咨询', 'CONSULT', '', 3, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(12, 'work_order_type', '建议', 'SUGGESTION', '', 4, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(13, 'work_order_type', '退换货', 'RETURN', '', 5, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(14, 'work_order_priority', '低', '1', 'info', 1, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(15, 'work_order_priority', '中', '2', 'warning', 2, 1, 1, '', 0, NOW(), 0, NOW(), 0),
(16, 'work_order_priority', '高', '3', 'primary', 3, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(17, 'work_order_priority', '紧急', '4', 'danger', 4, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(18, 'work_order_status', '草稿', 'DRAFT', 'info', 1, 1, 1, '', 0, NOW(), 0, NOW(), 0),
(19, 'work_order_status', '待提交', 'PENDING', 'warning', 2, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(20, 'work_order_status', '审批中', 'APPROVING', 'primary', 3, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(21, 'work_order_status', '处理中', 'PROCESSING', '', 4, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(22, 'work_order_status', '已完成', 'COMPLETED', 'success', 5, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(23, 'work_order_status', '已关闭', 'CLOSED', 'info', 6, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(24, 'work_order_status', '已驳回', 'REJECTED', 'danger', 7, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(25, 'channel_type', '电话', 'PHONE', '', 1, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(26, 'channel_type', '邮件', 'EMAIL', '', 2, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(27, 'channel_type', '在线聊天', 'CHAT', '', 3, 1, 1, '', 0, NOW(), 0, NOW(), 0),
(28, 'channel_type', '短信', 'SMS', '', 4, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(29, 'channel_type', '微信', 'WECHAT', '', 5, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(30, 'channel_type', '微博', 'WEIBO', '', 6, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(31, 'channel_type', '抖音', 'DOUYIN', '', 7, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(32, 'channel_type', 'APP', 'APP', '', 8, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(33, 'customer_level', '1星', '1', '', 1, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(34, 'customer_level', '2星', '2', '', 2, 1, 1, '', 0, NOW(), 0, NOW(), 0),
(35, 'customer_level', '3星', '3', '', 3, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(36, 'customer_level', '4星', '4', '', 4, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(37, 'customer_level', '5星', '5', '', 5, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(38, 'customer_type', '个人', '1', '', 1, 1, 1, '', 0, NOW(), 0, NOW(), 0),
(39, 'customer_type', '企业', '2', '', 2, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(40, 'lifecycle_stage', '潜在客户', 'POTENTIAL', '', 1, 1, 1, '', 0, NOW(), 0, NOW(), 0),
(41, 'lifecycle_stage', '意向客户', 'INTENTION', '', 2, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(42, 'lifecycle_stage', '成交客户', 'DEAL', '', 3, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(43, 'lifecycle_stage', '活跃客户', 'ACTIVE', '', 4, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(44, 'lifecycle_stage', '流失预警', 'CHURNED', '', 5, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(45, 'lifecycle_stage', '已流失', 'LOST', '', 6, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(46, 'approval_action', '通过', 'APPROVE', 'success', 1, 1, 1, '', 0, NOW(), 0, NOW(), 0),
(47, 'approval_action', '驳回', 'REJECT', 'danger', 2, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(48, 'approval_action', '加签', 'ADD_SIGN', 'warning', 3, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(49, 'approval_action', '转办', 'TRANSFER', 'primary', 4, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(50, 'approval_action', '委派', 'DELEGATE', 'info', 5, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(51, 'campaign_type', '促销活动', 'PROMOTION', '', 1, 1, 1, '', 0, NOW(), 0, NOW(), 0),
(52, 'campaign_type', '优惠券发放', 'COUPON', '', 2, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(53, 'campaign_type', '问卷调研', 'SURVEY', '', 3, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(54, 'campaign_type', '客户关怀', 'CUSTOMER_CARE', '', 4, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(55, 'campaign_type', '激活召回', 'RE_ENGAGEMENT', '', 5, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(56, 'coupon_type', '代金券', 'CASH', '', 1, 1, 1, '', 0, NOW(), 0, NOW(), 0),
(57, 'coupon_type', '折扣券', 'DISCOUNT', '', 2, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(58, 'coupon_type', '满减券', 'FULL_REDUCTION', '', 3, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(59, 'coupon_type', '运费券', 'SHIPPING', '', 4, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(60, 'coupon_type', '赠品券', 'GIFT', '', 5, 0, 1, '', 0, NOW(), 0, NOW(), 0),
(61, 'coupon_type', '积分券', 'POINTS', '', 6, 0, 1, '', 0, NOW(), 0, NOW(), 0);

-- 初始渠道配置
INSERT INTO channel_config (id, channel_code, channel_name, channel_type, provider, status, is_inbound, is_outbound, sort, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'WEB_CHAT', '网页在线客服', 'CHAT', '自研', 1, 1, 1, 1, 1, NOW(), 0, NOW(), 0),
(2, 'HOTLINE', '客服热线', 'PHONE', '第三方呼叫中心', 1, 1, 1, 2, 1, NOW(), 0, NOW(), 0),
(3, 'OFFICIAL_WECHAT', '官方微信', 'WECHAT', '微信公众号', 1, 1, 1, 3, 1, NOW(), 0, NOW(), 0),
(4, 'SMS_CHANNEL', '短信通道', 'SMS', '阿里云短信', 1, 0, 1, 4, 1, NOW(), 0, NOW(), 0),
(5, 'EMAIL_SERVICE', '邮件服务', 'EMAIL', '企业邮箱', 1, 1, 1, 5, 1, NOW(), 0, NOW(), 0),
(6, 'WEIBO_DM', '微博私信', 'WEIBO', '微博开放平台', 0, 1, 1, 6, 1, NOW(), 0, NOW(), 0),
(7, 'DOUYIN_DM', '抖音私信', 'DOUYIN', '抖音开放平台', 0, 1, 1, 7, 1, NOW(), 0, NOW(), 0);

-- 初始技能组
INSERT INTO skill_group (id, group_code, group_name, description, max_queue_size, queue_timeout, sort, status, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'ALL_SKILL', '全能技能组', '处理所有类型咨询', 200, 600, 1, 1, 1, NOW(), 0, NOW(), 0),
(2, 'PRE_SALES', '售前咨询组', '产品购买前咨询', 100, 300, 2, 1, 1, NOW(), 0, NOW(), 0),
(3, 'AFTER_SALES', '售后服务组', '售后问题处理', 150, 420, 3, 1, 1, NOW(), 0, NOW(), 0),
(4, 'COMPLAINT', '投诉处理组', '客户投诉处理', 50, 180, 4, 1, 1, NOW(), 0, NOW(), 0),
(5, 'VIP_SERVICE', 'VIP专属组', '高级会员服务', 50, 120, 5, 1, 1, NOW(), 0, NOW(), 0);

-- 技能组成员
INSERT INTO skill_group_user (id, group_id, user_id, skill_level, max_concurrent, join_time, create_time) VALUES
(1, 1, 3, 5, 8, NOW(), NOW()),
(2, 2, 4, 3, 3, NOW(), NOW()),
(3, 3, 4, 4, 4, NOW(), NOW()),
(4, 3, 5, 3, 3, NOW(), NOW()),
(5, 4, 5, 4, 2, NOW(), NOW()),
(6, 1, 6, 5, 5, NOW(), NOW()),
(7, 5, 3, 5, 10, NOW(), NOW());

-- 初始客户标签
INSERT INTO customer_tag (id, tag_name, tag_color, tag_type, user_count, sort, status, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'VIP客户', '#f56c6c', 3, 0, 1, 1, 1, NOW(), 0, NOW(), 0),
(2, '高价值', '#e6a23c', 2, 0, 2, 1, 1, NOW(), 0, NOW(), 0),
(3, '潜在流失', '#909399', 2, 0, 3, 1, 1, NOW(), 0, NOW(), 0),
(4, '新注册', '#409EFF', 2, 0, 4, 1, 1, NOW(), 0, NOW(), 0),
(5, '价格敏感', '#67C23A', 1, 0, 5, 1, 1, NOW(), 0, NOW(), 0),
(6, '活动活跃', '#8e44ad', 1, 0, 6, 1, 1, NOW(), 0, NOW(), 0),
(7, '投诉记录', '#c0392b', 3, 0, 7, 1, 1, NOW(), 0, NOW(), 0),
(8, '重要客户', '#d35400', 1, 0, 8, 1, 1, NOW(), 0, NOW(), 0);

-- NLU意图定义
INSERT INTO nlu_intent (id, intent_code, intent_name, description, keywords, reply_template, priority, status, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'QUERY_PRODUCT', '产品咨询', '咨询产品相关信息', '产品,介绍,功能,参数,价格,多少钱', '您好，关于您咨询的产品信息，我将为您详细介绍...', 1, 1, 1, NOW(), 0, NOW(), 0),
(2, 'QUERY_ORDER', '订单查询', '查询订单状态', '订单,物流,发货,到哪了,配送', '您好，请提供您的订单号，我帮您查询最新状态...', 2, 1, 1, NOW(), 0, NOW(), 0),
(3, 'AFTER_SALE', '售后服务', '申请退换货等售后', '退货,换货,退款,售后,维修,保修', '您好，关于您的售后需求，我会尽快为您处理...', 3, 1, 1, NOW(), 0, NOW(), 0),
(4, 'COMPLAINT', '客户投诉', '客户进行投诉', '投诉,不满,差评,垃圾,骗子,态度差', '非常抱歉给您带来了不愉快的体验，您的问题我们会高度重视...', 5, 1, 1, NOW(), 0, NOW(), 0),
(5, 'PAYMENT_HELP', '支付帮助', '支付相关问题', '支付,付款,失败,扣钱,没收到,优惠券', '您好，关于支付问题，以下是常见解决方案...', 2, 1, 1, NOW(), 0, NOW(), 0),
(6, 'ACCOUNT_HELP', '账号问题', '账号注册登录', '注册,登录,密码,账号,忘记,验证码', '您好，账号问题请按以下步骤操作...', 2, 1, 1, NOW(), 0, NOW(), 0),
(7, 'PROMOTION_QUERY', '优惠活动', '咨询促销活动', '活动,优惠,折扣,促销,优惠券,满减', '您好，目前我们正在进行以下活动...', 1, 1, 1, NOW(), 0, NOW(), 0),
(8, 'SHIPPING_QUERY', '配送咨询', '咨询配送政策', '配送,快递,运费,包邮,多久,送达', '您好，关于配送时效和运费...', 1, 1, 1, NOW(), 0, NOW(), 0);

-- 路由规则示例
INSERT INTO routing_rule (id, rule_name, rule_code, channel_type, priority, match_conditions, routing_type, routing_targets, status, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'VIP客户优先路由', 'VIP_ROUTING', NULL, 100,
 '{"conditions":[{"field":"customerLevel","operator":"gte","value":4},{"field":"tags","operator":"contains","value":"VIP客户"}]}',
 'SKILL', '{"groupId":5,"description":"路由到VIP专属技能组"}',
 1, 1, NOW(), 0, NOW(), 0),
(2, '投诉类路由', 'COMPLAINT_ROUTING', NULL, 90,
 '{"conditions":[{"field":"intent","operator":"eq","value":"COMPLAINT"}]}',
 'SKILL', '{"groupId":4,"description":"路由到投诉处理组"}',
 1, 1, NOW(), 0, NOW(), 0),
(3, '售后类路由', 'AFTERSALE_ROUTING', NULL, 80,
 '{"conditions":[{"field":"intent","operator":"eq","value":"AFTER_SALE"}]}',
 'SKILL', '{"groupId":3,"description":"路由到售后服务组"}',
 1, 1, NOW(), 0, NOW(), 0),
(4, '售前类路由', 'PRESALE_ROUTING', NULL, 70,
 '{"conditions":[{"field":"intent","operator":"in","value":["QUERY_PRODUCT","PROMOTION_QUERY","SHIPPING_QUERY"]}]}',
 'SKILL', '{"groupId":2,"description":"路由到售前咨询组"}',
 1, 1, NOW(), 0, NOW(), 0),
(5, '默认轮询路由', 'DEFAULT_ROUND_ROBIN', NULL, 0,
 '{"conditions":[]}',
 'ROUND_ROBIN', '{"groupId":1,"description":"默认全能技能组轮询"}',
 1, 1, NOW(), 0, NOW(), 0);

-- 知识库示例
INSERT INTO nlu_knowledge (id, kb_code, question, answer, keywords, tags, status, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'FAQ', '如何申请退货？', '您好，申请退货请按以下步骤操作：\n1. 进入"我的订单"找到对应订单\n2. 点击"申请售后"选择退货\n3. 填写退货原因并提交\n4. 等待客服审核（通常1-2个工作日）\n5. 审核通过后按地址寄回商品\n6. 我们收到商品后3-5个工作日内完成退款', '退货,退换货,退款流程', '售后,FAQ', 1, 1, NOW(), 0, NOW(), 0),
(2, 'FAQ', '优惠券怎么使用？', '您好，优惠券使用说明：\n1. 下单时在结算页面选择可用优惠券\n2. 每张优惠券有使用门槛和有效期，请留意\n3. 部分特价商品和预售商品不可使用优惠券\n4. 一笔订单只能使用一张优惠券\n5. 优惠券抵扣部分不提供发票', '优惠券,折扣,满减,怎么用', '营销,FAQ', 1, 1, NOW(), 0, NOW(), 0),
(3, 'FAQ', '配送时效是多久？', '您好，配送时效说明：\n- 普通快递：3-5个工作日送达\n- 偏远地区：5-7个工作日\n- 次日达服务：下单后24小时内送达（限部分城市）\n- 预售商品：以页面标注时间为准\n温馨提示：大促期间可能延迟1-2天，请谅解', '快递,配送,几天,多久能到', '物流,FAQ', 1, 1, NOW(), 0, NOW(), 0),
(4, 'FAQ', '忘记密码怎么办？', '您好，找回密码请按以下步骤：\n1. 点击登录页"忘记密码"\n2. 输入注册手机号/邮箱\n3. 接收验证码并验证\n4. 设置新密码并确认\n如遇问题请联系客服热线 400-XXX-XXXX', '密码,忘记,登录不上,重置', '账号,FAQ', 1, 1, NOW(), 0, NOW(), 0);
