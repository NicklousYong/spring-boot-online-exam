package lsgwr.exam.controller;

import lsgwr.exam.entity.MindMap;
import lsgwr.exam.service.MindMapService;
import lsgwr.exam.vo.ResultVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/mindmap")
public class MindMapController {

    @Resource
    private MindMapService mindMapService;

    @GetMapping("/all")
    ResultVO<List<MindMap>> getAll() {
        try {
            return new ResultVO<>(0, "获取成功", mindMapService.findAll());
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/category/{categoryId}")
    ResultVO<List<MindMap>> getByCategoryId(@PathVariable Integer categoryId) {
        try {
            return new ResultVO<>(0, "获取成功", mindMapService.findByCategoryId(categoryId));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/search")
    ResultVO<List<MindMap>> search(@RequestParam String keyword) {
        try {
            return new ResultVO<>(0, "获取成功", mindMapService.searchByName(keyword));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/{id}")
    ResultVO<MindMap> getById(@PathVariable Integer id) {
        try {
            MindMap mindMap = mindMapService.findById(id);
            if (mindMap != null) {
                return new ResultVO<>(0, "获取成功", mindMap);
            } else {
                return new ResultVO<>(-1, "思维导图不存在", null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @PostMapping
    ResultVO<MindMap> create(@RequestBody MindMap mindMap) {
        try {
            return new ResultVO<>(0, "创建成功", mindMapService.save(mindMap));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "创建失败", null);
        }
    }

    @PutMapping("/{id}")
    ResultVO<MindMap> update(@PathVariable Integer id, @RequestBody MindMap mindMap) {
        try {
            MindMap existing = mindMapService.findById(id);
            if (existing != null) {
                mindMap.setId(id);
                return new ResultVO<>(0, "更新成功", mindMapService.save(mindMap));
            } else {
                return new ResultVO<>(-1, "思维导图不存在", null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "更新失败", null);
        }
    }

    @DeleteMapping("/{id}")
    ResultVO<Void> delete(@PathVariable Integer id) {
        try {
            mindMapService.deleteById(id);
            return new ResultVO<>(0, "删除成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "删除失败", null);
        }
    }
}
