/***********************************************************
 * @Description :
 * @author      : 梁山广(Laing Shan Guang)
 * @date        : 2019-05-14 08:25
 * @email       : liangshanguang2@gmail.com
 ***********************************************************/
package lsgwr.exam.repository;

import lsgwr.exam.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, String> {
    List<Question> findByQuestionTypeId(Integer id);
    List<Question> findByQuestionCategoryId(Integer categoryId);
    List<Question> findByDifficulty(Integer difficulty);
    List<Question> findByQuestionCategoryIdAndDifficulty(Integer categoryId, Integer difficulty);
    List<Question> findByQuestionNameContainingOrQuestionDescriptionContaining(String name, String description);
    List<Question> findByQuestionDescriptionContaining(String keyword);
    List<Question> findByQuestionNameContaining(String keyword);

    @Query("select q from Question q order by q.updateTime desc")
    List<Question> findAll();
}
