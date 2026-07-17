package lsgwr.exam.controller;

import lsgwr.exam.entity.FavoriteQuestion;
import lsgwr.exam.entity.Question;
import lsgwr.exam.repository.FavoriteQuestionRepository;
import lsgwr.exam.repository.QuestionRepository;
import lsgwr.exam.vo.ResultVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    @Resource
    private FavoriteQuestionRepository favoriteRepository;

    @Resource
    private QuestionRepository questionRepository;

    @PostMapping("/toggle")
    ResultVO<Map<String, Object>> toggle(@RequestBody Map<String, Object> params) {
        try {
            String userId = (String) params.get("userId");
            String questionId = (String) params.get("questionId");
            String folderName = params.get("folderName") != null ? (String) params.get("folderName") : "默认";

            FavoriteQuestion existing = favoriteRepository.findByUserIdAndQuestionId(userId, questionId);
            Map<String, Object> result = new HashMap<>();

            if (existing != null) {
                favoriteRepository.delete(existing);
                result.put("favorited", false);
                result.put("msg", "已取消收藏");
            } else {
                FavoriteQuestion fav = new FavoriteQuestion();
                fav.setUserId(userId);
                fav.setQuestionId(questionId);
                fav.setFolderName(folderName);
                fav.setCreateTime(new Date());
                favoriteRepository.save(fav);
                result.put("favorited", true);
                result.put("msg", "收藏成功");
            }
            return new ResultVO<>(0, "操作成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "操作失败", null);
        }
    }

    @GetMapping("/list")
    ResultVO<List<Map<String, Object>>> list(@RequestParam String userId,
                                              @RequestParam(required = false) String folderName) {
        try {
            List<FavoriteQuestion> favorites;
            if (folderName != null && !folderName.isEmpty()) {
                favorites = favoriteRepository.findByUserIdAndFolderNameOrderByCreateTimeDesc(userId, folderName);
            } else {
                favorites = favoriteRepository.findByUserIdOrderByCreateTimeDesc(userId);
            }

            List<Map<String, Object>> result = new ArrayList<>();
            for (FavoriteQuestion fav : favorites) {
                Map<String, Object> item = new HashMap<>();
                item.put("favoriteId", fav.getId());
                item.put("questionId", fav.getQuestionId());
                item.put("folderName", fav.getFolderName());
                item.put("createTime", fav.getCreateTime());

                Question question = questionRepository.findById(fav.getQuestionId()).orElse(null);
                if (question != null) {
                    item.put("questionName", question.getQuestionName());
                    item.put("questionDescription", question.getQuestionDescription());
                    item.put("categoryId", question.getQuestionCategoryId());
                    item.put("difficulty", question.getDifficulty());
                }
                result.add(item);
            }
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/check")
    ResultVO<Map<String, Object>> check(@RequestParam String userId, @RequestParam String questionId) {
        try {
            FavoriteQuestion existing = favoriteRepository.findByUserIdAndQuestionId(userId, questionId);
            Map<String, Object> result = new HashMap<>();
            result.put("favorited", existing != null);
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/folders")
    ResultVO<List<String>> folders(@RequestParam String userId) {
        try {
            return new ResultVO<>(0, "获取成功", favoriteRepository.findDistinctFolderNameByUserId(userId));
        } catch (Exception e) {
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @PutMapping("/folder/{id}")
    ResultVO<Void> updateFolder(@PathVariable Integer id, @RequestBody Map<String, Object> params) {
        try {
            FavoriteQuestion fav = favoriteRepository.findById(id).orElse(null);
            if (fav != null) {
                fav.setFolderName((String) params.get("folderName"));
                favoriteRepository.save(fav);
            }
            return new ResultVO<>(0, "更新成功", null);
        } catch (Exception e) {
            return new ResultVO<>(-1, "更新失败", null);
        }
    }

    @DeleteMapping("/{id}")
    ResultVO<Void> remove(@PathVariable Integer id) {
        try {
            favoriteRepository.deleteById(id);
            return new ResultVO<>(0, "移除成功", null);
        } catch (Exception e) {
            return new ResultVO<>(-1, "移除失败", null);
        }
    }
}
