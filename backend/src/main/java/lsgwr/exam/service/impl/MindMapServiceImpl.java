package lsgwr.exam.service.impl;

import lsgwr.exam.entity.MindMap;
import lsgwr.exam.repository.MindMapRepository;
import lsgwr.exam.service.MindMapService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class MindMapServiceImpl implements MindMapService {

    @Resource
    private MindMapRepository mindMapRepository;

    @Override
    public List<MindMap> findAll() {
        return mindMapRepository.findAll();
    }

    @Override
    public List<MindMap> findByCategoryId(Integer categoryId) {
        return mindMapRepository.findByCategoryId(categoryId);
    }

    @Override
    public List<MindMap> searchByName(String name) {
        return mindMapRepository.findByNameContaining(name);
    }

    @Override
    public MindMap findById(Integer id) {
        return mindMapRepository.findById(id).orElse(null);
    }

    @Override
    public MindMap save(MindMap mindMap) {
        return mindMapRepository.save(mindMap);
    }

    @Override
    public void deleteById(Integer id) {
        mindMapRepository.deleteById(id);
    }
}
