package lsgwr.exam.repository;

import lsgwr.exam.entity.MockExamRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MockExamRecordRepository extends JpaRepository<MockExamRecord, Integer> {
    List<MockExamRecord> findByUserIdOrderByCreateTimeDesc(String userId);
    List<MockExamRecord> findByExamIdAndStatus(Integer examId, Integer status);
}
