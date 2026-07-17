package lsgwr.exam.repository;

import lsgwr.exam.entity.LearningRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;
import java.util.List;

public interface LearningRecordRepository extends JpaRepository<LearningRecord, Integer> {
    List<LearningRecord> findByUserIdAndDateBetweenOrderByDateDesc(String userId, Date startDate, Date endDate);
    LearningRecord findByUserIdAndDate(String userId, Date date);
    List<LearningRecord> findByUserIdOrderByDateDesc(String userId);
}
