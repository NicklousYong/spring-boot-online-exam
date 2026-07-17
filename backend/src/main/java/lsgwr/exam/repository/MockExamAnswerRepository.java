package lsgwr.exam.repository;

import lsgwr.exam.entity.MockExamAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MockExamAnswerRepository extends JpaRepository<MockExamAnswer, Integer> {
    List<MockExamAnswer> findByRecordId(Integer recordId);
}
