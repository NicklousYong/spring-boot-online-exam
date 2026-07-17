package lsgwr.exam.repository;

import lsgwr.exam.entity.UserStatistics;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserStatisticsRepository extends JpaRepository<UserStatistics, Integer> {
    UserStatistics findByUserId(String userId);
}
