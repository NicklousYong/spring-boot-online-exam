package lsgwr.exam.repository;

import lsgwr.exam.entity.FavoriteQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FavoriteQuestionRepository extends JpaRepository<FavoriteQuestion, Integer> {
    List<FavoriteQuestion> findByUserIdOrderByCreateTimeDesc(String userId);
    List<FavoriteQuestion> findByUserIdAndFolderNameOrderByCreateTimeDesc(String userId, String folderName);
    FavoriteQuestion findByUserIdAndQuestionId(String userId, String questionId);
    void deleteByUserIdAndQuestionId(String userId, String questionId);

    @Query("SELECT DISTINCT f.folderName FROM FavoriteQuestion f WHERE f.userId = :userId")
    List<String> findDistinctFolderNameByUserId(@Param("userId") String userId);
}
