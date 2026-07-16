package lsgwr.exam.controller;

import lsgwr.exam.entity.KnowledgePoint;
import lsgwr.exam.service.KnowledgePointService;
import lsgwr.exam.vo.ResultVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgePointController {

    @Resource
    private KnowledgePointService knowledgePointService;

    @GetMapping("/all")
    ResultVO<List<KnowledgePoint>> getAll() {
        try {
            return new ResultVO<>(0, "获取成功", knowledgePointService.findAll());
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/category/{categoryId}")
    ResultVO<List<KnowledgePoint>> getByCategoryId(@PathVariable Integer categoryId) {
        try {
            return new ResultVO<>(0, "获取成功", knowledgePointService.findByCategoryId(categoryId));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/module/{module}")
    ResultVO<List<KnowledgePoint>> getByModule(@PathVariable String module) {
        try {
            return new ResultVO<>(0, "获取成功", knowledgePointService.findByModule(module));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/{id}")
    ResultVO<KnowledgePoint> getById(@PathVariable Integer id) {
        try {
            KnowledgePoint knowledgePoint = knowledgePointService.findById(id);
            if (knowledgePoint != null) {
                return new ResultVO<>(0, "获取成功", knowledgePoint);
            } else {
                return new ResultVO<>(-1, "知识点不存在", null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @PostMapping
    ResultVO<KnowledgePoint> create(@RequestBody KnowledgePoint knowledgePoint) {
        try {
            return new ResultVO<>(0, "创建成功", knowledgePointService.save(knowledgePoint));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "创建失败", null);
        }
    }

    @PutMapping("/{id}")
    ResultVO<KnowledgePoint> update(@PathVariable Integer id, @RequestBody KnowledgePoint knowledgePoint) {
        try {
            KnowledgePoint existing = knowledgePointService.findById(id);
            if (existing != null) {
                knowledgePoint.setId(id);
                return new ResultVO<>(0, "更新成功", knowledgePointService.save(knowledgePoint));
            } else {
                return new ResultVO<>(-1, "知识点不存在", null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "更新失败", null);
        }
    }

    @DeleteMapping("/{id}")
    ResultVO<Void> delete(@PathVariable Integer id) {
        try {
            knowledgePointService.deleteById(id);
            return new ResultVO<>(0, "删除成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "删除失败", null);
        }
    }
}
