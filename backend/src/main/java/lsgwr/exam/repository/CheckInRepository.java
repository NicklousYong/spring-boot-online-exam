package lsgwr.exam.repository;

import lsgwr.exam.entity.CheckIn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;
import java.util.List;

public interface CheckInRepository extends JpaRepository<CheckIn, Integer> {
    CheckIn findByUserIdAndDate(String userId, Date date);
    List<CheckIn> findByUserIdAndDateBetweenOrderByDateDesc(String userId, Date startDate, Date endDate);
    List<CheckIn> findByUserIdOrderByDateDesc(String userId);
}
