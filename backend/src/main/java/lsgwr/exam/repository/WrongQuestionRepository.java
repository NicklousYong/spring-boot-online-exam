package lsgwr.exam.repository;

import lsgwr.exam.entity.WrongQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WrongQuestionRepository extends JpaRepository<WrongQuestion, Integer> {
    List<WrongQuestion> findByUserId(String userId);
    List<WrongQuestion> findByUserIdAndMasteryLevel(String userId, Integer masteryLevel);
    WrongQuestion findByUserIdAndQuestionId(String userId, Integer questionId);
    void deleteByUserIdAndQuestionId(String userId, Integer questionId);
    List<WrongQuestion> findByUserIdOrderByWrongCountDesc(String userId);
}
