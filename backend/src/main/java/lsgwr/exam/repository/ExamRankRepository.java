package lsgwr.exam.repository;

import lsgwr.exam.entity.ExamRank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExamRankRepository extends JpaRepository<ExamRank, Integer> {
    List<ExamRank> findByExamIdOrderByRankAsc(Integer examId);
    ExamRank findByExamIdAndUserId(Integer examId, String userId);
    List<ExamRank> findByUserIdOrderByCreateTimeDesc(String userId);

    @Query("SELECT r FROM ExamRank r WHERE r.examId = :examId ORDER BY r.score DESC")
    List<ExamRank> findByExamIdOrderByScoreDesc(@Param("examId") Integer examId);

    List<ExamRank> findTop10ByUserIdOrderByCreateTimeDesc(String userId);
}
