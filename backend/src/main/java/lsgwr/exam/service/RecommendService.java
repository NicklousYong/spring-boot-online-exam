package lsgwr.exam.service;

import java.util.List;
import java.util.Map;

public interface RecommendService {
    List<Map<String, Object>> recommendQuestions(String userId, int limit);
    Map<String, Object> recommendStudyPath(String userId);
}
