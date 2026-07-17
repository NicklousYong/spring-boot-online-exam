package lsgwr.exam.controller;

import lsgwr.exam.entity.KnowledgePoint;
import lsgwr.exam.entity.Question;
import lsgwr.exam.entity.WrongQuestion;
import lsgwr.exam.repository.KnowledgePointRepository;
import lsgwr.exam.repository.QuestionRepository;
import lsgwr.exam.repository.WrongQuestionRepository;
import lsgwr.exam.service.AIChatService;
import lsgwr.exam.vo.ResultVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

@RestController
@RequestMapping("/api/ai")
public class AIEnhanceController {

    @Resource
    private AIChatService aiChatService;

    @Resource
    private WrongQuestionRepository wrongQuestionRepository;

    @Resource
    private QuestionRepository questionRepository;

    @Resource
    private KnowledgePointRepository knowledgePointRepository;

    @PostMapping("/analyze-wrong")
    ResultVO<Map<String, Object>> analyzeWrong(@RequestBody Map<String, Object> params) {
        try {
            String userId = (String) params.get("userId");
            String questionId = (String) params.get("questionId");

            Integer qId = null;
            try {
                qId = Integer.parseInt(questionId);
            } catch (Exception e) {}
            WrongQuestion wrong = wrongQuestionRepository.findByUserIdAndQuestionId(userId, qId);
            Question question = questionRepository.findById(questionId).orElse(null);

            if (question == null) {
                return new ResultVO<>(-1, "题目不存在", null);
            }

            StringBuilder prompt = new StringBuilder();
            prompt.append("## AI错题分析\n\n");
            prompt.append("请分析以下错题，并给出详细的分析报告。\n\n");
            prompt.append("### 题目信息\n");
            prompt.append("题目名称：").append(question.getQuestionName()).append("\n");
            prompt.append("题目描述：").append(question.getQuestionDescription()).append("\n");
            prompt.append("正确答案：").append(question.getQuestionAnswerOptionIds()).append("\n");
            prompt.append("解析：").append(question.getAnalysis() != null ? question.getAnalysis() : "暂无").append("\n");
            if (wrong != null) {
                prompt.append("错误次数：").append(wrong.getWrongCount()).append("\n");
                prompt.append("最后错误时间：").append(wrong.getLastWrongTime()).append("\n");
            }

            prompt.append("\n### 分析要求\n");
            prompt.append("1. 分析错误原因（从知识点掌握、解题思路、易错点等角度）\n");
            prompt.append("2. 给出正确的解题思路\n");
            prompt.append("3. 推荐3道同类练习题目\n");
            prompt.append("4. 总结相关知识点\n");

            String response = aiChatService.chat(prompt.toString());

            Map<String, Object> result = new HashMap<>();
            result.put("questionId", questionId);
            result.put("questionName", question.getQuestionName());
            result.put("analysis", response);
            result.put("recommendation", recommendSimilarQuestions(question.getQuestionCategoryId(), questionId, 3));

            return new ResultVO<>(0, "分析完成", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "分析失败: " + e.getMessage(), null);
        }
    }

    @PostMapping("/summarize-knowledge")
    ResultVO<Map<String, Object>> summarizeKnowledge(@RequestBody Map<String, Object> params) {
        try {
            Integer knowledgeId = ((Number) params.get("knowledgeId")).intValue();
            Integer categoryId = params.containsKey("categoryId") ? ((Number) params.get("categoryId")).intValue() : null;

            List<KnowledgePoint> points = new ArrayList<>();
            if (knowledgeId != null) {
                KnowledgePoint p = knowledgePointRepository.findById(knowledgeId).orElse(null);
                if (p != null) points.add(p);
            } else if (categoryId != null) {
                points = knowledgePointRepository.findByCategoryIdOrderBySortOrder(categoryId);
            }

            if (points.isEmpty()) {
                return new ResultVO<>(-1, "未找到知识点", null);
            }

            StringBuilder prompt = new StringBuilder();
            prompt.append("## AI知识点总结\n\n");
            prompt.append("请总结以下知识点，生成一份结构化的知识卡片。\n\n");
            prompt.append("### 知识点内容\n");
            for (KnowledgePoint p : points) {
                prompt.append("#### ").append(p.getTitle()).append("\n");
                prompt.append(p.getContent()).append("\n\n");
            }

            prompt.append("\n### 总结要求\n");
            prompt.append("1. 提炼核心概念\n");
            prompt.append("2. 构建知识框架\n");
            prompt.append("3. 列出关键要点\n");
            prompt.append("4. 提供记忆技巧\n");
            prompt.append("5. 给出相关题目示例\n");

            String response = aiChatService.chat(prompt.toString());

            Map<String, Object> result = new HashMap<>();
            result.put("knowledgeCount", points.size());
            result.put("summary", response);
            List<String> titles = points.stream().map(KnowledgePoint::getTitle).collect(java.util.stream.Collectors.toList());
            result.put("knowledgeTitles", titles);

            return new ResultVO<>(0, "总结完成", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "总结失败: " + e.getMessage(), null);
        }
    }

    @PostMapping("/generate-exam")
    ResultVO<Map<String, Object>> generateExam(@RequestBody Map<String, Object> params) {
        try {
            String title = (String) params.get("title");
            Integer categoryId = params.containsKey("categoryId") ? ((Number) params.get("categoryId")).intValue() : null;
            Integer questionCount = params.containsKey("questionCount") ? ((Number) params.get("questionCount")).intValue() : 10;
            String difficulty = (String) params.get("difficulty");
            String questionTypes = (String) params.get("questionTypes");

            StringBuilder prompt = new StringBuilder();
            prompt.append("## AI试卷生成\n\n");
            prompt.append("请根据以下要求生成一份模拟试卷。\n\n");
            prompt.append("### 试卷信息\n");
            prompt.append("试卷名称：").append(title != null ? title : "模拟测试").append("\n");
            if (categoryId != null) {
                prompt.append("学科分类ID：").append(categoryId).append("\n");
            }
            prompt.append("题目数量：").append(questionCount).append("\n");
            if (difficulty != null) {
                prompt.append("难度等级：").append(difficulty).append("\n");
            }
            if (questionTypes != null) {
                prompt.append("题型：").append(questionTypes).append("\n");
            }

            prompt.append("\n### 生成要求\n");
            prompt.append("1. 生成").append(questionCount).append("道题目\n");
            prompt.append("2. 包含单选、多选、判断题\n");
            prompt.append("3. 给出正确答案和解析\n");
            prompt.append("4. 标注难度等级\n");
            prompt.append("5. 按JSON格式输出，格式如下：\n");
            prompt.append("{\"questions\":[{\"questionName\":\"题目名称\",\"questionDescription\":\"题目描述\",\"options\":[\"A.选项1\",\"B.选项2\",\"C.选项3\",\"D.选项4\"],\"answer\":\"A\",\"analysis\":\"解析\",\"difficulty\":\"中等\"}]}\n");

            String response = aiChatService.chat(prompt.toString());

            Map<String, Object> result = new HashMap<>();
            result.put("title", title != null ? title : "模拟测试");
            result.put("questionCount", questionCount);
            result.put("generatedContent", response);

            return new ResultVO<>(0, "试卷生成完成", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "生成失败: " + e.getMessage(), null);
        }
    }

    @GetMapping("/learning-advice")
    ResultVO<Map<String, Object>> learningAdvice(@RequestParam String userId) {
        try {
            List<WrongQuestion> wrongs = wrongQuestionRepository.findByUserIdOrderByWrongCountDesc(userId);
            List<Question> questions = questionRepository.findAll();

            StringBuilder prompt = new StringBuilder();
            prompt.append("## AI学习建议\n\n");
            prompt.append("请根据用户的学习数据提供个性化学习建议。\n\n");
            prompt.append("### 用户数据\n");
            prompt.append("错题数量：").append(wrongs.size()).append("\n");
            if (!wrongs.isEmpty()) {
                prompt.append("错题列表（按错误次数排序）：\n");
                for (int i = 0; i < Math.min(5, wrongs.size()); i++) {
                    WrongQuestion w = wrongs.get(i);
                    Question q = questionRepository.findById(w.getQuestionId() != null ? w.getQuestionId().toString() : "").orElse(null);
                    prompt.append("- ").append(i + 1).append(". ").append(q != null ? q.getQuestionName() : "未知题目")
                            .append("（错误").append(w.getWrongCount()).append("次）\n");
                }
            }
            prompt.append("总题目数量：").append(questions.size()).append("\n");

            prompt.append("\n### 建议要求\n");
            prompt.append("1. 分析薄弱知识点\n");
            prompt.append("2. 制定学习计划\n");
            prompt.append("3. 推荐练习重点\n");
            prompt.append("4. 给出学习技巧\n");
            prompt.append("5. 评估当前学习状态\n");

            String response = aiChatService.chat(prompt.toString());

            Map<String, Object> result = new HashMap<>();
            result.put("wrongCount", wrongs.size());
            result.put("totalQuestions", questions.size());
            result.put("advice", response);

            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败: " + e.getMessage(), null);
        }
    }

    private List<Map<String, Object>> recommendSimilarQuestions(Integer categoryId, String excludeQuestionId, int limit) {
        List<Question> questions = questionRepository.findByQuestionCategoryId(categoryId);
        List<Map<String, Object>> result = new ArrayList<>();
        int count = 0;
        for (Question q : questions) {
            if (q.getQuestionId().equals(excludeQuestionId)) continue;
            if (count >= limit) break;
            Map<String, Object> item = new HashMap<>();
            item.put("questionId", q.getQuestionId());
            item.put("questionName", q.getQuestionName());
            result.add(item);
            count++;
        }
        return result;
    }
}
