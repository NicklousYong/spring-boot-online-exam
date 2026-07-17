package lsgwr.exam.service.impl;

import lsgwr.exam.entity.MockExamAnswer;
import lsgwr.exam.entity.MockExamRecord;
import lsgwr.exam.entity.Question;
import lsgwr.exam.repository.MockExamAnswerRepository;
import lsgwr.exam.repository.MockExamRecordRepository;
import lsgwr.exam.repository.QuestionRepository;
import lsgwr.exam.service.ExamRecordService;
import lsgwr.exam.service.WrongQuestionService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
public class ExamRecordServiceImpl implements ExamRecordService {

    @Resource
    private MockExamRecordRepository mockExamRecordRepository;

    @Resource
    private MockExamAnswerRepository mockExamAnswerRepository;

    @Resource
    private QuestionRepository questionRepository;

    @Resource
    private WrongQuestionService wrongQuestionService;

    @Override
    public MockExamRecord startExam(String userId, Integer examId) {
        MockExamRecord record = new MockExamRecord();
        record.setUserId(userId);
        record.setExamId(examId);
        record.setStatus(0);
        record.setCreateTime(new Date());
        return mockExamRecordRepository.save(record);
    }

    @Override
    public Map<String, Object> submitExam(Integer recordId, List<Map<String, Object>> answers) {
        MockExamRecord record = mockExamRecordRepository.findById(recordId).orElse(null);
        if (record == null) {
            return null;
        }

        int correctCount = 0;
        int wrongCount = 0;
        int totalTime = 0;

        for (Map<String, Object> answerMap : answers) {
            String questionIdStr = String.valueOf(answerMap.get("questionId"));
            String userAnswer = (String) answerMap.get("userAnswer");
            Integer answerTime = answerMap.get("answerTime") != null ? ((Number) answerMap.get("answerTime")).intValue() : 0;
            Integer questionIdInt = null;
            try {
                questionIdInt = Integer.parseInt(questionIdStr);
            } catch (NumberFormatException e) {
                questionIdInt = 0;
            }

            Question question = questionRepository.findById(questionIdStr).orElse(null);
            boolean isCorrect = false;
            if (question != null && question.getQuestionAnswerOptionIds() != null) {
                isCorrect = question.getQuestionAnswerOptionIds().trim().equalsIgnoreCase(userAnswer != null ? userAnswer.trim() : "");
            }

            if (isCorrect) {
                correctCount++;
            } else {
                wrongCount++;
                if (questionIdInt > 0) {
                    wrongQuestionService.addOrUpdate(record.getUserId(), questionIdInt);
                }
            }

            totalTime += answerTime;

            MockExamAnswer examAnswer = new MockExamAnswer();
            examAnswer.setRecordId(recordId);
            examAnswer.setQuestionId(questionIdInt);
            examAnswer.setUserAnswer(userAnswer);
            examAnswer.setIsCorrect(isCorrect);
            examAnswer.setAnswerTime(answerTime);
            mockExamAnswerRepository.save(examAnswer);
        }

        int totalQuestions = correctCount + wrongCount;
        double score = totalQuestions > 0 ? (double) correctCount / totalQuestions * 100 : 0;

        record.setCorrectCount(correctCount);
        record.setWrongCount(wrongCount);
        record.setTotalTime(totalTime);
        record.setScore(score);
        record.setStatus(1);
        record.setSubmitTime(new Date());
        mockExamRecordRepository.save(record);

        Map<String, Object> result = new HashMap<>();
        result.put("recordId", recordId);
        result.put("score", score);
        result.put("correctCount", correctCount);
        result.put("wrongCount", wrongCount);
        result.put("totalTime", totalTime);
        result.put("totalQuestions", totalQuestions);
        return result;
    }

    @Override
    public Map<String, Object> getExamRecordDetail(Integer recordId) {
        MockExamRecord record = mockExamRecordRepository.findById(recordId).orElse(null);
        if (record == null) {
            return null;
        }

        List<MockExamAnswer> answers = mockExamAnswerRepository.findByRecordId(recordId);
        List<Map<String, Object>> answerDetails = new ArrayList<>();

        for (MockExamAnswer answer : answers) {
            String questionIdStr = String.valueOf(answer.getQuestionId());
            Question question = questionRepository.findById(questionIdStr).orElse(null);
            Map<String, Object> detail = new HashMap<>();
            detail.put("answerId", answer.getId());
            detail.put("questionId", answer.getQuestionId());
            detail.put("userAnswer", answer.getUserAnswer());
            detail.put("isCorrect", answer.getIsCorrect());
            detail.put("answerTime", answer.getAnswerTime());
            if (question != null) {
                detail.put("questionContent", question.getQuestionDescription());
                detail.put("correctAnswer", question.getQuestionAnswerOptionIds());
                detail.put("questionType", question.getQuestionTypeId());
            }
            answerDetails.add(detail);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("record", record);
        result.put("answers", answerDetails);
        return result;
    }

    @Override
    public List<MockExamRecord> getUserRecords(String userId) {
        return mockExamRecordRepository.findByUserIdOrderByCreateTimeDesc(userId);
    }
}
