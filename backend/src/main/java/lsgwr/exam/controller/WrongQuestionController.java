package lsgwr.exam.controller;

import lsgwr.exam.entity.Question;
import lsgwr.exam.entity.WrongQuestion;
import lsgwr.exam.repository.QuestionRepository;
import lsgwr.exam.service.WrongQuestionService;
import lsgwr.exam.vo.ResultVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wrong")
public class WrongQuestionController {

    @Resource
    private WrongQuestionService wrongQuestionService;

    @Resource
    private QuestionRepository questionRepository;

    @GetMapping("/list")
    ResultVO<List<Map<String, Object>>> getList(@RequestParam String userId) {
        try {
            List<WrongQuestion> wrongQuestions = wrongQuestionService.findByUserId(userId);
            List<Map<String, Object>> result = new ArrayList<>();
            for (WrongQuestion wq : wrongQuestions) {
                String questionIdStr = String.valueOf(wq.getQuestionId());
                Question question = questionRepository.findById(questionIdStr).orElse(null);
                Map<String, Object> item = new HashMap<>();
                item.put("wrongId", wq.getId());
                item.put("questionId", wq.getQuestionId());
                item.put("wrongCount", wq.getWrongCount());
                item.put("lastWrongTime", wq.getLastWrongTime());
                item.put("masteryLevel", wq.getMasteryLevel());
                item.put("note", wq.getNote());
                if (question != null) {
                    item.put("questionContent", question.getQuestionDescription());
                    item.put("questionType", question.getQuestionTypeId());
                    item.put("categoryId", question.getQuestionCategoryId());
                    item.put("answer", question.getQuestionAnswerOptionIds());
                }
                result.add(item);
            }
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/list-by-mastery")
    ResultVO<List<Map<String, Object>>> getListByMastery(@RequestParam String userId, @RequestParam Integer masteryLevel) {
        try {
            List<WrongQuestion> wrongQuestions = wrongQuestionService.findByUserIdAndMasteryLevel(userId, masteryLevel);
            List<Map<String, Object>> result = new ArrayList<>();
            for (WrongQuestion wq : wrongQuestions) {
                String questionIdStr = String.valueOf(wq.getQuestionId());
                Question question = questionRepository.findById(questionIdStr).orElse(null);
                Map<String, Object> item = new HashMap<>();
                item.put("wrongId", wq.getId());
                item.put("questionId", wq.getQuestionId());
                item.put("wrongCount", wq.getWrongCount());
                item.put("masteryLevel", wq.getMasteryLevel());
                if (question != null) {
                    item.put("questionContent", question.getQuestionDescription());
                }
                result.add(item);
            }
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @PostMapping("/add")
    ResultVO<WrongQuestion> add(@RequestBody Map<String, Object> params) {
        try {
            String userId = (String) params.get("userId");
            Integer questionId = ((Number) params.get("questionId")).intValue();
            WrongQuestion result = wrongQuestionService.addOrUpdate(userId, questionId);
            return new ResultVO<>(0, "添加成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "添加失败", null);
        }
    }

    @PutMapping("/mastery/{id}")
    ResultVO<Void> updateMastery(@PathVariable Integer id, @RequestBody Map<String, Object> params) {
        try {
            Integer masteryLevel = ((Number) params.get("masteryLevel")).intValue();
            wrongQuestionService.updateMasteryLevel(id, masteryLevel);
            return new ResultVO<>(0, "更新成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "更新失败", null);
        }
    }

    @DeleteMapping("/remove")
    ResultVO<Void> remove(@RequestParam String userId, @RequestParam Integer questionId) {
        try {
            wrongQuestionService.remove(userId, questionId);
            return new ResultVO<>(0, "移除成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "移除失败", null);
        }
    }
}
