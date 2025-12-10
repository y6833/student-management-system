-- 考试难度系数表
CREATE TABLE IF NOT EXISTS `tb_exam_difficulty` (
  `id` varchar(32) NOT NULL COMMENT '记录ID',
  `exam_id` varchar(32) NOT NULL COMMENT '考试ID',
  `subject_id` varchar(32) NOT NULL COMMENT '学科ID',
  `difficulty_coefficient` decimal(5,2) DEFAULT '0.00' COMMENT '难度系数：0-1，越大越难',
  `average_score` decimal(5,2) DEFAULT '0.00' COMMENT '平均分',
  `highest_score` decimal(5,2) DEFAULT '0.00' COMMENT '最高分',
  `lowest_score` decimal(5,2) DEFAULT '0.00' COMMENT '最低分',
  `standard_deviation` decimal(5,2) DEFAULT '0.00' COMMENT '标准差',
  `pass_rate` decimal(5,2) DEFAULT '0.00' COMMENT '及格率',
  `excellent_rate` decimal(5,2) DEFAULT '0.00' COMMENT '优秀率',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_exam_subject` (`exam_id`,`subject_id`),
  KEY `idx_exam_id` (`exam_id`),
  KEY `idx_subject_id` (`subject_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试难度系数表';

-- 试题难度表
CREATE TABLE IF NOT EXISTS `tb_question_difficulty` (
  `id` varchar(32) NOT NULL COMMENT '记录ID',
  `question_id` varchar(32) NOT NULL COMMENT '试题ID',
  `exam_id` varchar(32) NOT NULL COMMENT '考试ID',
  `difficulty_level` decimal(5,2) DEFAULT '0.00' COMMENT '难度级别：0-1，越大越难',
  `correct_rate` decimal(5,2) DEFAULT '0.00' COMMENT '正确率',
  `discrimination` decimal(5,2) DEFAULT '0.00' COMMENT '区分度：-1到1，越大越能区分学生水平',
  `average_time` int(11) DEFAULT '0' COMMENT '平均耗时（秒）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_question_exam` (`question_id`,`exam_id`),
  KEY `idx_question_id` (`question_id`),
  KEY `idx_exam_id` (`exam_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试题难度表';

-- 学生成绩进步表
CREATE TABLE IF NOT EXISTS `tb_student_progress` (
  `id` varchar(32) NOT NULL COMMENT '记录ID',
  `student_id` varchar(32) NOT NULL COMMENT '学生ID',
  `subject_id` varchar(32) NOT NULL COMMENT '学科ID',
  `exam_id_before` varchar(32) NOT NULL COMMENT '前一次考试ID',
  `exam_id_after` varchar(32) NOT NULL COMMENT '后一次考试ID',
  `score_before` decimal(5,2) DEFAULT '0.00' COMMENT '前一次分数',
  `score_after` decimal(5,2) DEFAULT '0.00' COMMENT '后一次分数',
  `progress_value` decimal(5,2) DEFAULT '0.00' COMMENT '进步值',
  `progress_rate` decimal(5,2) DEFAULT '0.00' COMMENT '进步率',
  `rank_before` int(11) DEFAULT '0' COMMENT '前一次排名',
  `rank_after` int(11) DEFAULT '0' COMMENT '后一次排名',
  `rank_change` int(11) DEFAULT '0' COMMENT '排名变化',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_subject_exams` (`student_id`,`subject_id`,`exam_id_before`,`exam_id_after`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_subject_id` (`subject_id`),
  KEY `idx_exam_id_before` (`exam_id_before`),
  KEY `idx_exam_id_after` (`exam_id_after`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生成绩进步表';

-- 成绩分布表
CREATE TABLE IF NOT EXISTS `tb_score_distribution` (
  `id` varchar(32) NOT NULL COMMENT '记录ID',
  `exam_id` varchar(32) NOT NULL COMMENT '考试ID',
  `subject_id` varchar(32) NOT NULL COMMENT '学科ID',
  `class_id` varchar(32) DEFAULT NULL COMMENT '班级ID，为空表示全年级',
  `score_range_min` decimal(5,2) NOT NULL COMMENT '分数范围最小值',
  `score_range_max` decimal(5,2) NOT NULL COMMENT '分数范围最大值',
  `student_count` int(11) DEFAULT '0' COMMENT '学生数量',
  `percentage` decimal(5,2) DEFAULT '0.00' COMMENT '百分比',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_exam_subject_class_range` (`exam_id`,`subject_id`,`class_id`,`score_range_min`,`score_range_max`),
  KEY `idx_exam_id` (`exam_id`),
  KEY `idx_subject_id` (`subject_id`),
  KEY `idx_class_id` (`class_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩分布表';

-- 成绩波动异常记录表
CREATE TABLE IF NOT EXISTS `tb_score_anomaly` (
  `id` varchar(32) NOT NULL COMMENT '记录ID',
  `student_id` varchar(32) NOT NULL COMMENT '学生ID',
  `subject_id` varchar(32) NOT NULL COMMENT '学科ID',
  `exam_id` varchar(32) NOT NULL COMMENT '考试ID',
  `score` decimal(5,2) DEFAULT '0.00' COMMENT '本次分数',
  `expected_score` decimal(5,2) DEFAULT '0.00' COMMENT '预期分数',
  `deviation` decimal(5,2) DEFAULT '0.00' COMMENT '偏差值',
  `deviation_rate` decimal(5,2) DEFAULT '0.00' COMMENT '偏差率',
  `anomaly_type` varchar(20) NOT NULL COMMENT '异常类型：sudden_increase(突增)、sudden_decrease(突降)',
  `is_reviewed` tinyint(1) DEFAULT '0' COMMENT '是否已审核：0-未审核，1-已审核',
  `review_comment` text COMMENT '审核意见',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_subject_exam` (`student_id`,`subject_id`,`exam_id`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_subject_id` (`subject_id`),
  KEY `idx_exam_id` (`exam_id`),
  KEY `idx_anomaly_type` (`anomaly_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩波动异常记录表';

-- 考试质量分析表
CREATE TABLE IF NOT EXISTS `tb_exam_quality` (
  `id` varchar(32) NOT NULL COMMENT '记录ID',
  `exam_id` varchar(32) NOT NULL COMMENT '考试ID',
  `subject_id` varchar(32) NOT NULL COMMENT '学科ID',
  `reliability` decimal(5,2) DEFAULT '0.00' COMMENT '信度：0-1',
  `validity` decimal(5,2) DEFAULT '0.00' COMMENT '效度：0-1',
  `discrimination` decimal(5,2) DEFAULT '0.00' COMMENT '区分度：0-1',
  `difficulty` decimal(5,2) DEFAULT '0.00' COMMENT '难度：0-1',
  `coverage` decimal(5,2) DEFAULT '0.00' COMMENT '知识点覆盖率：0-1',
  `balance` decimal(5,2) DEFAULT '0.00' COMMENT '题型平衡度：0-1',
  `time_appropriateness` decimal(5,2) DEFAULT '0.00' COMMENT '时间适当性：0-1',
  `overall_quality` decimal(5,2) DEFAULT '0.00' COMMENT '整体质量：0-1',
  `analysis_comment` text COMMENT '分析评语',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_exam_subject` (`exam_id`,`subject_id`),
  KEY `idx_exam_id` (`exam_id`),
  KEY `idx_subject_id` (`subject_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试质量分析表';
