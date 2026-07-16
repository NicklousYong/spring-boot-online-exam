package lsgwr.exam.service;

import lsgwr.exam.entity.KnowledgePoint;

import java.util.List;

public interface KnowledgePointService {
    List<KnowledgePoint> findByCategoryId(Integer categoryId);
    List<KnowledgePoint> findByModule(String module);
    List<KnowledgePoint> findByCategoryIdAndModule(Integer categoryId, String module);
    List<KnowledgePoint> findAll();
    KnowledgePoint findById(Integer id);
    KnowledgePoint save(KnowledgePoint knowledgePoint);
    void deleteById(Integer id);
    void batchSave(List<KnowledgePoint> knowledgePoints);
}
