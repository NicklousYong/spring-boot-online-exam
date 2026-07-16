package lsgwr.exam.service.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lsgwr.exam.config.OllamaConfig;
import lsgwr.exam.entity.QuestionCategory;
import lsgwr.exam.entity.QuestionTag;
import lsgwr.exam.repository.QuestionCategoryRepository;
import lsgwr.exam.service.AIChatService;
import lsgwr.exam.service.QuestionTagService;
import lsgwr.exam.service.SkillService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class AIChatServiceImpl implements AIChatService {

    private final OllamaConfig ollamaConfig;
    private final QuestionTagService questionTagService;
    private final QuestionCategoryRepository questionCategoryRepository;
    private final SkillService skillService;

    public AIChatServiceImpl(OllamaConfig ollamaConfig, QuestionTagService questionTagService, QuestionCategoryRepository questionCategoryRepository, SkillService skillService) {
        this.ollamaConfig = ollamaConfig;
        this.questionTagService = questionTagService;
        this.questionCategoryRepository = questionCategoryRepository;
        this.skillService = skillService;
    }

    @Override
    public String chat(String question) {
        return chat(question, null);
    }

    @Override
    public String chat(String question, String skillName) {
        String prompt = buildPromptWithSkill(question, skillName);
        return callOllama(prompt, null);
    }

    @Override
    public String chatWithContext(String question, List<String> contextList) {
        return callOllama(question, contextList);
    }

    @Override
    public String chatWithKnowledge(String question, Integer categoryId) {
        return chatWithKnowledge(question, categoryId, null);
    }

    @Override
    public String chatWithKnowledge(String question, Integer categoryId, String skillName) {
        StringBuilder contextBuilder = new StringBuilder();

        String systemPrompt = skillService.getSkillSystemPrompt(skillName);
        if (systemPrompt != null && !systemPrompt.isEmpty()) {
            contextBuilder.append("===== 系统角色设定 =====\n");
            contextBuilder.append(systemPrompt).append("\n\n");
        }

        contextBuilder.append("===== 知识点参考 =====\n");
        contextBuilder.append("请结合以下知识点来回答用户的问题。\n\n");

        if (categoryId != null) {
            QuestionCategory category = questionCategoryRepository.findById(categoryId).orElse(null);
            if (category != null) {
                contextBuilder.append("学科分类：").append(category.getQuestionCategoryName()).append("\n");
                List<QuestionTag> tags = questionTagService.findByCategoryId(categoryId);
                if (!tags.isEmpty()) {
                    contextBuilder.append("相关知识点标签：\n");
                    for (QuestionTag tag : tags) {
                        contextBuilder.append("- ").append(tag.getQuestionTagName());
                        if (tag.getQuestionTagDescription() != null && !tag.getQuestionTagDescription().isEmpty()) {
                            contextBuilder.append("：").append(tag.getQuestionTagDescription());
                        }
                        contextBuilder.append("\n");
                    }
                }
            }
        }

        contextBuilder.append("\n===== 用户问题 =====\n");
        contextBuilder.append("请基于以上信息，用通俗易懂的方式回答用户问题：").append(question);

        return callOllama(contextBuilder.toString(), null);
    }

    private String buildPromptWithSkill(String question, String skillName) {
        if (skillName == null || skillName.isEmpty()) {
            return question;
        }
        String systemPrompt = skillService.getSkillSystemPrompt(skillName);
        if (systemPrompt == null || systemPrompt.isEmpty()) {
            return question;
        }
        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append("===== 系统角色设定 =====\n");
        promptBuilder.append(systemPrompt).append("\n\n");
        promptBuilder.append("===== 用户问题 =====\n");
        promptBuilder.append(question);
        return promptBuilder.toString();
    }

    private String callOllama(String prompt, List<String> contextList) {
        try {
            String url = ollamaConfig.getBaseUrl() + "/api/generate";

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", ollamaConfig.getModel());
            requestBody.put("prompt", prompt);
            requestBody.put("stream", false);

            if (contextList != null && !contextList.isEmpty()) {
                requestBody.put("context", contextList);
            }

            String jsonBody = JSONUtil.toJsonStr(requestBody);

            HttpResponse response = HttpRequest.post(url)
                    .header("Content-Type", "application/json")
                    .timeout(ollamaConfig.getTimeout() * 1000)
                    .body(jsonBody)
                    .execute();

            if (response.isOk()) {
                String responseBody = response.body();
                JSONObject jsonObject = JSONUtil.parseObj(responseBody);
                return jsonObject.getStr("response", "");
            } else {
                log.error("Ollama调用失败，状态码：{}，响应：{}", response.getStatus(), response.body());
                return "抱歉，AI服务暂时不可用，请稍后再试。";
            }
        } catch (Exception e) {
            log.error("调用Ollama异常", e);
            return "抱歉，AI服务调用出错了：" + e.getMessage();
        }
    }
}
