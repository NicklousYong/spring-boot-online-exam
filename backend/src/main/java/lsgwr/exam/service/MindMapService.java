package lsgwr.exam.service;

import lsgwr.exam.entity.MindMap;

import java.util.List;

public interface MindMapService {
    List<MindMap> findAll();
    List<MindMap> findByCategoryId(Integer categoryId);
    List<MindMap> searchByName(String name);
    MindMap findById(Integer id);
    MindMap save(MindMap mindMap);
    void deleteById(Integer id);
}
