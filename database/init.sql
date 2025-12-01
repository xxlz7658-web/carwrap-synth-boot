-- 创建数据库
CREATE DATABASE IF NOT EXISTS carwrap_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE carwrap_db;

-- =============================================
-- 用户表（小程序用户）
-- =============================================
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `openid` VARCHAR(64) DEFAULT NULL COMMENT '微信openid',
    `phone` VARCHAR(11) DEFAULT NULL COMMENT '手机号',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `gender` TINYINT(1) DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_openid` (`openid`) COMMENT '微信openid唯一索引',
    UNIQUE KEY `uk_phone` (`phone`) COMMENT '手机号唯一索引',
    KEY `idx_status` (`status`) COMMENT '状态索引',
    KEY `idx_create_time` (`create_time`) COMMENT '创建时间索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =============================================
-- 管理员表（管理后台）
-- =============================================
CREATE TABLE IF NOT EXISTS `admin` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `phone` VARCHAR(11) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `role` TINYINT(1) DEFAULT 1 COMMENT '角色：0-超级管理员，1-管理员，2-运营',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`) COMMENT '用户名唯一索引',
    KEY `idx_status` (`status`) COMMENT '状态索引',
    KEY `idx_role` (`role`) COMMENT '角色索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

-- =============================================
-- 车衣颜色表
-- =============================================
CREATE TABLE IF NOT EXISTS `car_color` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '颜色ID',
    `color_name` VARCHAR(50) NOT NULL COMMENT '颜色名称',
    `color_code` VARCHAR(20) DEFAULT NULL COMMENT '颜色代码（HEX/RGB）',
    `color_description` TEXT NOT NULL COMMENT '颜色描述（用于AI生成）',
    `preview_image` VARCHAR(255) DEFAULT NULL COMMENT '预览图URL',
    `sort_order` INT DEFAULT 0 COMMENT '排序序号',
    `is_hot` TINYINT(1) DEFAULT 0 COMMENT '是否热门：0-否，1-是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`) COMMENT '状态索引',
    KEY `idx_sort_order` (`sort_order`) COMMENT '排序索引',
    KEY `idx_is_hot` (`is_hot`) COMMENT '热门索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='车衣颜色表';

-- =============================================
-- 贴图位置表
-- =============================================
CREATE TABLE IF NOT EXISTS `texture_position` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '位置ID',
    `position_name` VARCHAR(50) NOT NULL COMMENT '位置名称',
    `position_description` TEXT NOT NULL COMMENT '位置描述（用于AI生成）',
    `preview_image` VARCHAR(255) DEFAULT NULL COMMENT '预览图URL',
    `sort_order` INT DEFAULT 0 COMMENT '排序序号',
    `is_hot` TINYINT(1) DEFAULT 0 COMMENT '是否热门：0-否，1-是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`) COMMENT '状态索引',
    KEY `idx_sort_order` (`sort_order`) COMMENT '排序索引',
    KEY `idx_is_hot` (`is_hot`) COMMENT '热门索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='贴图位置表';

-- =============================================
-- 初始化数据
-- =============================================

-- 初始化管理员账号
INSERT INTO `admin` (`username`, `password`, `real_name`, `role`, `status`) 
VALUES ('admin', '$2a$10$N.ZHi8/L8y3WcqEQw7T9XuUqz5YT5p7g5Q5XqQKzJ5Z5Y5Y5Y5Y5Y', '超级管理员', 0, 1)
ON DUPLICATE KEY UPDATE `username` = `username`;

-- 初始化车衣颜色数据
INSERT INTO `car_color` (`color_name`, `color_code`, `color_description`, `sort_order`, `is_hot`, `status`) VALUES
('哑光战斗灰', '#4A4A4A', '哑光质感的战斗灰色，低调而富有科技感，表面无光泽，呈现出细腻的磨砂质感，给人一种沉稳大气的视觉效果', 1, 1, 1),
('珍珠白', '#F5F5F5', '珍珠白色车漆，带有细腻的珍珠光泽，在阳光下会呈现出柔和的反光效果，纯净优雅，展现高级质感', 2, 1, 1),
('深海蓝', '#003D7A', '深邃的深海蓝色，饱和度高，带有金属光泽，在不同光线下呈现出丰富的蓝色层次，神秘而优雅', 3, 1, 1),
('中国红', '#C8102E', '正红色车漆，鲜艳饱满，具有强烈的视觉冲击力，表面光滑亮泽，展现出热情奔放的气质', 4, 1, 1),
('骑士黑', '#000000', '纯正的骑士黑色，深邃纯粹，高光泽度，表面如镜面般光滑，展现出尊贵神秘的气场', 5, 1, 1),
('香槟金', '#D4AF37', '香槟金色车漆，带有温暖的金属光泽，在阳光下呈现出柔和的金色光芒，奢华而不失优雅', 6, 0, 1),
('天空蓝', '#87CEEB', '清新的天空蓝色，明亮通透，给人以轻快愉悦的感觉，适合展现年轻活力的气质', 7, 0, 1),
('午夜紫', '#2E0854', '深邃的午夜紫色，带有神秘的金属质感，在不同角度呈现紫色到黑色的渐变效果，独特而高贵', 8, 0, 1),
('电光绿', '#39FF14', '鲜艳的电光绿色，高饱和度，具有强烈的荧光效果，极具视觉冲击力和运动感', 9, 0, 1),
('钛金灰', '#5D6D7E', '钛金属质感的灰色，带有细微的金属颗粒闪光，现代感十足，展现科技与工业美学', 10, 0, 1);

-- 初始化贴图位置数据
INSERT INTO `texture_position` (`position_name`, `position_description`, `sort_order`, `is_hot`, `status`) VALUES
('全车车身', '对整个车身进行贴图处理，覆盖从车头到车尾、从车顶到底部的所有车身表面。包括引擎盖、车门、车顶、后备箱、侧裙等所有可见车身部位，形成完整统一的视觉效果。不应包含挡风玻璃、侧窗、后挡风玻璃等玻璃部分。', 1, 1, 1),
('引擎盖', '仅在车辆引擎盖表面贴图，位于车头最前方，向下延伸到挡风玻璃上方约10厘米处为界。贴图应严格限制在引擎盖金属表面，不应超过挡风玻璃的上边界，不应延伸到车头两侧的翼子板。是最常见的局部贴图位置之一。', 2, 1, 1),
('车门', '在车辆前后车门位置贴图，包括左右两侧的车门区域。贴图范围严格限制在车门外壳，不应超过车门的上下边界，不应延伸到车窗玻璃部分。适合对称或连续的图案设计，形成视觉平衡。', 3, 1, 1),
('车顶', '在车辆顶部表面贴图，从车头顶部到车尾的整个屋顶区域。贴图应严格限制在金属车顶，不应延伸到挡风玻璃、侧窗或后挡风玻璃。适合全景式图案或大面积装饰，从上方俯视效果最佳。', 4, 1, 1),
('侧裙', '在车身两侧底部的侧裙位置贴图，沿着车身下沿延伸。贴图应严格限制在侧裙区域，不应超过车身宽度，不应延伸到轮胎或轮毂部分。增加运动感和视觉层次，是展现车身线条的理想选择。', 5, 0, 1),
('前保险杠', '在车辆前保险杠位置贴图，包括前脸下部区域。贴图应严格限制在保险杠表面，不应超过保险杠的上下边界，不应延伸到引擎盖或轮胎。适合小面积装饰或品牌标识展示，增强车头设计感。', 6, 0, 1),
('后保险杠', '在车辆后保险杠位置贴图，包括后部下方区域。贴图应严格限制在保险杠表面，不应超过保险杠的上下边界，不应延伸到后备箱或轮胎。与前保险杠呼应形成整体设计，强化车尾视觉效果。', 7, 0, 1);

-- =============================================
-- 视频描述模板表（管理后台维护）
-- =============================================
CREATE TABLE IF NOT EXISTS `video_prompt` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '模板ID',
    `prompt_name` VARCHAR(100) NOT NULL COMMENT '模板名称',
    `prompt_text` TEXT NOT NULL COMMENT '提示词文本（用于AI生成）',
    `resolution` VARCHAR(20) DEFAULT '1080p' COMMENT '分辨率：720p/1080p',
    `duration` INT DEFAULT 5 COMMENT '视频时长（秒）：5/10',
    `camera_fixed` TINYINT(1) DEFAULT 0 COMMENT '镜头是否固定：0-否，1-是',
    `watermark` TINYINT(1) DEFAULT 1 COMMENT '是否添加水印：0-否，1-是',
    `preview_image` VARCHAR(255) DEFAULT NULL COMMENT '预览图URL',
    `sort_order` INT DEFAULT 0 COMMENT '排序序号',
    `is_hot` TINYINT(1) DEFAULT 0 COMMENT '是否热门：0-否，1-是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`) COMMENT '状态索引',
    KEY `idx_sort_order` (`sort_order`) COMMENT '排序索引',
    KEY `idx_is_hot` (`is_hot`) COMMENT '热门索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='视频描述模板表';

-- =============================================
-- 视频生成记录表
-- =============================================
CREATE TABLE IF NOT EXISTS `video_generation` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
    `prompt_id` BIGINT(20) DEFAULT NULL COMMENT '使用的模板ID',
    `task_id` VARCHAR(100) DEFAULT NULL COMMENT '豆包任务ID',
    `source_image` VARCHAR(500) NOT NULL COMMENT '原始图片URL',
    `prompt_text` TEXT NOT NULL COMMENT '实际使用的提示词',
    `video_url` VARCHAR(500) DEFAULT NULL COMMENT '生成的视频URL',
    `thumbnail_url` VARCHAR(500) DEFAULT NULL COMMENT '视频缩略图URL',
    `resolution` VARCHAR(20) DEFAULT '1080p' COMMENT '分辨率',
    `duration` INT DEFAULT 5 COMMENT '视频时长（秒）',
    `generation_status` TINYINT(1) DEFAULT 0 COMMENT '生成状态：0-处理中，1-成功，2-失败',
    `error_message` VARCHAR(500) DEFAULT NULL COMMENT '错误信息',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`) COMMENT '用户ID索引',
    KEY `idx_task_id` (`task_id`) COMMENT '任务ID索引',
    KEY `idx_generation_status` (`generation_status`) COMMENT '生成状态索引',
    KEY `idx_create_time` (`create_time`) COMMENT '创建时间索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='视频生成记录表';

-- =============================================
-- 图片生成历史表
-- =============================================
CREATE TABLE IF NOT EXISTS `image_generation` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
    `color_id` BIGINT(20) DEFAULT NULL COMMENT '使用的颜色ID',
    `position_id` BIGINT(20) DEFAULT NULL COMMENT '使用的位置ID',
    `source_image` VARCHAR(500) NOT NULL COMMENT '原始图片URL',
    `result_image` VARCHAR(500) NOT NULL COMMENT '生成的图片URL',
    `operation_type` TINYINT(1) DEFAULT 0 COMMENT '操作类型：0-换色，1-贴图',
    `color_name` VARCHAR(50) DEFAULT NULL COMMENT '颜色名称',
    `position_name` VARCHAR(50) DEFAULT NULL COMMENT '位置名称',
    `texture_image` VARCHAR(500) DEFAULT NULL COMMENT '贴图图案URL（仅贴图类型）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`) COMMENT '用户ID索引',
    KEY `idx_operation_type` (`operation_type`) COMMENT '操作类型索引',
    KEY `idx_create_time` (`create_time`) COMMENT '创建时间索引',
    KEY `idx_color_id` (`color_id`) COMMENT '颜色ID索引',
    KEY `idx_position_id` (`position_id`) COMMENT '位置ID索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图片生成历史表';

-- 初始化视频描述模板数据
INSERT INTO `video_prompt` (`prompt_name`, `prompt_text`, `resolution`, `duration`, `camera_fixed`, `watermark`, `sort_order`, `is_hot`, `status`) VALUES
('城市街道穿梭', '汽车在繁华的城市街道上行驶，霓虹灯光闪烁，高楼大厦倒影在车身上，展现都市夜景的魅力', '1080p', 5, 0, 1, 1, 1, 1),
('海滨公路驰骋', '汽车沿着海滨公路行驶，阳光明媚，海浪拍打礁石，展现自由驰骋的快感', '1080p', 5, 0, 1, 2, 1, 1),
('山间蜿蜒前行', '汽车在山间蜿蜒的公路上行驶，两侧是郁郁葱葱的树林，远处是连绵的山峰', '1080p', 5, 0, 1, 3, 1, 1),
('360度环绕展示', '镜头围绕静止的汽车360度旋转，展示车身各个角度的细节和光泽', '1080p', 5, 0, 1, 4, 1, 1),
('雨中行驶', '汽车在雨中行驶，雨滴落在车身上，路面倒影着车灯的光芒，氛围感十足', '1080p', 5, 0, 1, 5, 0, 1),
('日落剪影', '汽车停在开阔地带，夕阳西下，金色阳光洒在车身上，形成美丽的剪影效果', '1080p', 5, 1, 1, 6, 0, 1),
('隧道光影', '汽车穿越隧道，灯光在车身上形成流动的光影效果，科技感十足', '1080p', 5, 0, 1, 7, 0, 1);
SELECT '数据库初始化完成！' AS message;
SELECT '默认管理员账号：admin' AS username;
SELECT '默认密码：admin123' AS password;
SELECT '已初始化10种车衣颜色' AS colors;
SELECT '已初始化7种贴图位置' AS positions;
SELECT '已初始化7种视频描述模板' AS video_prompts;

