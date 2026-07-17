package lsgwr.exam.repository;

import lsgwr.exam.entity.PlanTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;
import java.util.List;

public interface PlanTaskRepository extends JpaRepository<PlanTask, Integer> {
    List<PlanTask> findByPlanIdOrderByTargetDateAsc(Integer planId);
    List<PlanTask> findByPlanIdAndStatusOrderByTargetDateAsc(Integer planId, Integer status);
    List<PlanTask> findByPlanIdAndTargetDate(Integer planId, Date date);
    List<PlanTask> findByPlanIdAndTargetDateBetweenOrderByTargetDateAsc(Integer planId, Date start, Date end);
}
