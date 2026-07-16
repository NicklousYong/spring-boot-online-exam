package lsgwr.exam.service.impl;

import lsgwr.exam.entity.KnowledgePoint;
import lsgwr.exam.repository.KnowledgePointRepository;
import lsgwr.exam.service.KnowledgePointService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service
public class KnowledgePointServiceImpl implements KnowledgePointService {

    @Resource
    private KnowledgePointRepository knowledgePointRepository;

    @Override
    public List<KnowledgePoint> findByCategoryId(Integer categoryId) {
        return knowledgePointRepository.findByCategoryIdOrderBySortOrder(categoryId);
    }

    @Override
    public List<KnowledgePoint> findByModule(String module) {
        return knowledgePointRepository.findByModuleOrderBySortOrder(module);
    }

    @Override
    public List<KnowledgePoint> findByCategoryIdAndModule(Integer categoryId, String module) {
        return knowledgePointRepository.findByCategoryIdAndModuleOrderBySortOrder(categoryId, module);
    }

    @Override
    public List<KnowledgePoint> findAll() {
        return knowledgePointRepository.findAll();
    }

    @Override
    public KnowledgePoint findById(Integer id) {
        return knowledgePointRepository.findById(id).orElse(null);
    }

    @Override
    public KnowledgePoint save(KnowledgePoint knowledgePoint) {
        return knowledgePointRepository.save(knowledgePoint);
    }

    @Override
    public void deleteById(Integer id) {
        knowledgePointRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void batchSave(List<KnowledgePoint> knowledgePoints) {
        knowledgePointRepository.saveAll(knowledgePoints);
    }
}
