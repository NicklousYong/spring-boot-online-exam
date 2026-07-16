package lsgwr.exam.repository;

import lsgwr.exam.entity.QuestionTagRel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionTagRelRepository extends JpaRepository<QuestionTagRel, Integer> {
    List<QuestionTagRel> findByQuestionId(String questionId);
    List<QuestionTagRel> findByQuestionTagId(Integer questionTagId);
    void deleteByQuestionId(String questionId);
}
