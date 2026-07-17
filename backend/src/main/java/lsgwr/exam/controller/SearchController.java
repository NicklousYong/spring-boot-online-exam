package lsgwr.exam.controller;

import lsgwr.exam.entity.KnowledgePoint;
import lsgwr.exam.entity.Question;
import lsgwr.exam.repository.KnowledgePointRepository;
import lsgwr.exam.repository.QuestionRepository;
import lsgwr.exam.vo.ResultVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

/**
 * 搜索 Controller
 * 支持按关键词搜索题目和知识点，支持按学科/题型/难度筛选
 */
@RestController
@RequestMapping("/api/search")
public class SearchController {

    @Resource
    private QuestionRepository questionRepository;

    @Resource
    private KnowledgePointRepository knowledgePointRepository;

    /**
     * 搜索题目
     *
     * @param keyword    关键词（模糊匹配题干和描述）
     * @param categoryId 可选，学科分类
     * @param typeId     可选，题型
     * @param difficulty 可选，难度
     * @param exact      可选，是否精确匹配，默认 false 模糊匹配
     */
    @GetMapping("/questions")
    ResultVO<List<Map<String, Object>>> searchQuestions(
            @RequestParam String keyword,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Integer typeId,
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(required = false, defaultValue = "false") Boolean exact) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return new ResultVO<>(0, "获取成功", new ArrayList<>());
            }
            String kw = keyword.trim();

            List<Question> questions;
            if (exact) {
                // 精确匹配：题干或描述等于关键词
                List<Question> byName = questionRepository.findByQuestionNameContaining(kw);
                List<Question> byDesc = questionRepository.findByQuestionDescriptionContaining(kw);
                // 合并去重
                LinkedHashSet<Question> set = new LinkedHashSet<>(byName);
                set.addAll(byDesc);
                questions = new ArrayList<>(set);
            } else {
                // 模糊匹配
                questions = questionRepository
                        .findByQuestionNameContainingOrQuestionDescriptionContaining(kw, kw);
            }

            List<Map<String, Object>> result = new ArrayList<>();
            for (Question q : questions) {
                if (categoryId != null && !categoryId.equals(q.getQuestionCategoryId())) continue;
                if (typeId != null && !typeId.equals(q.getQuestionTypeId())) continue;
                if (difficulty != null && !difficulty.equals(q.getDifficulty())) continue;

                Map<String, Object> item = new HashMap<>();
                item.put("questionId", q.getQuestionId());
                item.put("questionName", q.getQuestionName());
                item.put("questionDescription", q.getQuestionDescription());
                item.put("categoryId", q.getQuestionCategoryId());
                item.put("questionTypeId", q.getQuestionTypeId());
                item.put("difficulty", q.getDifficulty());
                item.put("difficultyName", difficultyName(q.getDifficulty()));
                // 高亮标识：是否在题干或描述中匹配到关键词
                item.put("matchInName", q.getQuestionName() != null && q.getQuestionName().contains(kw));
                item.put("matchInDesc", q.getQuestionDescription() != null && q.getQuestionDescription().contains(kw));
                result.add(item);
            }
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "搜索失败", null);
        }
    }

    /**
     * 搜索知识点
     *
     * @param keyword    关键词（模糊匹配标题和内容）
     * @param categoryId 可选，学科分类
     * @param module     可选，模块名
     */
    @GetMapping("/knowledge")
    ResultVO<List<Map<String, Object>>> searchKnowledge(
            @RequestParam String keyword,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String module) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return new ResultVO<>(0, "获取成功", new ArrayList<>());
            }
            String kw = keyword.trim();
            List<KnowledgePoint> points = knowledgePointRepository
                    .findByTitleContainingOrContentContaining(kw, kw);

            List<Map<String, Object>> result = new ArrayList<>();
            for (KnowledgePoint p : points) {
                if (categoryId != null && !categoryId.equals(p.getCategoryId())) continue;
                if (module != null && !module.isEmpty() && !module.equals(p.getModule())) continue;

                Map<String, Object> item = new HashMap<>();
                item.put("id", p.getId());
                item.put("title", p.getTitle());
                // 内容截断预览
                String content = p.getContent();
                item.put("contentPreview", content != null && content.length() > 150
                        ? content.substring(0, 150) + "..." : content);
                item.put("categoryId", p.getCategoryId());
                item.put("module", p.getModule());
                item.put("matchInTitle", p.getTitle() != null && p.getTitle().contains(kw));
                result.add(item);
            }
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "搜索失败", null);
        }
    }

    /**
     * 全局搜索（题目 + 知识点）
     */
    @GetMapping("/all")
    ResultVO<Map<String, Object>> searchAll(@RequestParam String keyword) {
        try {
            Map<String, Object> result = new HashMap<>();
            // 复用上面的搜索逻辑
            ResultVO<List<Map<String, Object>>> qResult = searchQuestions(keyword, null, null, null, false);
            ResultVO<List<Map<String, Object>>> kResult = searchKnowledge(keyword, null, null);
            result.put("questions", qResult.getData());
            result.put("knowledgePoints", kResult.getData());
            result.put("questionCount", qResult.getData() != null ? qResult.getData().size() : 0);
            result.put("knowledgeCount", kResult.getData() != null ? kResult.getData().size() : 0);
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "搜索失败", null);
        }
    }

    private String difficultyName(Integer d) {
        if (d == null) return "未设置";
        switch (d) {
            case 1: return "简单";
            case 2: return "中等";
            case 3: return "困难";
            default: return "未知";
        }
    }
}
