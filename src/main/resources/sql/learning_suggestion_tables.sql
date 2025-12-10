-- 学习资源表
CREATE TABLE IF NOT EXISTS `tb_learning_resources` (
  `id` varchar(32) NOT NULL COMMENT '资源ID',
  `title` varchar(100) NOT NULL COMMENT '资源标题',
  `description` text COMMENT '资源描述',
  `resource_type` varchar(20) NOT NULL COMMENT '资源类型：video、document、exercise、link等',
  `url` varchar(255) DEFAULT NULL COMMENT '资源URL',
  `file_id` varchar(32) DEFAULT NULL COMMENT '文件ID（关联文件表）',
  `subject_id` varchar(32) NOT NULL COMMENT '学科ID',
  `grade` varchar(20) NOT NULL COMMENT '适用年级',
  `difficulty_level` int(11) DEFAULT '3' COMMENT '难度级别：1-5',
  `duration` int(11) DEFAULT NULL COMMENT '时长（分钟）',
  `author` varchar(50) DEFAULT NULL COMMENT '作者/来源',
  `view_count` int(11) DEFAULT '0' COMMENT '查看次数',
  `rating` decimal(3,1) DEFAULT '0.0' COMMENT '评分：0-5',
  `is_recommended` tinyint(1) DEFAULT '0' COMMENT '是否推荐：0-否，1-是',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_subject_id` (`subject_id`),
  KEY `idx_grade` (`grade`),
  KEY `idx_resource_type` (`resource_type`),
  KEY `idx_difficulty_level` (`difficulty_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习资源表';

-- 资源知识点关联表
CREATE TABLE IF NOT EXISTS `tb_resource_knowledge` (
  `id` varchar(32) NOT NULL COMMENT '关联ID',
  `resource_id` varchar(32) NOT NULL COMMENT '资源ID',
  `knowledge_id` varchar(32) NOT NULL COMMENT '知识点ID',
  `relevance` decimal(5,2) DEFAULT '1.00' COMMENT '相关度：0-1',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_resource_knowledge` (`resource_id`,`knowledge_id`),
  KEY `idx_resource_id` (`resource_id`),
  KEY `idx_knowledge_id` (`knowledge_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资源知识点关联表';

-- 个性化学习计划表
CREATE TABLE IF NOT EXISTS `tb_learning_plans` (
  `id` varchar(32) NOT NULL COMMENT '计划ID',
  `student_id` varchar(32) NOT NULL COMMENT '学生ID',
  `title` varchar(100) NOT NULL COMMENT '计划标题',
  `description` text COMMENT '计划描述',
  `start_date` date NOT NULL COMMENT '开始日期',
  `end_date` date NOT NULL COMMENT '结束日期',
  `subject_ids` varchar(255) DEFAULT NULL COMMENT '涉及学科IDs，逗号分隔',
  `focus_areas` text COMMENT '重点关注领域',
  `goals` text COMMENT '学习目标',
  `status` varchar(20) DEFAULT 'active' COMMENT '状态：draft(草稿)、active(进行中)、completed(已完成)、cancelled(已取消)',
  `completion_rate` decimal(5,2) DEFAULT '0.00' COMMENT '完成率：0-100',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_status` (`status`),
  KEY `idx_date_range` (`start_date`,`end_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='个性化学习计划表';

-- 学习计划项目表
CREATE TABLE IF NOT EXISTS `tb_learning_plan_items` (
  `id` varchar(32) NOT NULL COMMENT '项目ID',
  `plan_id` varchar(32) NOT NULL COMMENT '计划ID',
  `title` varchar(100) NOT NULL COMMENT '项目标题',
  `description` text COMMENT '项目描述',
  `resource_id` varchar(32) DEFAULT NULL COMMENT '关联资源ID',
  `knowledge_id` varchar(32) DEFAULT NULL COMMENT '关联知识点ID',
  `scheduled_date` date DEFAULT NULL COMMENT '计划日期',
  `scheduled_time` time DEFAULT NULL COMMENT '计划时间',
  `duration` int(11) DEFAULT '30' COMMENT '预计时长（分钟）',
  `priority` int(11) DEFAULT '3' COMMENT '优先级：1-5，越大越重要',
  `status` varchar(20) DEFAULT 'pending' COMMENT '状态：pending(待完成)、in_progress(进行中)、completed(已完成)、skipped(已跳过)',
  `completion_time` datetime DEFAULT NULL COMMENT '完成时间',
  `feedback` text COMMENT '反馈',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_plan_id` (`plan_id`),
  KEY `idx_resource_id` (`resource_id`),
  KEY `idx_knowledge_id` (`knowledge_id`),
  KEY `idx_scheduled_date` (`scheduled_date`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习计划项目表';

-- 学习方法建议表
CREATE TABLE IF NOT EXISTS `tb_learning_method_suggestions` (
  `id` varchar(32) NOT NULL COMMENT '建议ID',
  `title` varchar(100) NOT NULL COMMENT '建议标题',
  `content` text NOT NULL COMMENT '建议内容',
  `subject_id` varchar(32) DEFAULT NULL COMMENT '适用学科ID，为空表示通用',
  `knowledge_id` varchar(32) DEFAULT NULL COMMENT '适用知识点ID，为空表示通用',
  `learning_style` varchar(20) DEFAULT NULL COMMENT '适用学习风格：visual(视觉型)、auditory(听觉型)、reading(读写型)、kinesthetic(动觉型)等',
  `difficulty_level` varchar(20) DEFAULT NULL COMMENT '适用难度级别：easy(简单)、medium(中等)、hard(困难)等',
  `tags` varchar(255) DEFAULT NULL COMMENT '标签，逗号分隔',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_subject_id` (`subject_id`),
  KEY `idx_knowledge_id` (`knowledge_id`),
  KEY `idx_learning_style` (`learning_style`),
  KEY `idx_difficulty_level` (`difficulty_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习方法建议表';

-- 学生学习风格表
CREATE TABLE IF NOT EXISTS `tb_student_learning_styles` (
  `id` varchar(32) NOT NULL COMMENT '记录ID',
  `student_id` varchar(32) NOT NULL COMMENT '学生ID',
  `visual_score` decimal(5,2) DEFAULT '0.00' COMMENT '视觉型得分：0-100',
  `auditory_score` decimal(5,2) DEFAULT '0.00' COMMENT '听觉型得分：0-100',
  `reading_score` decimal(5,2) DEFAULT '0.00' COMMENT '读写型得分：0-100',
  `kinesthetic_score` decimal(5,2) DEFAULT '0.00' COMMENT '动觉型得分：0-100',
  `primary_style` varchar(20) DEFAULT NULL COMMENT '主要学习风格',
  `secondary_style` varchar(20) DEFAULT NULL COMMENT '次要学习风格',
  `assessment_date` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '评估日期',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_id` (`student_id`),
  KEY `idx_primary_style` (`primary_style`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生学习风格表';

-- 学习效率记录表
CREATE TABLE IF NOT EXISTS `tb_learning_efficiency` (
  `id` varchar(32) NOT NULL COMMENT '记录ID',
  `student_id` varchar(32) NOT NULL COMMENT '学生ID',
  `subject_id` varchar(32) DEFAULT NULL COMMENT '学科ID，为空表示综合',
  `date` date NOT NULL COMMENT '日期',
  `study_duration` int(11) DEFAULT '0' COMMENT '学习时长（分钟）',
  `task_completed` int(11) DEFAULT '0' COMMENT '完成任务数',
  `efficiency_score` decimal(5,2) DEFAULT '0.00' COMMENT '效率得分：0-100',
  `focus_level` decimal(5,2) DEFAULT '0.00' COMMENT '专注度：0-100',
  `interruption_count` int(11) DEFAULT '0' COMMENT '中断次数',
  `notes` text COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_subject_date` (`student_id`,`subject_id`,`date`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_subject_id` (`subject_id`),
  KEY `idx_date` (`date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习效率记录表';

-- 学习建议记录表
CREATE TABLE IF NOT EXISTS `tb_learning_suggestions` (
  `id` varchar(32) NOT NULL COMMENT '建议ID',
  `student_id` varchar(32) NOT NULL COMMENT '学生ID',
  `title` varchar(100) NOT NULL COMMENT '建议标题',
  `content` text NOT NULL COMMENT '建议内容',
  `suggestion_type` varchar(20) NOT NULL COMMENT '建议类型：weak_point(薄弱环节)、method(学习方法)、resource(学习资源)、plan(学习计划)、review(复习重点)',
  `subject_id` varchar(32) DEFAULT NULL COMMENT '相关学科ID',
  `knowledge_id` varchar(32) DEFAULT NULL COMMENT '相关知识点ID',
  `priority` int(11) DEFAULT '3' COMMENT '优先级：1-5，越大越重要',
  `is_read` tinyint(1) DEFAULT '0' COMMENT '是否已读：0-未读，1-已读',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `is_implemented` tinyint(1) DEFAULT '0' COMMENT '是否已执行：0-未执行，1-已执行',
  `feedback` text COMMENT '学生反馈',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_suggestion_type` (`suggestion_type`),
  KEY `idx_subject_id` (`subject_id`),
  KEY `idx_knowledge_id` (`knowledge_id`),
  KEY `idx_is_read` (`is_read`),
  KEY `idx_is_implemented` (`is_implemented`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习建议记录表';
