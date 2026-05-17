-- NextGen-AI-Starter 数据库初始化脚本
-- 时间戳字段统一使用 gmt_created / gmt_modified

CREATE DATABASE IF NOT EXISTS nextgen_ai DEFAULT CHARSET utf8mb4;

USE nextgen_ai;

-- ---------------------------------------------------------------------------
-- 用户表
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS ai_user (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    username      VARCHAR(64)     NOT NULL COMMENT '用户名',
    nickname      VARCHAR(128)    DEFAULT NULL COMMENT '昵称',
    avatar_url    VARCHAR(512)    DEFAULT NULL COMMENT '头像地址',
    status        TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：1-正常 0-禁用',
    gmt_created   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    gmt_modified  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ---------------------------------------------------------------------------
-- 对话记录表
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS ai_chat_record (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id          BIGINT UNSIGNED DEFAULT NULL COMMENT '用户 ID（匿名对话可为空）',
    conversation_id  VARCHAR(64)     NOT NULL COMMENT '会话 ID',
    prompt           TEXT            NOT NULL COMMENT '用户提问',
    ai_response      MEDIUMTEXT      DEFAULT NULL COMMENT 'AI 完整回复',
    gmt_created      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    gmt_modified     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_conversation_id (conversation_id),
    KEY idx_gmt_created (gmt_created)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对话记录表';
