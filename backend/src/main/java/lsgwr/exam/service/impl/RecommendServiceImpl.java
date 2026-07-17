package lsgwr.exam.service.impl;

import lsgwr.exam.entity.Question;
import lsgwr.exam.entity.WrongQuestion;
import lsgwr.exam.repository.QuestionRepository;
import lsgwr.exam.repository.WrongQuestionRepository;
import lsgwr.exam.service.LearningService;
import lsgwr.exam.service.RecommendService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendServiceImpl implements RecommendService {

    @Resource
    private WrongQuestionRepository wrongQuestionRepository;

    @Resource
    private QuestionRepository questionRepository;

    @Resource
    private LearningService learningService;

    @Override
    public List<Map<String, Object>> recommendQuestions(String userId, int limit) {
        List<Map<String, Object>> result = new ArrayList<>();

        // 1. 获取用户错题，找出薄弱分类
        List<WrongQuestion> wrongQuestions = wrongQuestionRepository.findByUserId(userId);

        // 按掌握程度分类：优先推荐未掌握和部分掌握的题
        List<WrongQuestion> weakQuestions = wrongQuestions.stream()
                .filter(wq -> wq.getMasteryLevel() < 2)
                .collect(Collectors.toList());

        // 2. 找出错题对应的分类
        Map<Integer, Integer> categoryWrongCount = new HashMap<>();
        Set<String> wrongQuestionIds = new HashSet<>();
        for (WrongQuestion wq : weakQuestions) {
            wrongQuestionIds.add(String.valueOf(wq.getQuestionId()));
            Question question = questionRepository.findById(String.valueOf(wq.getQuestionId())).orElse(null);
            if (question != null && question.getQuestionCategoryId() != null) {
                categoryWrongCount.merge(question.getQuestionCategoryId(), 1, Integer::sum);
            }
        }

        // 3. 按错误频率排序分类
        List<Integer> sortedCategories = categoryWrongCount.entrySet().stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // 4. 从薄弱分类中推荐新题（不在错题本中的）
        Set<String> recommendedIds = new HashSet<>();
        for (Integer categoryId : sortedCategories) {
            List<Question> categoryQuestions = questionRepository.findByQuestionCategoryId(categoryId);
            for (Question q : categoryQuestions) {
                if (!wrongQuestionIds.contains(q.getQuestionId()) && !recommendedIds.contains(q.getQuestionId())) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("questionId", q.getQuestionId());
                    item.put("questionName", q.getQuestionName());
                    item.put("questionDescription", q.getQuestionDescription());
                    item.put("categoryId", q.getQuestionCategoryId());
                    item.put("reason", "你在该分类下错误较多，建议重点练习");
                    item.put("wrongCountInCategory", categoryWrongCount.get(categoryId));
                    result.add(item);
                    recommendedIds.add(q.getQuestionId());
                    if (result.size() >= limit) break;
                }
            }
            if (result.size() >= limit) break;
        }

        // 5. 如果推荐数不足，补充其他题目
        if (result.size() < limit) {
            List<Question> allQuestions = questionRepository.findAll();
            Collections.shuffle(allQuestions);
            for (Question q : allQuestions) {
                if (!wrongQuestionIds.contains(q.getQuestionId()) && !recommendedIds.contains(q.getQuestionId())) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("questionId", q.getQuestionId());
                    item.put("questionName", q.getQuestionName());
                    item.put("questionDescription", q.getQuestionDescription());
                    item.put("categoryId", q.getQuestionCategoryId());
                    item.put("reason", "拓展练习，提升综合能力");
                    result.add(item);
                    recommendedIds.add(q.getQuestionId());
                    if (result.size() >= limit) break;
                }
            }
        }

        return result;
    }

    @Override
    public Map<String, Object> recommendStudyPath(String userId) {
        Map<String, Object> result = new HashMap<>();

        // 获取用户错题分布
        List<WrongQuestion> wrongQuestions = wrongQuestionRepository.findByUserId(userId);
        Map<Integer, Integer> categoryWrongCount = new HashMap<>();
        Map<Integer, Integer> categoryMastery = new HashMap<>();

        for (WrongQuestion wq : wrongQuestions) {
            Question question = questionRepository.findById(String.valueOf(wq.getQuestionId())).orElse(null);
            if (question != null && question.getQuestionCategoryId() != null) {
                Integer catId = question.getQuestionCategoryId();
                categoryWrongCount.merge(catId, 1, Integer::sum);
                categoryMastery.merge(catId, wq.getMasteryLevel(), Integer::sum);
            }
        }

        // 计算各分类平均掌握度
        Map<Integer, Double> categoryAvgMastery = new HashMap<>();
        for (Integer catId : categoryWrongCount.keySet()) {
            double avg = (double) categoryMastery.get(catId) / categoryWrongCount.get(catId);
            categoryAvgMastery.put(catId, avg);
        }

        // 按掌握度排序：优先学习掌握度低的
        List<Map<String, Object>> path = new ArrayList<>();
        List<Integer> sortedCats = categoryAvgMastery.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        String[] catNames = { "", "英语", "高数", "大物", "线代", "程序设计",
                "", "", "", "", "", "言语理解与表达", "判断推理", "图形推理", "数量关系", "资料分析" };

        for (Integer catId : sortedCats) {
            Map<String, Object> step = new HashMap<>();
            step.put("categoryId", catId);
            step.put("categoryName", catId < catNames.length ? catNames[catId] : "未知学科");
            step.put("wrongCount", categoryWrongCount.get(catId));
            step.put("avgMastery", categoryAvgMastery.get(catId));
            step.put("suggestion", categoryAvgMastery.get(catId) < 1 ? "建议重点复习，多做练习" : "建议巩固提升，查漏补缺");
            path.add(step);
        }

        result.put("studyPath", path);
        result.put("totalWeakCategories", sortedCats.size());
        result.put("totalWrongQuestions", wrongQuestions.size());

        return result;
    }
}
