-- ==============================================
-- 实习生-导师任务管理系统 数据库初始化脚本
-- 数据库: MySQL 8.0+
-- 字符集: utf8mb4
-- ==============================================

CREATE DATABASE IF NOT EXISTS task_mgmt DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE task_mgmt;

-- ==============================================
-- 用户表
-- ==============================================
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
  `name` VARCHAR(20) NOT NULL COMMENT '真实姓名',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `role` VARCHAR(20) NOT NULL COMMENT '角色: MENTOR-导师, INTERN-实习生',
  `mentor_id` BIGINT DEFAULT NULL COMMENT '导师ID(实习生关联导师)',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role` (`role`),
  KEY `idx_mentor_id` (`mentor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ==============================================
-- 任务表
-- ==============================================
DROP TABLE IF EXISTS `tasks`;
CREATE TABLE `tasks` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `title` VARCHAR(200) NOT NULL COMMENT '任务标题',
  `description` TEXT COMMENT '任务描述',
  `status` VARCHAR(20) NOT NULL DEFAULT 'TODO' COMMENT '状态: TODO-待办, IN_PROGRESS-进行中, IN_REVIEW-待审核, DONE-已完成, CANCELLED-已取消',
  `priority` VARCHAR(20) NOT NULL DEFAULT 'MEDIUM' COMMENT '优先级: LOW-低, MEDIUM-中, HIGH-高, URGENT-紧急',
  `deadline` DATE DEFAULT NULL COMMENT '截止日期',
  `creator_id` BIGINT NOT NULL COMMENT '创建人ID',
  `assignee_id` BIGINT DEFAULT NULL COMMENT '指派人ID',
  `related_news_url` VARCHAR(500) DEFAULT NULL COMMENT '关联资讯URL',
  `related_news_title` VARCHAR(300) DEFAULT NULL COMMENT '关联资讯标题',
  `tags` VARCHAR(500) DEFAULT NULL COMMENT '标签(逗号分隔)',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_priority` (`priority`),
  KEY `idx_creator_id` (`creator_id`),
  KEY `idx_assignee_id` (`assignee_id`),
  KEY `idx_deadline` (`deadline`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='任务表';

-- ==============================================
-- 任务评论表
-- ==============================================
DROP TABLE IF EXISTS `task_comments`;
CREATE TABLE `task_comments` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `task_id` BIGINT NOT NULL COMMENT '任务ID',
  `user_id` BIGINT NOT NULL COMMENT '评论用户ID',
  `content` TEXT NOT NULL COMMENT '评论内容',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`),
  CONSTRAINT `fk_comment_task` FOREIGN KEY (`task_id`) REFERENCES `tasks` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='任务评论表';

-- ==============================================
-- 状态变更日志表
-- ==============================================
DROP TABLE IF EXISTS `status_change_log`;
CREATE TABLE `status_change_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `task_id` BIGINT NOT NULL COMMENT '任务ID',
  `from_status` VARCHAR(20) DEFAULT NULL COMMENT '原状态',
  `to_status` VARCHAR(20) NOT NULL COMMENT '目标状态',
  `changed_by` BIGINT NOT NULL COMMENT '操作人ID',
  `changed_at` DATETIME NOT NULL COMMENT '变更时间',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`),
  CONSTRAINT `fk_log_task` FOREIGN KEY (`task_id`) REFERENCES `tasks` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='状态变更日志表';

-- ==============================================
-- 初始数据: 创建一个导师和两个实习生
-- ==============================================

-- 密码均为: 123456 (BCrypt加密)
-- $2a$10$N9qo8uLOickgx2ZMRZoMy.MrqJ3Y9F9VZzP2qJ3R5X8F6VZzP2qJ3 (示例，实际需用BCrypt生成)

INSERT INTO `users` (`username`, `password`, `name`, `email`, `phone`, `role`, `mentor_id`) VALUES
('mentor1', '$2a$10$EqKcp1WFKVMKEbLBCPTxOeOZAjLwBJlOvlP8bZPwC4vJhYTKRmSzy', '张导师', 'zhang@example.com', '13800001111', 'MENTOR', NULL),
('intern1', '$2a$10$EqKcp1WFKVMKEbLBCPTxOeOZAjLwBJlOvlP8bZPwC4vJhYTKRmSzy', '李实习生', 'li@example.com', '13800002222', 'INTERN', 1),
('intern2', '$2a$10$EqKcp1WFKVMKEbLBCPTxOeOZAjLwBJlOvlP8bZPwC4vJhYTKRmSzy', '王实习生', 'wang@example.com', '13800003333', 'INTERN', 1);

-- 示例任务数据
INSERT INTO `tasks` (`title`, `description`, `status`, `priority`, `deadline`, `creator_id`, `assignee_id`, `tags`) VALUES
('完成用户模块API开发', '开发用户注册、登录、权限校验相关API接口', 'IN_PROGRESS', 'HIGH', '2024-07-15', 1, 2, '后端,API'),
('编写单元测试', '为用户模块和任务模块编写单元测试', 'TODO', 'MEDIUM', '2024-07-20', 1, 2, '测试'),
('设计数据库ER图', '根据需求设计系统数据库表结构', 'DONE', 'HIGH', '2024-06-30', 1, 3, '数据库,设计'),
('前端页面优化', '优化仪表盘图表展示效果和交互体验', 'IN_REVIEW', 'MEDIUM', '2024-07-10', 1, 3, '前端,优化'),
('部署文档编写', '编写系统部署和运维文档', 'TODO', 'LOW', '2024-07-25', 1, 2, '文档');

-- 示例评论
INSERT INTO `task_comments` (`task_id`, `user_id`, `content`) VALUES
(1, 1, '注意接口规范，参考RESTful设计原则'),
(1, 2, '好的，已经完成注册和登录接口，正在做权限部分'),
(4, 3, '图表交互已优化，请导师审核');
