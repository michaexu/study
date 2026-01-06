-- =====================================================
-- 资源表模拟数据
-- 年级：1-6 (对应 一年级到六年级)
-- 科目：1-8 (对应 语文、数学、英语、科学、美术、音乐、体育、手抄报)
-- =====================================================

-- 注意：执行此脚本前，请确保：
-- 1. sys_user 表已存在
-- 2. 已执行 migrations/add_sys_user_fields.sql 添加额外字段
-- 3. sys_user 表中已有用户数据（或执行 sys_user.sql 创建测试用户）
-- mysql -u username -p database_name < ../migrations/add_sys_user_fields.sql
-- mysql -u username -p database_name < sys_user.sql
-- mysql -u username -p database_name < resources.sql

-- 清空现有数据（可选，生产环境请谨慎使用）
-- DELETE FROM `resources`;
-- ALTER TABLE `resources` AUTO_INCREMENT = 1;

-- 插入模拟资源数据
INSERT INTO `resources` (
  `user_id`, `title`, `description`, `grade`, `subject`, `version`, `type`,
  `storage_type`, `file_url`, `baidu_share_url`, `baidu_extract_code`,
  `preview_url`, `file_name`, `file_size`, `file_type`,
  `points_required`, `download_count`, `like_count`, `favorite_count`,
  `status`, `is_featured`, `created_at`
) VALUES
-- 直接下载资源 (storage_type = 1)
(1, '2024秋季一年级数学期中测试卷', '包含加减法基础练习，适合期中复习使用。', 1, 2, '人教版', '试卷', 
 1, 'https://example.com/files/math_test_grade1.pdf', NULL, NULL,
 'https://picsum.photos/seed/math1/800/1000', '一年级数学期中试卷.pdf', 1258291, 'pdf',
 0, 1250, 89, 156, 1, 0, '2024-10-15 10:30:00'),

(2, '二年级语文上册生字词表', '整理了全册重点生字词，带拼音和组词。', 2, 1, '人教版', '笔记',
 1, 'https://example.com/files/chinese_words_grade2.pdf', NULL, NULL,
 'https://picsum.photos/seed/chinese1/800/1000', '二年级语文生字词表.pdf', 2097152, 'pdf',
 3, 890, 67, 134, 1, 0, '2024-10-18 14:20:00'),

(3, '三年级英语上册单词卡片', '彩色单词卡片，适合打印使用。', 3, 3, '人教版', '笔记',
 1, 'https://example.com/files/english_cards_grade3.zip', NULL, NULL,
 'https://picsum.photos/seed/english1/800/1000', '三年级英语单词卡片.zip', 5242880, 'zip',
 5, 2340, 156, 289, 1, 1, '2024-10-20 09:15:00'),

(4, '四年级科学实验指导手册', '包含多个科学实验的详细操作步骤。', 4, 4, '通用版', '电子书',
 1, 'https://example.com/files/science_guide_grade4.pdf', NULL, NULL,
 'https://picsum.photos/seed/science1/800/1000', '四年级科学实验手册.pdf', 3670016, 'pdf',
 8, 1560, 98, 178, 1, 0, '2024-10-22 16:45:00'),

(5, '五年级数学奥数练习题集', '精选奥数题目，适合数学竞赛培训。', 5, 2, '人教版', '试卷',
 1, 'https://example.com/files/math_olympiad_grade5.pdf', NULL, NULL,
 'https://picsum.photos/seed/math2/800/1000', '五年级数学奥数题集.pdf', 3145728, 'pdf',
 10, 3200, 234, 456, 1, 1, '2024-10-25 11:30:00'),

(6, '六年级语文古诗词大全', '收录小学阶段所有必背古诗词，带注释和赏析。', 6, 1, '人教版', '电子书',
 1, 'https://example.com/files/chinese_poems_grade6.pdf', NULL, NULL,
 'https://picsum.photos/seed/chinese2/800/1000', '六年级古诗词大全.pdf', 4194304, 'pdf',
 0, 2890, 189, 345, 1, 1, '2024-10-28 13:20:00'),

(7, '一年级美术涂色练习册', '多种主题涂色页面，培养色彩感知能力。', 1, 5, '通用版', '电子书',
 1, 'https://example.com/files/art_coloring_grade1.pdf', NULL, NULL,
 'https://picsum.photos/seed/art1/800/1000', '一年级美术涂色册.pdf', 8388608, 'pdf',
 0, 890, 45, 123, 1, 0, '2024-11-01 10:00:00'),

(8, '二年级音乐乐谱合集', '收录简单易学的儿歌曲谱。', 2, 6, '通用版', '笔记',
 1, 'https://example.com/files/music_scores_grade2.pdf', NULL, NULL,
 'https://picsum.photos/seed/music1/800/1000', '二年级音乐乐谱.pdf', 1572864, 'pdf',
 3, 670, 34, 89, 1, 0, '2024-11-03 15:30:00'),

-- 百度网盘资源 (storage_type = 2)
(3, '三年级数学全套课件PPT', '人教版三年级数学上下册完整课件，包含动画效果。', 3, 2, '人教版', '课件',
 2, NULL, 'https://pan.baidu.com/s/1AbCdEfGhIjKlMnOpQrStUv', 'abcd',
 'https://picsum.photos/seed/math3/800/1000', '三年级数学课件全集.rar', 52428800, 'rar',
 15, 4500, 345, 678, 1, 1, '2024-11-05 09:00:00'),

(4, '四年级英语听力音频包', '包含全册课文和单词的MP3音频文件。', 4, 3, '人教版', '电子书',
 2, NULL, 'https://pan.baidu.com/s/2BcDeFgHiJkLmNoPqRsTuVw', 'efgh',
 'https://picsum.photos/seed/english2/800/1000', '四年级英语听力音频.zip', 104857600, 'zip',
 10, 6780, 456, 890, 1, 1, '2024-11-08 14:20:00'),

(5, '五年级语文阅读训练题', '阅读理解专项训练，提升阅读能力。', 5, 1, '人教版', '试卷',
 2, NULL, 'https://pan.baidu.com/s/3CdEfGhIjKlMnOpQrStUvWx', 'ijkl',
 'https://picsum.photos/seed/chinese3/800/1000', '五年级语文阅读训练.pdf', 6291456, 'pdf',
 8, 3890, 267, 523, 1, 0, '2024-11-10 11:15:00'),

(6, '六年级科学实验视频合集', '所有科学实验的操作演示视频。', 6, 4, '通用版', '电子书',
 2, NULL, 'https://pan.baidu.com/s/4DeFgHiJkLmNoPqRsTuVwXy', 'mnop',
 'https://picsum.photos/seed/science2/800/1000', '六年级科学实验视频.rar', 209715200, 'rar',
 20, 5670, 412, 789, 1, 1, '2024-11-12 16:45:00'),

(1, '一年级手抄报模板集合', '包含节日、主题等多种手抄报模板。', 1, 8, '通用版', '手抄报',
 2, NULL, 'https://pan.baidu.com/s/5EfGhIjKlMnOpQrStUvWxYz', 'qrst',
 'https://picsum.photos/seed/handwork1/800/1000', '一年级手抄报模板.zip', 41943040, 'zip',
 5, 2340, 178, 345, 1, 0, '2024-11-15 10:30:00'),

(2, '二年级体育游戏活动方案', '适合课间和体育课使用的游戏方案。', 2, 7, '通用版', '笔记',
 2, NULL, 'https://pan.baidu.com/s/6FgHiJkLmNoPqRsTuVwXyZa', 'uvwx',
 'https://picsum.photos/seed/sports1/800/1000', '二年级体育游戏方案.docx', 3145728, 'docx',
 0, 1230, 89, 167, 1, 0, '2024-11-18 13:20:00'),

(3, '三年级数学思维训练题', '数学思维拓展训练，培养逻辑思维能力。', 3, 2, '人教版', '试卷',
 1, 'https://example.com/files/math_thinking_grade3.pdf', NULL, NULL,
 'https://picsum.photos/seed/math4/800/1000', '三年级数学思维训练.pdf', 2621440, 'pdf',
 6, 1780, 123, 234, 1, 0, '2024-11-20 09:45:00'),

(4, '四年级英语语法专项练习', '系统梳理小学英语语法知识点。', 4, 3, '人教版', '笔记',
 1, 'https://example.com/files/english_grammar_grade4.pdf', NULL, NULL,
 'https://picsum.photos/seed/english3/800/1000', '四年级英语语法练习.pdf', 3670016, 'pdf',
 5, 2890, 201, 378, 1, 1, '2024-11-22 15:10:00'),

(5, '五年级科学实验器材清单', '实验所需器材详细清单和采购建议。', 5, 4, '通用版', '笔记',
 1, 'https://example.com/files/science_equipment_grade5.xlsx', NULL, NULL,
 'https://picsum.photos/seed/science3/800/1000', '五年级科学器材清单.xlsx', 1048576, 'xlsx',
 0, 890, 56, 123, 1, 0, '2024-11-25 11:30:00'),

(6, '六年级语文作文素材库', '分类整理的优秀作文素材，包含好词好句。', 6, 1, '人教版', '电子书',
 2, NULL, 'https://pan.baidu.com/s/7GhIjKlMnOpQrStUvWxYzAb', 'yzab',
 'https://picsum.photos/seed/chinese4/800/1000', '六年级语文作文素材.pdf', 7340032, 'pdf',
 12, 4560, 334, 612, 1, 1, '2024-11-28 14:00:00'),

(1, '一年级数学口算练习APP配套资料', '配合APP使用的练习题和答案。', 1, 2, '人教版', '试卷',
 2, NULL, 'https://pan.baidu.com/s/8HiJkLmNoPqRsTuVwXyZaBc', 'cdef',
 'https://picsum.photos/seed/math5/800/1000', '一年级口算练习资料.zip', 15728640, 'zip',
 5, 5670, 445, 789, 1, 1, '2024-12-01 10:15:00'),

(2, '二年级语文拼音学习卡', '全套拼音卡片，支持打印和裁剪。', 2, 1, '人教版', '笔记',
 1, 'https://example.com/files/pinyin_cards_grade2.pdf', NULL, NULL,
 'https://picsum.photos/seed/chinese5/800/1000', '二年级拼音学习卡.pdf', 3145728, 'pdf',
 3, 2340, 167, 298, 1, 0, '2024-12-03 16:30:00'),

(3, '三年级英语绘本故事集', '精选英文绘本，适合英语启蒙。', 3, 3, '人教版', '电子书',
 2, NULL, 'https://pan.baidu.com/s/9IjKlMnOpQrStUvWxYzAbCd', 'ghij',
 'https://picsum.photos/seed/english4/800/1000', '三年级英语绘本集.pdf', 52428800, 'pdf',
 15, 3890, 278, 523, 1, 0, '2024-12-05 09:20:00'),

(4, '四年级数学几何图形学习材料', '几何图形认知和学习材料。', 4, 2, '人教版', '课件',
 1, 'https://example.com/files/geometry_grade4.pptx', NULL, NULL,
 'https://picsum.photos/seed/math6/800/1000', '四年级几何图形学习.pptx', 8388608, 'pptx',
 8, 1780, 134, 256, 1, 0, '2024-12-08 13:45:00'),

(5, '五年级英语单词记忆法', '多种单词记忆方法和技巧总结。', 5, 3, '人教版', '笔记',
 1, 'https://example.com/files/english_memory_grade5.pdf', NULL, NULL,
 'https://picsum.photos/seed/english5/800/1000', '五年级英语记忆法.pdf', 2097152, 'pdf',
 5, 2890, 212, 389, 1, 0, '2024-12-10 11:00:00'),

(6, '六年级数学总复习资料', '小升初数学总复习，涵盖所有知识点。', 6, 2, '人教版', '电子书',
 2, NULL, 'https://pan.baidu.com/s/0JkLmNoPqRsTuVwXyZaBcDe', 'klmn',
 'https://picsum.photos/seed/math7/800/1000', '六年级数学总复习.pdf', 15728640, 'pdf',
 20, 6780, 523, 945, 1, 1, '2024-12-12 15:20:00'),

(1, '一年级美术手工制作教程', '简单易学的手工制作步骤图解。', 1, 5, '通用版', '电子书',
 2, NULL, 'https://pan.baidu.com/s/1KlMnOpQrStUvWxYzAbCdEf', 'opqr',
 'https://picsum.photos/seed/art2/800/1000', '一年级美术手工教程.pdf', 10485760, 'pdf',
 6, 1230, 89, 178, 1, 0, '2024-12-15 10:30:00'),

(2, '二年级音乐节奏训练材料', '培养音乐节奏感的训练材料。', 2, 6, '通用版', '笔记',
 1, 'https://example.com/files/music_rhythm_grade2.pdf', NULL, NULL,
 'https://picsum.photos/seed/music2/800/1000', '二年级音乐节奏训练.pdf', 1572864, 'pdf',
 3, 890, 67, 123, 1, 0, '2024-12-18 14:15:00'),

(3, '三年级体育健康知识手册', '小学生健康知识和运动常识。', 3, 7, '通用版', '电子书',
 1, 'https://example.com/files/sports_health_grade3.pdf', NULL, NULL,
 'https://picsum.photos/seed/sports2/800/1000', '三年级体育健康手册.pdf', 3145728, 'pdf',
 0, 1670, 112, 234, 1, 0, '2024-12-20 09:45:00'),

(4, '四年级手抄报设计参考图', '各类主题手抄报设计参考图库。', 4, 8, '通用版', '手抄报',
 2, NULL, 'https://pan.baidu.com/s/2LmNoPqRsTuVwXyZaBcDeFg', 'stuv',
 'https://picsum.photos/seed/handwork2/800/1000', '四年级手抄报参考图.zip', 31457280, 'zip',
 8, 2340, 178, 345, 1, 0, '2024-12-22 16:00:00'),

(5, '五年级科学知识竞赛题库', '科学知识竞赛试题和答案解析。', 5, 4, '通用版', '试卷',
 1, 'https://example.com/files/science_contest_grade5.pdf', NULL, NULL,
 'https://picsum.photos/seed/science4/800/1000', '五年级科学竞赛题库.pdf', 5242880, 'pdf',
 10, 3450, 256, 478, 1, 1, '2024-12-25 11:30:00'),

(6, '六年级语文阅读理解技巧', '阅读理解答题技巧和方法总结。', 6, 1, '人教版', '笔记',
 2, NULL, 'https://pan.baidu.com/s/3MnOpQrStUvWxYzAbCdEfGh', 'wxyz',
 'https://picsum.photos/seed/chinese6/800/1000', '六年级语文阅读技巧.pdf', 4194304, 'pdf',
 12, 4890, 367, 689, 1, 1, '2024-12-27 13:20:00');

-- 插入资源标签数据
INSERT INTO `resource_tags` (`resource_id`, `tag_name`) VALUES
(1, '期中'), (1, '数学'), (1, '测试'),
(2, '生字'), (2, '词汇'), (2, '语文'),
(3, '单词'), (3, '卡片'), (3, '英语'),
(4, '实验'), (4, '科学'), (4, '手册'),
(5, '奥数'), (5, '竞赛'), (5, '数学'),
(6, '古诗词'), (6, '语文'), (6, '必背'),
(7, '涂色'), (7, '美术'), (7, '练习'),
(8, '乐谱'), (8, '音乐'), (8, '儿歌'),
(9, '课件'), (9, 'PPT'), (9, '数学'),
(10, '听力'), (10, '音频'), (10, '英语'),
(11, '阅读'), (11, '理解'), (11, '语文'),
(12, '视频'), (12, '实验'), (12, '科学'),
(13, '模板'), (13, '手抄报'), (13, '设计'),
(14, '游戏'), (14, '体育'), (14, '活动'),
(15, '思维'), (15, '训练'), (15, '数学'),
(16, '语法'), (16, '英语'), (16, '专项'),
(17, '器材'), (17, '清单'), (17, '科学'),
(18, '作文'), (18, '素材'), (18, '语文'),
(19, '口算'), (19, '练习'), (19, '数学'),
(20, '拼音'), (20, '学习'), (20, '语文'),
(21, '绘本'), (21, '故事'), (21, '英语'),
(22, '几何'), (22, '图形'), (22, '数学'),
(23, '记忆'), (23, '方法'), (23, '英语'),
(24, '复习'), (24, '总复习'), (24, '数学'),
(25, '手工'), (25, '制作'), (25, '美术'),
(26, '节奏'), (26, '训练'), (26, '音乐'),
(27, '健康'), (27, '知识'), (27, '体育'),
(28, '设计'), (28, '参考'), (28, '手抄报'),
(29, '竞赛'), (29, '题库'), (29, '科学'),
(30, '技巧'), (30, '阅读'), (30, '语文');

