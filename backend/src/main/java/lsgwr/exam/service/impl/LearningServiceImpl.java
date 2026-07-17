package lsgwr.exam.service.impl;

import lsgwr.exam.entity.LearningRecord;
import lsgwr.exam.entity.UserStatistics;
import lsgwr.exam.repository.LearningRecordRepository;
import lsgwr.exam.repository.UserStatisticsRepository;
import lsgwr.exam.service.LearningService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
public class LearningServiceImpl implements LearningService {

    @Resource
    private LearningRecordRepository learningRecordRepository;

    @Resource
    private UserStatisticsRepository userStatisticsRepository;

    @Override
    public UserStatistics getUserStatistics(String userId) {
        UserStatistics stats = userStatisticsRepository.findByUserId(userId);
        if (stats == null) {
            stats = new UserStatistics();
            stats.setUserId(userId);
            stats = userStatisticsRepository.save(stats);
        }
        return stats;
    }

    @Override
    public List<LearningRecord> getDailyRecords(String userId, Date startDate, Date endDate) {
        return learningRecordRepository.findByUserIdAndDateBetweenOrderByDateDesc(userId, startDate, endDate);
    }

    @Override
    public Map<String, Object> getWeeklyReport(String userId) {
        Map<String, Object> result = new HashMap<>();

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -7);
        Date startDate = cal.getTime();
        Date endDate = new Date();

        List<LearningRecord> records = getDailyRecords(userId, startDate, endDate);

        int totalMinutes = 0;
        int totalQuestions = 0;
        int totalCorrect = 0;
        int studyDays = 0;

        for (LearningRecord record : records) {
            totalMinutes += record.getStudyMinutes();
            totalQuestions += record.getTotalQuestions();
            totalCorrect += record.getCorrectCount();
            if (record.getStudyMinutes() > 0 || record.getTotalQuestions() > 0) {
                studyDays++;
            }
        }

        result.put("totalMinutes", totalMinutes);
        result.put("totalQuestions", totalQuestions);
        result.put("totalCorrect", totalCorrect);
        result.put("accuracyRate", totalQuestions > 0 ? (double) totalCorrect / totalQuestions * 100 : 0);
        result.put("studyDays", studyDays);
        result.put("dailyRecords", records);

        return result;
    }

    @Override
    public Map<String, Object> getCategoryStats(String userId) {
        Map<String, Object> result = new HashMap<>();
        Map<Integer, Map<String, Integer>> categoryMap = new HashMap<>();

        List<LearningRecord> records = learningRecordRepository.findByUserIdOrderByDateDesc(userId);
        for (LearningRecord record : records) {
            Integer categoryId = record.getCategoryId();
            if (categoryId == null) continue;

            if (!categoryMap.containsKey(categoryId)) {
                Map<String, Integer> catStats = new HashMap<>();
                catStats.put("totalQuestions", 0);
                catStats.put("correctCount", 0);
                catStats.put("studyMinutes", 0);
                categoryMap.put(categoryId, catStats);
            }

            Map<String, Integer> catStats = categoryMap.get(categoryId);
            catStats.put("totalQuestions", catStats.get("totalQuestions") + record.getTotalQuestions());
            catStats.put("correctCount", catStats.get("correctCount") + record.getCorrectCount());
            catStats.put("studyMinutes", catStats.get("studyMinutes") + record.getStudyMinutes());
        }

        result.put("categoryStats", categoryMap);
        return result;
    }

    @Override
    public void recordAnswer(String userId, Integer categoryId, boolean isCorrect) {
        Date today = new Date();
        LearningRecord record = learningRecordRepository.findByUserIdAndDate(userId, today);

        if (record == null) {
            record = new LearningRecord();
            record.setUserId(userId);
            record.setDate(today);
            record.setCreateTime(new Date());
        }

        record.setTotalQuestions(record.getTotalQuestions() + 1);
        if (isCorrect) {
            record.setCorrectCount(record.getCorrectCount() + 1);
        }
        if (categoryId != null) {
            record.setCategoryId(categoryId);
        }

        learningRecordRepository.save(record);

        updateUserStatistics(userId);
    }

    @Override
    public void addStudyMinutes(String userId, int minutes) {
        Date today = new Date();
        LearningRecord record = learningRecordRepository.findByUserIdAndDate(userId, today);

        if (record == null) {
            record = new LearningRecord();
            record.setUserId(userId);
            record.setDate(today);
            record.setCreateTime(new Date());
        }

        record.setStudyMinutes(record.getStudyMinutes() + minutes);
        learningRecordRepository.save(record);

        updateUserStatistics(userId);
    }

    private void updateUserStatistics(String userId) {
        UserStatistics stats = userStatisticsRepository.findByUserId(userId);
        if (stats == null) {
            stats = new UserStatistics();
            stats.setUserId(userId);
        }

        List<LearningRecord> allRecords = learningRecordRepository.findByUserIdOrderByDateDesc(userId);
        int totalMinutes = 0;
        int totalQuestions = 0;
        int totalCorrect = 0;
        Set<Date> studyDays = new HashSet<>();

        for (LearningRecord record : allRecords) {
            totalMinutes += record.getStudyMinutes();
            totalQuestions += record.getTotalQuestions();
            totalCorrect += record.getCorrectCount();
            if (record.getStudyMinutes() > 0 || record.getTotalQuestions() > 0) {
                studyDays.add(record.getDate());
            }
        }

        stats.setTotalStudyDays(studyDays.size());
        stats.setTotalStudyMinutes(totalMinutes);
        stats.setTotalQuestions(totalQuestions);
        stats.setTotalCorrect(totalCorrect);
        stats.setUpdateTime(new Date());

        userStatisticsRepository.save(stats);
    }
}
