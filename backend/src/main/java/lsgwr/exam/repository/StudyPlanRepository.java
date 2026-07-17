package lsgwr.exam.repository;

import lsgwr.exam.entity.StudyPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudyPlanRepository extends JpaRepository<StudyPlan, Integer> {
    List<StudyPlan> findByUserIdOrderByCreateTimeDesc(String userId);
    List<StudyPlan> findByUserIdAndStatusOrderByCreateTimeDesc(String userId, Integer status);
}
