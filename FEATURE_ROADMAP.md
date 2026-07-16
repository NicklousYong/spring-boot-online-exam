# 在线考试系统 - 功能开发清单

> 文档版本: v1.0  
> 创建日期: 2026-07-16  
> 项目地址: spring-boot-online-exam  

---

## 目录

1. [项目现状](#1-项目现状)
2. [核心功能（高优先级）](#2-核心功能高优先级)
3. [体验提升（中优先级）](#3-体验提升中优先级)
4. [创新功能（低优先级）](#4-创新功能低优先级)
5. [AI增强功能](#5-ai增强功能)
6. [实施路线图](#6-实施路线图)

---

## 1. 项目现状

### 已实现功能

| 模块 | 功能 | 状态 |
|------|------|------|
| 考试管理 | 考试卡片列表、创建考试 | ✅ |
| 题库管理 | 题目CRUD、分类管理 | ✅ |
| AI学习助手 | AI对话、知识点问答、Skill系统 | ✅ |
| 考公知识库 | 知识点导入、分类展示 | ✅ |
| 思维导图 | 导入、展示、导出 | ✅ |
| 用户认证 | JWT登录、权限控制 | ✅ |

### 技术栈

- **后端**: Spring Boot 2.1.4 + JPA + MySQL
- **前端**: Vue 2 + Ant Design Vue
- **AI**: Ollama本地模型（qwen3:8b）
- **构建**: Maven + npm

---

## 2. 核心功能（高优先级）

### 2.1 错题本

**功能描述**: 自动收集用户做错的题目，支持按知识点/学科分类，标记掌握程度

**需求详情**:
- 答题错误时自动加入错题本
- 支持手动添加/移除错题
- 按学科、知识点、掌握程度筛选
- 支持错题重做（随机顺序/按掌握程度）
- 记录重做次数和正确率

**数据库设计**:
```sql
CREATE TABLE wrong_question (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id VARCHAR(64),
    question_id INT,
    wrong_count INT DEFAULT 1,
    last_wrong_time DATETIME,
    mastery_level INT DEFAULT 0, -- 0-未掌握 1-部分掌握 2-已掌握
    note TEXT,
    create_time DATETIME,
    update_time DATETIME
);
```

**API接口**:
- `GET /api/wrong/list` - 获取错题列表
- `POST /api/wrong/add` - 添加错题
- `PUT /api/wrong/mastery/{id}` - 更新掌握程度
- `DELETE /api/wrong/remove/{id}` - 移除错题
- `POST /api/wrong/review` - 错题重做

**前端页面**:
- 错题本列表页（筛选、排序、分页）
- 错题重做页面

---

### 2.2 学习进度追踪

**功能描述**: 记录学习时长、答题数量、正确率、完成度，生成数据报表

**需求详情**:
- 记录每日学习时长
- 统计答题总量和正确率
- 各学科/知识点完成度统计
- 生成学习周报/月报
- 可视化图表展示（折线图、柱状图）

**数据库设计**:
```sql
CREATE TABLE learning_record (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id VARCHAR(64),
    date DATE,
    study_minutes INT DEFAULT 0,
    total_questions INT DEFAULT 0,
    correct_count INT DEFAULT 0,
    category_id INT,
    create_time DATETIME
);

CREATE TABLE user_statistics (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id VARCHAR(64),
    total_study_days INT DEFAULT 0,
    total_study_minutes INT DEFAULT 0,
    total_questions INT DEFAULT 0,
    total_correct INT DEFAULT 0,
    update_time DATETIME
);
```

**API接口**:
- `GET /api/statistics/user` - 用户统计概览
- `GET /api/statistics/daily` - 每日学习记录
- `GET /api/statistics/weekly` - 学习周报
- `GET /api/statistics/category` - 学科统计

**前端页面**:
- 学习仪表盘（首页展示）
- 统计图表组件

---

### 2.3 模拟考试优化

**功能描述**: 倒计时考试、自动判分、错题解析、分数统计

**需求详情**:
- 考试倒计时显示
- 自动判分和成绩计算
- 详细错题解析展示
- 分数统计和排名
- 答题时间统计

**数据库设计**:
```sql
CREATE TABLE exam_record (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id VARCHAR(64),
    exam_id INT,
    score DECIMAL(5,2),
    total_time INT, -- 答题耗时（秒）
    correct_count INT,
    wrong_count INT,
    status INT DEFAULT 0, -- 0-进行中 1-已提交
    submit_time DATETIME,
    create_time DATETIME
);

CREATE TABLE exam_answer (
    id INT PRIMARY KEY AUTO_INCREMENT,
    record_id INT,
    question_id INT,
    user_answer TEXT,
    is_correct BOOLEAN,
    answer_time INT -- 单题耗时（秒）
);
```

**API接口**:
- `POST /api/exam/start` - 开始考试
- `POST /api/exam/submit` - 提交考试
- `GET /api/exam/record/{id}` - 考试记录详情
- `GET /api/exam/records` - 考试记录列表

**前端页面**:
- 考试页面（倒计时、答题卡）
- 成绩分析页面

---

### 2.4 题解说明

**功能描述**: 每道题附带详细解析、考点分析、解题思路

**需求详情**:
- 题目详情页展示解析
- 考点标签关联知识点
- 多种解题思路展示
- 易错点提示

**数据库设计**:
```sql
ALTER TABLE question ADD COLUMN analysis TEXT;
ALTER TABLE question ADD COLUMN key_points TEXT;
ALTER TABLE question ADD COLUMN easy_mistakes TEXT;
```

**API接口**:
- `GET /api/question/{id}` - 题目详情（含解析）

**前端页面**:
- 题目详情弹窗/页面

---

### 2.5 智能推荐

**功能描述**: 根据薄弱知识点推荐练习题目，个性化学习路径

**需求详情**:
- 分析用户错题分布
- 识别薄弱知识点
- 推荐针对性练习题目
- 生成个性化学习计划

**API接口**:
- `GET /api/recommend/questions` - 推荐练习题目
- `GET /api/recommend/path` - 学习路径推荐

---

## 3. 体验提升（中优先级）

### 3.1 收藏题目

**功能描述**: 收藏重点/难题便于复习，支持分类管理

**需求详情**:
- 题目收藏/取消收藏
- 收藏夹分类管理
- 收藏题目列表

**数据库设计**:
```sql
CREATE TABLE favorite_question (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id VARCHAR(64),
    question_id INT,
    folder_name VARCHAR(100) DEFAULT '默认',
    create_time DATETIME
);
```

**API接口**:
- `POST /api/favorite/toggle` - 收藏/取消收藏
- `GET /api/favorite/list` - 收藏列表
- `POST /api/favorite/folder` - 创建收藏夹

---

### 3.2 笔记功能

**功能描述**: 在题目/知识点旁添加个人笔记，支持Markdown

**需求详情**:
- 题目笔记添加/编辑
- 知识点笔记添加/编辑
- Markdown格式支持
- 笔记搜索

**数据库设计**:
```sql
CREATE TABLE user_note (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id VARCHAR(64),
    type INT, -- 1-题目笔记 2-知识点笔记 3-自由笔记
    target_id INT,
    content TEXT,
    create_time DATETIME,
    update_time DATETIME
);
```

**API接口**:
- `POST /api/note/create` - 创建笔记
- `PUT /api/note/update/{id}` - 更新笔记
- `GET /api/note/list` - 笔记列表
- `DELETE /api/note/delete/{id}` - 删除笔记

---

### 3.3 难度分级

**功能描述**: 题目标记难度等级（简单/中等/困难），自适应练习

**需求详情**:
- 题目难度标记（1-简单 2-中等 3-困难）
- 根据水平推荐难度匹配的题目
- 难度分布统计

**数据库设计**:
```sql
ALTER TABLE question ADD COLUMN difficulty INT DEFAULT 2;
```

---

### 3.4 每日打卡

**功能描述**: 每日学习打卡，连续打卡奖励，学习日历

**需求详情**:
- 每日打卡按钮
- 连续打卡天数统计
- 学习日历视图
- 打卡奖励机制

**数据库设计**:
```sql
CREATE TABLE check_in (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id VARCHAR(64),
    date DATE,
    study_minutes INT,
    create_time DATETIME
);
```

**API接口**:
- `POST /api/checkin/today` - 今日打卡
- `GET /api/checkin/calendar/{year}/{month}` - 月度打卡日历
- `GET /api/checkin/streak` - 连续打卡天数

---

### 3.5 知识点掌握度

**功能描述**: 可视化展示各知识点掌握程度（雷达图/热力图）

**需求详情**:
- 各知识点答题正确率统计
- 掌握程度可视化（雷达图）
- 薄弱知识点高亮

**数据库设计**:
```sql
CREATE TABLE knowledge_mastery (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id VARCHAR(64),
    knowledge_id INT,
    total_count INT DEFAULT 0,
    correct_count INT DEFAULT 0,
    mastery_rate DECIMAL(5,2) DEFAULT 0,
    update_time DATETIME
);
```

**API接口**:
- `GET /api/mastery/overview` - 掌握度概览
- `GET /api/mastery/radar` - 雷达图数据

---

### 3.6 答题卡模式

**功能描述**: 考试时显示答题卡，快速跳转，标记不确定题目

**需求详情**:
- 答题卡可视化展示
- 快速跳转到指定题目
- 标记不确定题目
- 已答/未答状态显示

**前端组件**:
- 答题卡组件（侧边栏/弹窗）

---

### 3.7 搜索功能

**功能描述**: 按关键词搜索题目、知识点，支持模糊搜索

**需求详情**:
- 题目搜索（关键词、知识点、题型）
- 知识点搜索
- 支持模糊搜索和精确匹配

**API接口**:
- `GET /api/search/questions` - 搜索题目
- `GET /api/search/knowledge` - 搜索知识点

---

## 4. 创新功能（低优先级）

### 4.1 学习计划

**功能描述**: 制定学习目标、每日计划、任务提醒

**需求详情**:
- 创建学习计划
- 每日任务列表
- 任务完成状态追踪
- 学习提醒（可选）

**数据库设计**:
```sql
CREATE TABLE study_plan (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id VARCHAR(64),
    title VARCHAR(200),
    description TEXT,
    start_date DATE,
    end_date DATE,
    status INT DEFAULT 0, -- 0-进行中 1-已完成 2-已取消
    create_time DATETIME
);

CREATE TABLE plan_task (
    id INT PRIMARY KEY AUTO_INCREMENT,
    plan_id INT,
    content VARCHAR(500),
    target_date DATE,
    status INT DEFAULT 0, -- 0-未完成 1-已完成
    create_time DATETIME
);
```

---

### 4.2 模考排行

**功能描述**: 模拟考试成绩排名，同岗位对比

**需求详情**:
- 模考成绩排名
- 同岗位/同专业对比
- 排名变化趋势

**数据库设计**:
```sql
CREATE TABLE exam_rank (
    id INT PRIMARY KEY AUTO_INCREMENT,
    exam_id INT,
    user_id VARCHAR(64),
    score DECIMAL(5,2),
    rank INT,
    create_time DATETIME
);
```

---

### 4.3 视频课程

**功能描述**: 题目关联视频讲解，知识点视频教程

**需求详情**:
- 视频上传/管理
- 题目关联视频
- 知识点视频教程
- 视频播放器集成

---

### 4.4 多人协作

**功能描述**: 小组学习、错题共享、讨论功能

**需求详情**:
- 创建学习小组
- 错题共享
- 小组讨论区

---

### 4.5 批量导入

**功能描述**: 支持Excel/CSV/JSON多种格式导入题目

**需求详情**:
- Excel导入模板
- CSV导入支持
- JSON导入支持
- 导入结果反馈

---

### 4.6 导出功能

**功能描述**: 导出错题本、学习记录、考试报告

**需求详情**:
- 错题本导出（Excel/PDF）
- 学习记录导出
- 考试报告导出

---

### 4.7 快捷键操作

**功能描述**: 考试时支持快捷键（下一题、标记、提交）

**需求详情**:
- Ctrl+N: 下一题
- Ctrl+P: 上一题
- Ctrl+M: 标记题目
- Ctrl+Enter: 提交

---

### 4.8 深色模式

**功能描述**: 支持深色/浅色主题切换，护眼模式

**需求详情**:
- 主题切换按钮
- 系统主题跟随
- 护眼模式

---

## 5. AI增强功能

### 5.1 AI错题分析

**功能描述**: 分析错题原因，推荐同类题目练习

**API接口**:
- `POST /api/ai/analyze-wrong` - AI分析错题

---

### 5.2 AI知识点总结

**功能描述**: 自动总结学习笔记，生成知识卡片

**API接口**:
- `POST /api/ai/summarize-knowledge` - AI总结知识点

---

### 5.3 AI试卷生成

**功能描述**: 根据知识点自动生成模拟试卷

**API接口**:
- `POST /api/ai/generate-exam` - AI生成试卷

---

### 5.4 AI学习建议

**功能描述**: 根据学习数据提供个性化建议

**API接口**:
- `GET /api/ai/learning-advice` - AI学习建议

---

## 6. 实施路线图

### 第一阶段：核心功能（2-3周）

| 功能 | 预计工时 | 依赖 |
|------|----------|------|
| 错题本 | 3天 | 用户认证、题库 |
| 题解说明 | 1天 | 题库 |
| 学习进度追踪 | 3天 | 数据库设计 |
| 模拟考试优化 | 4天 | 考试模块 |

### 第二阶段：体验提升（2-3周）

| 功能 | 预计工时 | 依赖 |
|------|----------|------|
| 收藏题目 | 2天 | 用户认证、题库 |
| 难度分级 | 1天 | 题库 |
| 搜索功能 | 2天 | 题库 |
| 答题卡模式 | 2天 | 考试模块 |

### 第三阶段：AI增强（1-2周）

| 功能 | 预计工时 | 依赖 |
|------|----------|------|
| AI错题分析 | 2天 | 错题本、AI对话 |
| AI知识点总结 | 2天 | 知识库、AI对话 |
| AI试卷生成 | 3天 | 题库、AI对话 |

### 第四阶段：创新功能（持续迭代）

| 功能 | 预计工时 | 依赖 |
|------|----------|------|
| 学习计划 | 3天 | 用户认证 |
| 模考排行 | 2天 | 考试记录 |
| 视频课程 | 4天 | 文件上传 |
| 深色模式 | 1天 | 前端框架 |

---

## 附录

### 功能优先级矩阵

| 优先级 | 功能数量 | 描述 |
|--------|----------|------|
| 高 | 5个 | 核心需求，影响用户核心体验 |
| 中 | 7个 | 体验提升，增强产品竞争力 |
| 低 | 8个 | 创新功能，差异化竞争 |
| AI | 4个 | 智能化增强，未来方向 |

### 技术风险评估

| 风险项 | 影响程度 | 概率 | 应对措施 |
|--------|----------|------|----------|
| AI模型响应慢 | 中 | 中 | 增加超时设置、加载状态提示 |
| 大数据量性能 | 中 | 中 | 分页查询、索引优化 |
| 文件上传安全 | 高 | 低 | 文件类型校验、大小限制 |
| 并发考试压力 | 中 | 低 | 分布式部署、缓存优化 |
