package lsgwr.exam.service;

import lsgwr.exam.entity.LearningRecord;
import lsgwr.exam.entity.UserStatistics;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface LearningService {
    UserStatistics getUserStatistics(String userId);
    List<LearningRecord> getDailyRecords(String userId, Date startDate, Date endDate);
    Map<String, Object> getWeeklyReport(String userId);
    Map<String, Object> getCategoryStats(String userId);
    void recordAnswer(String userId, Integer categoryId, boolean isCorrect);
    void addStudyMinutes(String userId, int minutes);
}
