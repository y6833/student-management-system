-- AI辅导会话表
CREATE TABLE IF NOT EXISTS `tb_ai_tutoring` (
  `id` varchar(32) NOT NULL COMMENT '会话ID',
  `student_id` varchar(32) NOT NULL COMMENT '学生ID',
  `title` varchar(100) NOT NULL COMMENT '会话标题',
  `subject_id` varchar(32) DEFAULT NULL COMMENT '学科ID',
  `knowledge_point_id` varchar(32) DEFAULT NULL COMMENT '知识点ID',
  `status` varchar(20) NOT NULL DEFAULT 'active' COMMENT '会话状态：active(进行中)、completed(已完成)',
  `type` varchar(30) NOT NULL DEFAULT 'general' COMMENT '会话类型：homework_help(作业辅导)、concept_explanation(概念讲解)、exam_preparation(考试准备)、problem_solving(解题辅导)、general(通用辅导)',
  `summary` text DEFAULT NULL COMMENT '会话摘要',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `last_message_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最后一条消息时间',
  `message_count` int(11) NOT NULL DEFAULT 0 COMMENT '消息数量',
  PRIMARY KEY (`id`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_subject_id` (`subject_id`),
  KEY `idx_status` (`status`),
  KEY `idx_type` (`type`),
  KEY `idx_last_message_time` (`last_message_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI辅导会话表';

-- AI辅导消息表
CREATE TABLE IF NOT EXISTS `tb_ai_tutoring_message` (
  `id` varchar(32) NOT NULL COMMENT '消息ID',
  `tutoring_id` varchar(32) NOT NULL COMMENT '会话ID',
  `role` varchar(20) NOT NULL COMMENT '发送者角色：user(用户)、assistant(AI助手)',
  `content` text NOT NULL COMMENT '消息内容',
  `type` varchar(20) NOT NULL DEFAULT 'text' COMMENT '消息类型：text(文本)、image(图片)、file(文件)',
  `file_url` varchar(255) DEFAULT NULL COMMENT '文件URL',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `has_code` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否包含代码',
  `has_formula` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否包含公式',
  `is_read` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否已读',
  `sequence` int(11) NOT NULL COMMENT '消息序号',
  PRIMARY KEY (`id`),
  KEY `idx_tutoring_id` (`tutoring_id`),
  KEY `idx_role` (`role`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_sequence` (`sequence`),
  CONSTRAINT `fk_message_tutoring` FOREIGN KEY (`tutoring_id`) REFERENCES `tb_ai_tutoring` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI辅导消息表';

-- 插入测试数据
INSERT INTO `tb_ai_tutoring` (`id`, `student_id`, `title`, `subject_id`, `knowledge_point_id`, `status`, `type`, `summary`, `create_time`, `update_time`, `last_message_time`, `message_count`)
VALUES
('a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6', '20210101', '数学函数问题辅导', '数学', NULL, 'active', 'homework_help', '讨论了二次函数的性质和图像特点', NOW(), NOW(), NOW(), 3),
('b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7', '20210101', '物理力学概念讲解', '物理', NULL, 'completed', 'concept_explanation', '讲解了牛顿三大定律及其应用', NOW(), NOW(), NOW(), 5),
('c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7r8', '20210102', '英语写作辅导', '英语', NULL, 'active', 'problem_solving', '讨论了英语议论文的写作结构和技巧', NOW(), NOW(), NOW(), 4);

INSERT INTO `tb_ai_tutoring_message` (`id`, `tutoring_id`, `role`, `content`, `type`, `file_url`, `create_time`, `has_code`, `has_formula`, `is_read`, `sequence`)
VALUES
-- 数学函数问题辅导的消息
('m1n2o3p4q5r6s7t8u9v0w1x2y3z4a5b6', 'a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6', 'assistant', '你好！我是你的作业辅导助手。请告诉我你在数学作业中遇到了什么问题，我会尽力帮助你解决。', 'text', NULL, NOW(), 0, 0, 1, 1),
('n2o3p4q5r6s7t8u9v0w1x2y3z4a5b6c7', 'a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6', 'user', '我不太理解二次函数y=ax²+bx+c的图像与参数a、b、c的关系，能帮我解释一下吗？', 'text', NULL, NOW(), 0, 0, 1, 2),
('o3p4q5r6s7t8u9v0w1x2y3z4a5b6c7d8', 'a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6', 'assistant', '当然可以！二次函数y=ax²+bx+c的图像是一条抛物线，参数a、b、c决定了抛物线的形状和位置：\n\n1. 参数a：决定抛物线的开口方向和宽窄\n   - 当a>0时，抛物线开口向上\n   - 当a<0时，抛物线开口向下\n   - |a|越大，抛物线越窄；|a|越小，抛物线越宽\n\n2. 参数b：影响抛物线的对称轴位置\n   - 抛物线的对称轴x = -b/(2a)\n\n3. 参数c：决定抛物线与y轴的交点\n   - 当x=0时，y=c，所以c是抛物线与y轴的交点的纵坐标\n\n4. 抛物线的顶点坐标为(-b/(2a), f(-b/(2a)))\n   - 其中f(-b/(2a)) = -b²/(4a) + c\n\n5. 判别式Δ = b² - 4ac决定了抛物线与x轴的交点个数\n   - 当Δ>0时，有两个交点\n   - 当Δ=0时，有一个交点（抛物线与x轴相切）\n   - 当Δ<0时，没有交点\n\n这些关系帮助我们理解参数变化如何影响函数图像。需要我举例说明吗？', 'text', NULL, NOW(), 0, 1, 0, 3),

-- 物理力学概念讲解的消息
('p4q5r6s7t8u9v0w1x2y3z4a5b6c7d8e9', 'b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7', 'assistant', '你好！我是你的概念讲解助手。请告诉我你想了解物理中的哪些概念，我会为你详细解释。', 'text', NULL, NOW(), 0, 0, 1, 1),
('q5r6s7t8u9v0w1x2y3z4a5b6c7d8e9f1', 'b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7', 'user', '我想了解牛顿三大定律，特别是它们在日常生活中的应用。', 'text', NULL, NOW(), 0, 0, 1, 2),
('r6s7t8u9v0w1x2y3z4a5b6c7d8e9f1g2', 'b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7', 'assistant', '牛顿三大定律是经典力学的基础，它们描述了物体运动与力之间的关系。下面我将详细解释每一条定律及其日常应用：\n\n**牛顿第一定律（惯性定律）**\n定律内容：一个物体如果没有受到外力作用，将保持静止状态或匀速直线运动状态。\n\n日常应用：\n1. 汽车突然刹车时，乘客会向前倾，因为他们的身体倾向于保持原来的运动状态\n2. 桌上的纸，可以通过快速抽走下面的桌布而不移动纸，因为纸有保持静止的趋势\n3. 宇航员在太空中不受重力，物体一旦开始运动就会一直运动下去\n\n**牛顿第二定律（加速度定律）**\n定律内容：物体的加速度与所受的合外力成正比，与物体的质量成反比。公式表示为：F = ma\n\n日常应用：\n1. 推购物车时，同样的力推质量大的购物车加速度小，推质量小的购物车加速度大\n2. 火箭发射时，需要巨大的推力才能克服火箭的巨大质量产生足够的加速度\n3. 运动员跳远时，助跑是为了增加水平方向的力，从而获得更大的加速度和速度\n\n**牛顿第三定律（作用力与反作用力定律）**\n定律内容：当一个物体对另一个物体施加力时，另一个物体也会对它施加大小相等、方向相反的力。\n\n日常应用：\n1. 划船时，桨向后推水，水也向前推桨，使船前进\n2. 走路时，脚向后推地面，地面向前推脚，使人前进\n3. 气球放气时，气体向一个方向喷出，气球向相反方向运动\n4. 火箭发射时，燃料燃烧产生的气体向下喷射，火箭向上升\n\n这些定律共同构成了理解物体运动的基础框架，几乎所有机械运动都可以用这三大定律来解释。', 'text', NULL, NOW(), 0, 0, 1, 3),
('s7t8u9v0w1x2y3z4a5b6c7d8e9f1g2h3', 'b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7', 'user', '谢谢解释！那么牛顿第二定律中的F=ma，如果质量不变，力增大两倍，加速度会怎么变化？', 'text', NULL, NOW(), 0, 0, 1, 4),
('t8u9v0w1x2y3z4a5b6c7d8e9f1g2h3i4', 'b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7', 'assistant', '根据牛顿第二定律F=ma，如果质量m保持不变，而力F增大为原来的两倍，那么加速度a也会增大为原来的两倍。\n\n这是因为加速度a = F/m，所以加速度与力成正比。当力增大两倍时，加速度也会增大两倍。\n\n例如，如果一个质量为2kg的物体受到4N的力，其加速度为a = F/m = 4N/2kg = 2m/s²。\n如果力增大到8N，而质量仍为2kg，则加速度变为a = F/m = 8N/2kg = 4m/s²，正好是原来的两倍。\n\n这种线性关系是牛顿第二定律的核心内容，也是为什么我们能够精确预测物体在已知力作用下的运动状态。', 'text', NULL, NOW(), 0, 0, 1, 5),

-- 英语写作辅导的消息
('u9v0w1x2y3z4a5b6c7d8e9f1g2h3i4j5', 'c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7r8', 'assistant', '你好！我是你的解题辅导助手。请将你在英语中遇到的难题告诉我，我会一步步引导你思考和解决。', 'text', NULL, NOW(), 0, 0, 1, 1),
('v0w1x2y3z4a5b6c7d8e9f1g2h3i4j5k6', 'c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7r8', 'user', '我需要写一篇英语议论文，主题是"社交媒体对青少年的影响"，但我不知道如何组织结构和论点。', 'text', NULL, NOW(), 0, 0, 1, 2),
('w1x2y3z4a5b6c7d8e9f1g2h3i4j5k6l7', 'c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7r8', 'assistant', '写一篇关于"社交媒体对青少年的影响"的议论文，我们可以按照以下结构来组织：\n\n**1. 引言部分**\n- 开始可以用一个引人注目的事实或统计数据，例如青少年每天花在社交媒体上的平均时间\n- 简要介绍社交媒体在当代青少年生活中的普遍性\n- 提出你的论点（thesis statement）：社交媒体对青少年有积极和消极的双重影响，需要平衡看待\n\n**2. 正文部分（积极影响）**\n- 论点1：促进社交连接和沟通能力\n  - 例证：跨地域交友、维持远距离关系的便利性\n  - 例证：为内向青少年提供表达自我的平台\n\n- 论点2：获取信息和学习资源\n  - 例证：教育类内容的传播与分享\n  - 例证：兴趣小组和学习社区的形成\n\n- 论点3：培养创造力和自我表达\n  - 例证：内容创作（视频、图片、文字）的机会\n  - 例证：获得反馈和认可的平台\n\n**3. 正文部分（消极影响）**\n- 论点1：心理健康问题\n  - 例证：社交媒体成瘾和注意力分散\n  - 例证：社交比较导致的自卑和焦虑\n\n- 论点2：网络安全和隐私风险\n  - 例证：个人信息泄露的风险\n  - 例证：网络欺凌和不良内容的接触\n\n- 论点3：真实社交能力的减弱\n  - 例证：面对面交流减少\n  - 例证：社交技能发展受阻\n\n**4. 结论部分**\n- 总结社交媒体的双面性\n- 提出平衡使用社交媒体的建议（如时间管理、批判性思考）\n- 强调家长和教育者的指导作用\n- 结尾可以展望未来社交媒体与青少年发展的关系\n\n**写作技巧：**\n1. 使用过渡词连接段落和观点，如Furthermore, However, In contrast等\n2. 每个论点都提供具体例子或数据支持\n3. 使用多样化的句式和词汇\n4. 保持客观中立的语气，避免过于情绪化的表达\n5. 引用权威来源的研究或报告增加可信度\n\n需要我帮你展开某个特定部分的写作吗？', 'text', NULL, NOW(), 0, 0, 1, 3),
('x2y3z4a5b6c7d8e9f1g2h3i4j5k6l7m8', 'c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7r8', 'user', '这个结构很清晰，谢谢！我想知道在引言部分，有什么好的开头句子可以吸引读者注意力？', 'text', NULL, NOW(), 0, 0, 1, 4);
