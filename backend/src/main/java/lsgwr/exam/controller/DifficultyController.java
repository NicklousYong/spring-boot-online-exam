package lsgwr.exam.controller;

import lsgwr.exam.entity.Question;
import lsgwr.exam.repository.QuestionRepository;
import lsgwr.exam.vo.ResultVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

/**
 * 题目难度分级 Controller
 * 提供：按难度筛选题目、难度分布统计、设置题目难度
 */
@RestController
@RequestMapping("/api/difficulty")
public class DifficultyController {

    @Resource
    private QuestionRepository questionRepository;

    /**
     * 按难度获取题目列表
     *
     * @param difficulty 难度等级：1-简单 2-中等 3-困难
     * @param categoryId 可选，按学科筛选
     */
    @GetMapping("/list")
    ResultVO<List<Map<String, Object>>> list(@RequestParam Integer difficulty,
                                              @RequestParam(required = false) Integer categoryId) {
        try {
            List<Question> questions;
            if (categoryId != null) {
                questions = questionRepository.findByQuestionCategoryIdAndDifficulty(categoryId, difficulty);
            } else {
                questions = questionRepository.findByDifficulty(difficulty);
            }
            List<Map<String, Object>> result = new ArrayList<>();
            for (Question q : questions) {
                result.add(buildQuestionSummary(q));
            }
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    /**
     * 题目难度分布统计
     */
    @GetMapping("/distribution")
    ResultVO<Map<String, Object>> distribution(@RequestParam(required = false) Integer categoryId) {
        try {
            List<Question> all;
            if (categoryId != null) {
                all = questionRepository.findByQuestionCategoryId(categoryId);
            } else {
                all = questionRepository.findAll();
            }
            int easy = 0, medium = 0, hard = 0, unset = 0;
            for (Question q : all) {
                Integer d = q.getDifficulty();
                if (d == null) {
                    unset++;
                } else if (d == 1) {
                    easy++;
                } else if (d == 2) {
                    medium++;
                } else if (d == 3) {
                    hard++;
                } else {
                    unset++;
                }
            }
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("easy", easy);
            result.put("medium", medium);
            result.put("hard", hard);
            result.put("unset", unset);
            result.put("total", all.size());
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    /**
     * 更新题目难度
     */
    @PutMapping("/update")
    ResultVO<Void> update(@RequestBody Map<String, Object> params) {
        try {
            String questionId = (String) params.get("questionId");
            Integer difficulty = ((Number) params.get("difficulty")).intValue();
            if (difficulty < 1 || difficulty > 3) {
                return new ResultVO<>(-1, "难度等级应为1-3", null);
            }
            Question q = questionRepository.findById(questionId).orElse(null);
            if (q == null) {
                return new ResultVO<>(-1, "题目不存在", null);
            }
            q.setDifficulty(difficulty);
            questionRepository.save(q);
            return new ResultVO<>(0, "更新成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "更新失败", null);
        }
    }

    /**
     * 根据用户水平推荐难度匹配的题目
     * 简单规则：根据用户最近正确率推荐难度
     * - correctRate < 40%: 推荐简单题(1)
     * - 40% <= correctRate < 75%: 推荐中等题(2)
     * - correctRate >= 75%: 推荐困难题(3)
     *
     * @param correctRate 用户最近正确率（0-100）
     */
    @GetMapping("/recommend")
    ResultVO<List<Map<String, Object>>> recommend(@RequestParam Double correctRate,
                                                    @RequestParam(required = false) Integer categoryId,
                                                    @RequestParam(required = false, defaultValue = "10") Integer limit) {
        try {
            Integer difficulty;
            if (correctRate < 40) {
                difficulty = 1;
            } else if (correctRate < 75) {
                difficulty = 2;
            } else {
                difficulty = 3;
            }
            List<Question> questions;
            if (categoryId != null) {
                questions = questionRepository.findByQuestionCategoryIdAndDifficulty(categoryId, difficulty);
            } else {
                questions = questionRepository.findByDifficulty(difficulty);
            }
            List<Map<String, Object>> result = new ArrayList<>();
            int count = 0;
            for (Question q : questions) {
                if (count >= limit) break;
                result.add(buildQuestionSummary(q));
                count++;
            }
            Map<String, Object> meta = new HashMap<>();
            meta.put("recommendedDifficulty", difficulty);
            meta.put("difficultyName", difficultyName(difficulty));
            // 用包装类把 meta 放进 data 不太方便，这里直接返回题目列表
            return new ResultVO<>(0, "推荐难度：" + difficultyName(difficulty), result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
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

    private Map<String, Object> buildQuestionSummary(Question q) {
        Map<String, Object> item = new HashMap<>();
        item.put("questionId", q.getQuestionId());
        item.put("questionName", q.getQuestionName());
        item.put("questionDescription", q.getQuestionDescription());
        item.put("categoryId", q.getQuestionCategoryId());
        item.put("questionTypeId", q.getQuestionTypeId());
        item.put("difficulty", q.getDifficulty());
        item.put("difficultyName", difficultyName(q.getDifficulty()));
        return item;
    }
}
