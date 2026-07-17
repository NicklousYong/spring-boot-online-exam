package lsgwr.exam.repository;

import lsgwr.exam.entity.KnowledgeMastery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KnowledgeMasteryRepository extends JpaRepository<KnowledgeMastery, Integer> {
    List<KnowledgeMastery> findByUserId(String userId);
    KnowledgeMastery findByUserIdAndCategoryId(String userId, Integer categoryId);
}
