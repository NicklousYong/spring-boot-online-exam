package lsgwr.exam.repository;

import lsgwr.exam.entity.KnowledgePoint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KnowledgePointRepository extends JpaRepository<KnowledgePoint, Integer> {
    List<KnowledgePoint> findByCategoryIdOrderBySortOrder(Integer categoryId);
    List<KnowledgePoint> findByModuleOrderBySortOrder(String module);
    List<KnowledgePoint> findByCategoryIdAndModuleOrderBySortOrder(Integer categoryId, String module);
    List<KnowledgePoint> findByTitleContaining(String keyword);
    List<KnowledgePoint> findByTitleContainingOrContentContaining(String title, String content);
}
