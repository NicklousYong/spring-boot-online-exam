package lsgwr.exam.controller;

import lsgwr.exam.entity.UserStatistics;
import lsgwr.exam.service.LearningService;
import lsgwr.exam.vo.ResultVO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Resource
    private LearningService learningService;

    @GetMapping("/user")
    ResultVO<UserStatistics> getUserStatistics(@RequestParam String userId) {
        try {
            return new ResultVO<>(0, "获取成功", learningService.getUserStatistics(userId));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/daily")
    ResultVO<java.util.List<lsgwr.exam.entity.LearningRecord>> getDailyRecords(
            @RequestParam String userId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        try {
            return new ResultVO<>(0, "获取成功", learningService.getDailyRecords(userId, startDate, endDate));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/weekly")
    ResultVO<Map<String, Object>> getWeeklyReport(@RequestParam String userId) {
        try {
            return new ResultVO<>(0, "获取成功", learningService.getWeeklyReport(userId));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/category")
    ResultVO<Map<String, Object>> getCategoryStats(@RequestParam String userId) {
        try {
            return new ResultVO<>(0, "获取成功", learningService.getCategoryStats(userId));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @PostMapping("/record-answer")
    ResultVO<Void> recordAnswer(@RequestBody Map<String, Object> params) {
        try {
            String userId = (String) params.get("userId");
            Integer categoryId = params.get("categoryId") != null ? ((Number) params.get("categoryId")).intValue() : null;
            Boolean isCorrect = (Boolean) params.get("isCorrect");
            learningService.recordAnswer(userId, categoryId, isCorrect);
            return new ResultVO<>(0, "记录成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "记录失败", null);
        }
    }

    @PostMapping("/add-study-time")
    ResultVO<Void> addStudyTime(@RequestBody Map<String, Object> params) {
        try {
            String userId = (String) params.get("userId");
            Integer minutes = ((Number) params.get("minutes")).intValue();
            learningService.addStudyMinutes(userId, minutes);
            return new ResultVO<>(0, "记录成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "记录失败", null);
        }
    }
}
