package lsgwr.exam.repository;

import lsgwr.exam.entity.QuestionTag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionTagRepository extends JpaRepository<QuestionTag, Integer> {
    List<QuestionTag> findByQuestionCategoryId(Integer categoryId);
}
