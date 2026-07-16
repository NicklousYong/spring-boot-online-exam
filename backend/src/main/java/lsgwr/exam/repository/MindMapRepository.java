package lsgwr.exam.repository;

import lsgwr.exam.entity.MindMap;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MindMapRepository extends JpaRepository<MindMap, Integer> {
    List<MindMap> findByCategoryId(Integer categoryId);
    List<MindMap> findByNameContaining(String name);
}
