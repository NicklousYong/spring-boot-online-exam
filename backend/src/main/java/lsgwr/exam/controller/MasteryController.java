package lsgwr.exam.controller;

import lsgwr.exam.entity.KnowledgeMastery;
import lsgwr.exam.repository.KnowledgeMasteryRepository;
import lsgwr.exam.vo.ResultVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

@RestController
@RequestMapping("/api/mastery")
public class MasteryController {

    @Resource
    private KnowledgeMasteryRepository masteryRepository;

    @GetMapping("/overview")
    ResultVO<List<Map<String, Object>>> overview(@RequestParam String userId) {
        try {
            List<KnowledgeMastery> records = masteryRepository.findByUserId(userId);

            String[] catNames = { "", "英语", "高数", "大物", "线代", "程序设计",
                    "", "", "", "", "", "言语理解与表达", "判断推理", "图形推理", "数量关系", "资料分析" };

            List<Map<String, Object>> result = new ArrayList<>();
            for (KnowledgeMastery m : records) {
                Map<String, Object> item = new HashMap<>();
                item.put("categoryId", m.getCategoryId());
                item.put("categoryName", m.getCategoryId() < catNames.length ? catNames[m.getCategoryId()] : "未知");
                item.put("totalCount", m.getTotalCount());
                item.put("correctCount", m.getCorrectCount());
                item.put("masteryRate", m.getMasteryRate());
                result.add(item);
            }
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/radar")
    ResultVO<Map<String, Object>> radar(@RequestParam String userId) {
        try {
            List<KnowledgeMastery> records = masteryRepository.findByUserId(userId);

            String[] catNames = { "", "英语", "高数", "大物", "线代", "程序设计",
                    "", "", "", "", "", "言语理解与表达", "判断推理", "图形推理", "数量关系", "资料分析" };

            List<String> indicators = new ArrayList<>();
            List<Double> values = new ArrayList<>();

            for (KnowledgeMastery m : records) {
                if (m.getCategoryId() < catNames.length) {
                    indicators.add(catNames[m.getCategoryId()]);
                    values.add(m.getMasteryRate());
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("indicators", indicators);
            result.put("values", values);
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @PostMapping("/update")
    ResultVO<Void> update(@RequestBody Map<String, Object> params) {
        try {
            String userId = (String) params.get("userId");
            Integer categoryId = ((Number) params.get("categoryId")).intValue();
            Boolean isCorrect = (Boolean) params.get("isCorrect");

            KnowledgeMastery mastery = masteryRepository.findByUserIdAndCategoryId(userId, categoryId);
            if (mastery == null) {
                mastery = new KnowledgeMastery();
                mastery.setUserId(userId);
                mastery.setCategoryId(categoryId);
                mastery.setTotalCount(0);
                mastery.setCorrectCount(0);
                mastery.setMasteryRate(0.0);
            }

            mastery.setTotalCount(mastery.getTotalCount() + 1);
            if (isCorrect) {
                mastery.setCorrectCount(mastery.getCorrectCount() + 1);
            }
            mastery.setMasteryRate(mastery.getTotalCount() > 0
                    ? (double) mastery.getCorrectCount() / mastery.getTotalCount() * 100 : 0);
            mastery.setUpdateTime(new Date());
            masteryRepository.save(mastery);

            return new ResultVO<>(0, "更新成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "更新失败", null);
        }
    }
}
