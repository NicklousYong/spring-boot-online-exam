package lsgwr.exam.service;

import lsgwr.exam.entity.Exam;
import lsgwr.exam.vo.QuestionVo;

import java.util.List;

public interface WrongQuestionService {
    List<QuestionVo> getWrongQuestions(String userId, Integer categoryId);
    Exam generateWrongExam(String userId, Integer categoryId, Integer questionCount, String examName);
}
