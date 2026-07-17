package lsgwr.exam.service;

import lsgwr.exam.entity.MockExamRecord;

import java.util.List;
import java.util.Map;

public interface ExamRecordService {
    MockExamRecord startExam(String userId, Integer examId);
    Map<String, Object> submitExam(Integer recordId, List<Map<String, Object>> answers);
    Map<String, Object> getExamRecordDetail(Integer recordId);
    List<MockExamRecord> getUserRecords(String userId);
}
