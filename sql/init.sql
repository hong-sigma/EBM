-- 企业级权限管理后台 - 数据库初始化脚本
CREATE DATABASE IF NOT EXISTS ebm_rbac DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ebm_rbac;

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL COMMENT '用户名',
    password    VARCHAR(100) NOT NULL COMMENT '密码(BCrypt)',
    nickname    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    email       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 0禁用 1正常',
    remark      VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_by   VARCHAR(50)  DEFAULT NULL COMMENT '创建人',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   VARCHAR(50)  DEFAULT NULL COMMENT '更新人',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB COMMENT='系统用户表';

-- 角色表（menu_ids 存储角色已分配菜单ID，逗号分隔）
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    role_name   VARCHAR(50)  NOT NULL COMMENT '角色名称',
    role_key    VARCHAR(50)  NOT NULL COMMENT '角色标识',
    sort        INT          NOT NULL DEFAULT 0 COMMENT '排序',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 0禁用 1正常',
    menu_ids    VARCHAR(2000) DEFAULT NULL COMMENT '菜单ID集合(逗号分隔)',
    remark      VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_by   VARCHAR(50)  DEFAULT NULL COMMENT '创建人',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   VARCHAR(50)  DEFAULT NULL COMMENT '更新人',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_key (role_key)
) ENGINE=InnoDB COMMENT='系统角色表';

-- 用户角色关联表
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id      BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB COMMENT='用户角色关联表';

-- 菜单表（M目录 C菜单 F按钮）
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    parent_id   BIGINT       NOT NULL DEFAULT 0 COMMENT '父菜单ID',
    menu_name   VARCHAR(50)  NOT NULL COMMENT '菜单名称',
    menu_type   CHAR(1)      NOT NULL DEFAULT 'M' COMMENT '类型 M目录 C菜单 F按钮',
    path        VARCHAR(200) DEFAULT NULL COMMENT '路由地址',
    component   VARCHAR(200) DEFAULT NULL COMMENT '组件路径',
    perms       VARCHAR(100) DEFAULT NULL COMMENT '权限标识',
    icon        VARCHAR(100) DEFAULT NULL COMMENT '图标',
    sort        INT          NOT NULL DEFAULT 0 COMMENT '排序',
    visible     TINYINT      NOT NULL DEFAULT 1 COMMENT '是否显示 0否 1是',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 0禁用 1正常',
    remark      VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_by   VARCHAR(50)  DEFAULT NULL COMMENT '创建人',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   VARCHAR(50)  DEFAULT NULL COMMENT '更新人',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='系统菜单表';

-- 操作日志表
DROP TABLE IF EXISTS sys_log;
CREATE TABLE sys_log (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    title       VARCHAR(100)  DEFAULT NULL COMMENT '模块标题',
    business_type TINYINT     DEFAULT 0 COMMENT '业务类型 0其它 1新增 2修改 3删除 4查询 5导出 6导入',
    method      VARCHAR(200)  DEFAULT NULL COMMENT '方法名称',
    request_method VARCHAR(10) DEFAULT NULL COMMENT '请求方式',
    operator_type TINYINT     DEFAULT 0 COMMENT '操作类别 0其它 1后台用户',
    oper_name   VARCHAR(50)   DEFAULT NULL COMMENT '操作人员',
    oper_url    VARCHAR(500)  DEFAULT NULL COMMENT '请求URL',
    oper_ip     VARCHAR(50)   DEFAULT NULL COMMENT '主机地址',
    oper_param  TEXT          DEFAULT NULL COMMENT '请求参数',
    json_result TEXT          DEFAULT NULL COMMENT '返回参数',
    status      TINYINT       DEFAULT 1 COMMENT '操作状态 0失败 1成功',
    error_msg   VARCHAR(2000) DEFAULT NULL COMMENT '错误消息',
    oper_time   DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  cost_time     BIGINT        DEFAULT 0 COMMENT '消耗时间(毫秒)',
    PRIMARY KEY (id),
    KEY idx_oper_time (oper_time)
) ENGINE=InnoDB COMMENT='系统操作日志表';

-- 初始数据：admin / admin123
INSERT INTO sys_user (id, username, password, nickname, status, create_by) VALUES
(1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '超级管理员', 1, 'system');

INSERT INTO sys_role (id, role_name, role_key, sort, status, menu_ids, remark, create_by) VALUES
(1, '超级管理员', 'admin', 1, 1, NULL, '拥有全部权限', 'system'),
(2, '普通用户', 'common', 2, 1, NULL, '普通用户角色', 'system');

INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 菜单数据
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, sort, visible, status) VALUES
(1, 0, '系统管理', 'M', '/system', NULL, NULL, 'Setting', 1, 1, 1),
(2, 1, '用户管理', 'C', 'user', 'system/user/index', 'system:user:list', 'User', 1, 1, 1),
(3, 2, '用户查询', 'F', NULL, NULL, 'system:user:query', NULL, 1, 1, 1),
(4, 2, '用户新增', 'F', NULL, NULL, 'system:user:add', NULL, 2, 1, 1),
(5, 2, '用户修改', 'F', NULL, NULL, 'system:user:edit', NULL, 3, 1, 1),
(6, 2, '用户删除', 'F', NULL, NULL, 'system:user:remove', NULL, 4, 1, 1),
(7, 2, '用户导出', 'F', NULL, NULL, 'system:user:export', NULL, 5, 1, 1),
(8, 2, '用户导入', 'F', NULL, NULL, 'system:user:import', NULL, 6, 1, 1),
(9, 1, '角色管理', 'C', 'role', 'system/role/index', 'system:role:list', 'UserFilled', 2, 1, 1),
(10, 9, '角色查询', 'F', NULL, NULL, 'system:role:query', NULL, 1, 1, 1),
(11, 9, '角色新增', 'F', NULL, NULL, 'system:role:add', NULL, 2, 1, 1),
(12, 9, '角色修改', 'F', NULL, NULL, 'system:role:edit', NULL, 3, 1, 1),
(13, 9, '角色删除', 'F', NULL, NULL, 'system:role:remove', NULL, 4, 1, 1),
(14, 1, '菜单管理', 'C', 'menu', 'system/menu/index', 'system:menu:list', 'Menu', 3, 1, 1),
(15, 14, '菜单查询', 'F', NULL, NULL, 'system:menu:query', NULL, 1, 1, 1),
(16, 14, '菜单新增', 'F', NULL, NULL, 'system:menu:add', NULL, 2, 1, 1),
(17, 14, '菜单修改', 'F', NULL, NULL, 'system:menu:edit', NULL, 3, 1, 1),
(18, 14, '菜单删除', 'F', NULL, NULL, 'system:menu:remove', NULL, 4, 1, 1),
(19, 0, '系统监控', 'M', '/monitor', NULL, NULL, 'Monitor', 2, 1, 1),
(20, 19, '操作日志', 'C', 'log', 'monitor/log/index', 'monitor:log:list', 'Document', 1, 1, 1),
(21, 20, '日志查询', 'F', NULL, NULL, 'monitor:log:query', NULL, 1, 1, 1),
(22, 20, '日志删除', 'F', NULL, NULL, 'monitor:log:remove', NULL, 2, 1, 1),
(23, 0, '文件管理', 'M', '/file', NULL, NULL, 'Folder', 3, 1, 1),
(24, 23, '文件上传', 'C', 'upload', 'file/upload/index', 'file:upload:list', 'Upload', 1, 1, 1),
(25, 24, '文件上传', 'F', NULL, NULL, 'file:upload:add', NULL, 1, 1, 1),
(26, 24, '文件删除', 'F', NULL, NULL, 'file:upload:remove', NULL, 2, 1, 1);

UPDATE sys_role SET menu_ids = '1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26' WHERE id = 1;
