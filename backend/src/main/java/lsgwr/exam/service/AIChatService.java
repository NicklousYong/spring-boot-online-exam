package lsgwr.exam.service;

import java.util.List;

public interface AIChatService {

    String chat(String question);

    String chat(String question, String skillName);

    String chatWithContext(String question, List<String> contextList);

    String chatWithKnowledge(String question, Integer categoryId);

    String chatWithKnowledge(String question, Integer categoryId, String skillName);
}
