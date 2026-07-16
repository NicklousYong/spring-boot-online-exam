package lsgwr.exam.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lsgwr.exam.entity.Exam;
import lsgwr.exam.service.WrongQuestionService;
import lsgwr.exam.vo.QuestionVo;
import lsgwr.exam.vo.ResultVO;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@Api(tags = "Wrong Question APIs")
@RequestMapping("/api/wrong-question")
public class WrongQuestionController {

    private final WrongQuestionService wrongQuestionService;

    public WrongQuestionController(WrongQuestionService wrongQuestionService) {
        this.wrongQuestionService = wrongQuestionService;
    }

    @GetMapping("/list")
    @ApiOperation("获取当前用户的错题列表")
    ResultVO<List<QuestionVo>> getWrongQuestions(
            @RequestParam(required = false) Integer categoryId,
            HttpServletRequest request) {
        try {
            String userId = (String) request.getAttribute("user_id");
            List<QuestionVo> list = wrongQuestionService.getWrongQuestions(userId, categoryId);
            return new ResultVO<>(0, "获取成功", list);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @PostMapping("/generate-exam")
    @ApiOperation("根据错题生成试卷")
    ResultVO<Exam> generateWrongExam(
            @RequestBody Map<String, Object> params,
            HttpServletRequest request) {
        try {
            String userId = (String) request.getAttribute("user_id");
            Integer categoryId = params.get("categoryId") != null ? Integer.valueOf(params.get("categoryId").toString()) : null;
            Integer questionCount = params.get("questionCount") != null ? Integer.valueOf(params.get("questionCount").toString()) : null;
            String examName = params.get("examName") != null ? params.get("examName").toString() : null;
            Exam exam = wrongQuestionService.generateWrongExam(userId, categoryId, questionCount, examName);
            return new ResultVO<>(0, "生成成功", exam);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "生成失败：" + e.getMessage(), null);
        }
    }
}
