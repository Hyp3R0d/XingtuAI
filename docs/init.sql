-- 星图AI平台数据库初始化脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS xingtuai CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE xingtuai;

-- 用户表
CREATE TABLE t_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    email VARCHAR(100) COMMENT '邮箱',
    points INT DEFAULT 0 COMMENT '积分',
    version INT DEFAULT 0 COMMENT '版本号(乐观锁)',
    role TINYINT DEFAULT 0 COMMENT '角色(0:普通用户,1:管理员)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记(0:未删除,1:已删除)'
) COMMENT='用户表';

-- 用户积分记录表
CREATE TABLE t_user_points_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    points_change DECIMAL(10,2) NOT NULL COMMENT '积分变化(正数为增加，负数为减少)',
    type TINYINT NOT NULL COMMENT '类型(1:充值,2:消费,3:退回)',
    reason VARCHAR(200) COMMENT '原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记(0:未删除,1:已删除)',
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) COMMENT='用户积分记录表';

-- AI任务表
CREATE TABLE t_ai_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '任务ID',
    task_id VARCHAR(50) NOT NULL UNIQUE COMMENT '任务编号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    task_type TINYINT NOT NULL COMMENT '任务类型(1:text2img,2:img2img,3:pose2img,4:upscale,5:text2video,6:img2video)',
    status TINYINT DEFAULT 0 COMMENT '状态(0:PENDING,1:QUEUED,2:RUNNING,3:SUCCESS,4:FAILED,5:CANCELED)',
    priority TINYINT DEFAULT 1 COMMENT '优先级(0:低,1:中,2:高)',
    params JSON COMMENT '参数(JSON格式)',
    result_url VARCHAR(500) COMMENT '结果URL',
    failure_reason VARCHAR(500) COMMENT '失败原因',
    cost_points DECIMAL(10,2) COMMENT '消耗积分',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记(0:未删除,1:已删除)',
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_task_type (task_type),
    INDEX idx_create_time (create_time)
) COMMENT='AI任务表';

-- 工作流模板表
CREATE TABLE t_workflow_template (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '模板ID',
    name VARCHAR(100) NOT NULL COMMENT '模板名称',
    task_type TINYINT NOT NULL COMMENT '任务类型(1:text2img,2:img2img,3:pose2img,4:upscale,5:text2video,6:img2video)',
    template_json JSON COMMENT '模板JSON',
    status TINYINT DEFAULT 1 COMMENT '状态(0:禁用,1:启用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记(0:未删除,1:已删除)',
    INDEX idx_task_type (task_type),
    INDEX idx_status (status)
) COMMENT='工作流模板表';

-- 插入默认管理员用户 (密码为admin123的BCrypt加密)
INSERT INTO t_user (username, password, email, points, role, version) VALUES 
('admin', '$2a$10$N.zY2E9Ls1VQqQFvGg.qCOy7kq.W.Yr4T3Lk8q0s5HvQoQzQzQzQ.', 'admin@xingtuai.com', 10000, 1, 0);

-- 插入示例工作流模板
INSERT INTO t_workflow_template (name, task_type, template_json, status) VALUES 
('基础文生图模板', 1, '{"3": {"inputs": {"seed": 12345,"steps": 20,"cfg": 7.0,"sampler_name": "euler","scheduler": "normal","denoise": 1.0,"model": ["4", 0],"positive": ["6", 0],"negative": ["7", 0],"latent_image": ["5", 0]},"class_type": "KSampler","_meta": {"title": "K采样器"}},"4": {"inputs": {"ckpt_name": "model.safetensors"},"class_type": "CheckpointLoaderSimple","_meta": {"title": "加载检查点"}},"5": {"inputs": {"width": 512,"height": 512,"batch_size": 1},"class_type": "EmptyLatentImage","_meta": {"title": "空潜在图像"}},"6": {"inputs": {"text": "PLACEHOLDER_PROMPT","clip": ["4", 1]},"class_type": "CLIPTextEncode","_meta": {"title": "正面提示词"}},"7": {"inputs": {"text": "PLACEHOLDER_NEGATIVE_PROMPT","clip": ["4", 1]},"class_type": "CLIPTextEncode","_meta": {"title": "负面提示词"}},"8": {"inputs": {"samples": ["3", 0],"vae": ["4", 2]},"class_type": "VAEDecode","_meta": {"title": "VAE解码"}},"9": {"inputs": {"filename_prefix": "ComfyUI","images": ["8", 0]},"class_type": "SaveImage","_meta": {"title": "保存图像"}}}', 1),
('基础图生图模板', 2, '{"1": {"inputs": {"image": "input.png","upload": "image"},"class_type": "LoadImage","_meta": {"title": "加载图像"}},"3": {"inputs": {"seed": 12345,"steps": 20,"cfg": 7.0,"sampler_name": "euler","scheduler": "normal","denoise": 0.7,"model": ["4", 0],"positive": ["6", 0],"negative": ["7", 0],"latent_image": ["10", 0]},"class_type": "KSampler","_meta": {"title": "K采样器"}},"4": {"inputs": {"ckpt_name": "model.safetensors"},"class_type": "CheckpointLoaderSimple","_meta": {"title": "加载检查点"}},"6": {"inputs": {"text": "PLACEHOLDER_PROMPT","clip": ["4", 1]},"class_type": "CLIPTextEncode","_meta": {"title": "正面提示词"}},"7": {"inputs": {"text": "PLACEHOLDER_NEGATIVE_PROMPT","clip": ["4", 1]},"class_type": "CLIPTextEncode","_meta": {"title": "负面提示词"}},"8": {"inputs": {"samples": ["3", 0],"vae": ["4", 2]},"class_type": "VAEDecode","_meta": {"title": "VAE解码"}},"9": {"inputs": {"filename_prefix": "ComfyUI","images": ["8", 0]},"class_type": "SaveImage","_meta": {"title": "保存图像"}},"10": {"inputs": {"pixels": ["1", 0],"vae": ["4", 2]},"class_type": "VAEEncode","_meta": {"title": "VAE编码"}}}', 1);