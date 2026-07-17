package lsgwr.exam.service;

import lsgwr.exam.entity.WrongQuestion;

import java.util.List;

public interface WrongQuestionService {
    List<WrongQuestion> findByUserId(String userId);
    List<WrongQuestion> findByUserIdAndMasteryLevel(String userId, Integer masteryLevel);
    WrongQuestion addOrUpdate(String userId, Integer questionId);
    void updateMasteryLevel(Integer id, Integer masteryLevel);
    void remove(String userId, Integer questionId);
    WrongQuestion findById(Integer id);
}
