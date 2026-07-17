package lsgwr.exam.controller;

import lsgwr.exam.service.RecommendService;
import lsgwr.exam.vo.ResultVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recommend")
public class RecommendController {

    @Resource
    private RecommendService recommendService;

    @GetMapping("/questions")
    ResultVO<List<Map<String, Object>>> recommendQuestions(
            @RequestParam String userId,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            return new ResultVO<>(0, "获取成功", recommendService.recommendQuestions(userId, limit));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/path")
    ResultVO<Map<String, Object>> recommendPath(@RequestParam String userId) {
        try {
            return new ResultVO<>(0, "获取成功", recommendService.recommendStudyPath(userId));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }
}
