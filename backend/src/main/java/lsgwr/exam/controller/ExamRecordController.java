package lsgwr.exam.controller;

import lsgwr.exam.entity.MockExamRecord;
import lsgwr.exam.service.ExamRecordService;
import lsgwr.exam.vo.ResultVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exam-record")
public class ExamRecordController {

    @Resource
    private ExamRecordService examRecordService;

    @PostMapping("/start")
    ResultVO<MockExamRecord> startExam(@RequestBody Map<String, Object> params) {
        try {
            String userId = (String) params.get("userId");
            Integer examId = params.get("examId") != null ? ((Number) params.get("examId")).intValue() : null;
            MockExamRecord record = examRecordService.startExam(userId, examId);
            return new ResultVO<>(0, "考试开始", record);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "开始失败", null);
        }
    }

    @PostMapping("/submit")
    ResultVO<Map<String, Object>> submitExam(@RequestBody Map<String, Object> params) {
        try {
            Integer recordId = ((Number) params.get("recordId")).intValue();
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> answers = (List<Map<String, Object>>) params.get("answers");
            Map<String, Object> result = examRecordService.submitExam(recordId, answers);
            if (result != null) {
                return new ResultVO<>(0, "提交成功", result);
            } else {
                return new ResultVO<>(-1, "考试记录不存在", null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "提交失败", null);
        }
    }

    @GetMapping("/detail/{id}")
    ResultVO<Map<String, Object>> getDetail(@PathVariable Integer id) {
        try {
            Map<String, Object> result = examRecordService.getExamRecordDetail(id);
            if (result != null) {
                return new ResultVO<>(0, "获取成功", result);
            } else {
                return new ResultVO<>(-1, "记录不存在", null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/records")
    ResultVO<List<MockExamRecord>> getRecords(@RequestParam String userId) {
        try {
            return new ResultVO<>(0, "获取成功", examRecordService.getUserRecords(userId));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }
}
