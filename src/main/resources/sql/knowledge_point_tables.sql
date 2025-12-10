-- 知识点表
CREATE TABLE IF NOT EXISTS `tb_knowledge_points` (
  `id` varchar(32) NOT NULL COMMENT '知识点ID',
  `name` varchar(100) NOT NULL COMMENT '知识点名称',
  `description` text COMMENT '知识点描述',
  `subject_id` varchar(32) NOT NULL COMMENT '所属学科ID',
  `parent_id` varchar(32) DEFAULT NULL COMMENT '父知识点ID，用于构建知识点层级关系',
  `level` int(11) NOT NULL DEFAULT '1' COMMENT '知识点难度级别：1-5',
  `order_num` int(11) DEFAULT '0' COMMENT '同级知识点的排序',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_subject_id` (`subject_id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识点表';

-- 知识点关联表（用于构建知识点之间的关联关系）
CREATE TABLE IF NOT EXISTS `tb_knowledge_relations` (
  `id` varchar(32) NOT NULL COMMENT '关联ID',
  `source_id` varchar(32) NOT NULL COMMENT '源知识点ID',
  `target_id` varchar(32) NOT NULL COMMENT '目标知识点ID',
  `relation_type` varchar(20) NOT NULL COMMENT '关联类型：prerequisite(前置)、related(相关)、extension(扩展)',
  `weight` decimal(5,2) DEFAULT '1.00' COMMENT '关联权重',
  `description` varchar(255) DEFAULT NULL COMMENT '关联描述',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_source_target` (`source_id`,`target_id`),
  KEY `idx_source_id` (`source_id`),
  KEY `idx_target_id` (`target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识点关联表';

-- 试题知识点关联表（用于关联试题和知识点）
CREATE TABLE IF NOT EXISTS `tb_question_knowledge` (
  `id` varchar(32) NOT NULL COMMENT '关联ID',
  `question_id` varchar(32) NOT NULL COMMENT '试题ID',
  `knowledge_id` varchar(32) NOT NULL COMMENT '知识点ID',
  `weight` decimal(5,2) DEFAULT '1.00' COMMENT '权重（表示该试题对应知识点的覆盖程度）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_question_knowledge` (`question_id`,`knowledge_id`),
  KEY `idx_question_id` (`question_id`),
  KEY `idx_knowledge_id` (`knowledge_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试题知识点关联表';

-- 学生知识点掌握度表
CREATE TABLE IF NOT EXISTS `tb_student_knowledge_mastery` (
  `id` varchar(32) NOT NULL COMMENT '记录ID',
  `student_id` varchar(32) NOT NULL COMMENT '学生ID',
  `knowledge_id` varchar(32) NOT NULL COMMENT '知识点ID',
  `mastery_level` decimal(5,2) DEFAULT '0.00' COMMENT '掌握程度：0-100',
  `last_practice_time` datetime DEFAULT NULL COMMENT '最后练习时间',
  `practice_count` int(11) DEFAULT '0' COMMENT '练习次数',
  `correct_count` int(11) DEFAULT '0' COMMENT '正确次数',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_knowledge` (`student_id`,`knowledge_id`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_knowledge_id` (`knowledge_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生知识点掌握度表';

-- 学生错题表
CREATE TABLE IF NOT EXISTS `tb_student_wrong_questions` (
  `id` varchar(32) NOT NULL COMMENT '记录ID',
  `student_id` varchar(32) NOT NULL COMMENT '学生ID',
  `question_id` varchar(32) NOT NULL COMMENT '试题ID',
  `exam_id` varchar(32) DEFAULT NULL COMMENT '考试ID',
  `wrong_count` int(11) DEFAULT '1' COMMENT '错误次数',
  `last_wrong_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '最后错误时间',
  `last_answer` text COMMENT '最后一次的错误答案',
  `is_resolved` tinyint(1) DEFAULT '0' COMMENT '是否已解决：0-未解决，1-已解决',
  `resolved_time` datetime DEFAULT NULL COMMENT '解决时间',
  `note` text COMMENT '学生笔记',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_question` (`student_id`,`question_id`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_question_id` (`question_id`),
  KEY `idx_exam_id` (`exam_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生错题表';

-- 学科能力表（用于定义各学科的能力维度）
CREATE TABLE IF NOT EXISTS `tb_subject_abilities` (
  `id` varchar(32) NOT NULL COMMENT '能力ID',
  `subject_id` varchar(32) NOT NULL COMMENT '学科ID',
  `name` varchar(50) NOT NULL COMMENT '能力名称',
  `description` text COMMENT '能力描述',
  `weight` decimal(5,2) DEFAULT '1.00' COMMENT '权重',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_subject_id` (`subject_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学科能力表';

-- 知识点能力关联表（用于关联知识点和能力维度）
CREATE TABLE IF NOT EXISTS `tb_knowledge_ability` (
  `id` varchar(32) NOT NULL COMMENT '关联ID',
  `knowledge_id` varchar(32) NOT NULL COMMENT '知识点ID',
  `ability_id` varchar(32) NOT NULL COMMENT '能力ID',
  `weight` decimal(5,2) DEFAULT '1.00' COMMENT '权重',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_knowledge_ability` (`knowledge_id`,`ability_id`),
  KEY `idx_knowledge_id` (`knowledge_id`),
  KEY `idx_ability_id` (`ability_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识点能力关联表';

-- 学生能力水平表
CREATE TABLE IF NOT EXISTS `tb_student_ability_level` (
  `id` varchar(32) NOT NULL COMMENT '记录ID',
  `student_id` varchar(32) NOT NULL COMMENT '学生ID',
  `ability_id` varchar(32) NOT NULL COMMENT '能力ID',
  `level` decimal(5,2) DEFAULT '0.00' COMMENT '能力水平：0-100',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_ability` (`student_id`,`ability_id`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_ability_id` (`ability_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生能力水平表';
