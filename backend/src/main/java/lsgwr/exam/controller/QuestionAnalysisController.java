package lsgwr.exam.controller;

import lsgwr.exam.entity.Question;
import lsgwr.exam.repository.QuestionRepository;
import lsgwr.exam.vo.ResultVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/question-analysis")
public class QuestionAnalysisController {

    @Resource
    private QuestionRepository questionRepository;

    @GetMapping("/{questionId}")
    ResultVO<Map<String, Object>> getAnalysis(@PathVariable String questionId) {
        try {
            Question question = questionRepository.findById(questionId).orElse(null);
            if (question == null) {
                return new ResultVO<>(-1, "题目不存在", null);
            }

            Map<String, Object> result = new HashMap<>();
            result.put("questionId", question.getQuestionId());
            result.put("questionName", question.getQuestionName());
            result.put("questionDescription", question.getQuestionDescription());
            result.put("analysis", question.getAnalysis());
            result.put("keyPoints", question.getKeyPoints());
            result.put("easyMistakes", question.getEasyMistakes());
            result.put("solutionIdea", question.getSolutionIdea());
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @PutMapping("/{questionId}")
    ResultVO<Question> updateAnalysis(@PathVariable String questionId, @RequestBody Map<String, Object> params) {
        try {
            Question question = questionRepository.findById(questionId).orElse(null);
            if (question == null) {
                return new ResultVO<>(-1, "题目不存在", null);
            }

            if (params.containsKey("analysis")) {
                question.setAnalysis((String) params.get("analysis"));
            }
            if (params.containsKey("keyPoints")) {
                question.setKeyPoints((String) params.get("keyPoints"));
            }
            if (params.containsKey("easyMistakes")) {
                question.setEasyMistakes((String) params.get("easyMistakes"));
            }
            if (params.containsKey("solutionIdea")) {
                question.setSolutionIdea((String) params.get("solutionIdea"));
            }

            Question saved = questionRepository.save(question);
            return new ResultVO<>(0, "更新成功", saved);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "更新失败", null);
        }
    }
}
