-- 知识点标签表
CREATE TABLE IF NOT EXISTS `question_tag` (
  `question_tag_id` int(11) NOT NULL AUTO_INCREMENT,
  `question_tag_name` varchar(64) NOT NULL COMMENT '标签名称',
  `question_category_id` int(11) NOT NULL COMMENT '所属学科分类ID',
  `question_tag_description` varchar(255) DEFAULT NULL COMMENT '标签描述',
  PRIMARY KEY (`question_tag_id`),
  KEY `idx_category` (`question_category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识点标签表';

-- 题目-标签关联表
CREATE TABLE IF NOT EXISTS `question_tag_rel` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `question_id` varchar(32) NOT NULL COMMENT '题目ID',
  `question_tag_id` int(11) NOT NULL COMMENT '标签ID',
  PRIMARY KEY (`id`),
  KEY `idx_question` (`question_id`),
  KEY `idx_tag` (`question_tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目-标签关联表';

-- 插入示例标签数据
INSERT INTO `question_tag` (`question_tag_name`, `question_category_id`, `question_tag_description`) VALUES
('一元一次方程', 1, '数学-一元一次方程知识点'),
('二元一次方程组', 1, '数学-二元一次方程组知识点'),
('函数基础', 1, '数学-函数基础知识点'),
('文言文阅读', 2, '语文-文言文阅读知识点'),
('现代文阅读', 2, '语文-现代文阅读知识点'),
('作文写作', 2, '语文-作文写作知识点'),
('词汇辨析', 3, '英语-词汇辨析知识点'),
('语法填空', 3, '英语-语法填空知识点'),
('阅读理解', 3, '英语-阅读理解知识点');
