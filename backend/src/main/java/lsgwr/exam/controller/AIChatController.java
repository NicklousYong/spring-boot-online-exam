package lsgwr.exam.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lsgwr.exam.service.AIChatService;
import lsgwr.exam.service.SkillService;
import lsgwr.exam.vo.ResultVO;
import lsgwr.exam.vo.SkillVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@Api(tags = "AI Chat APIs")
@RequestMapping("/api/ai")
public class AIChatController {

    private final AIChatService aiChatService;
    private final SkillService skillService;

    public AIChatController(AIChatService aiChatService, SkillService skillService) {
        this.aiChatService = aiChatService;
        this.skillService = skillService;
    }

    @GetMapping("/skills")
    @ApiOperation("获取可用技能列表")
    ResultVO<List<SkillVO>> listSkills() {
        try {
            List<SkillVO> skills = skillService.listSkills();
            return new ResultVO<>(0, "获取成功", skills);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败：" + e.getMessage(), null);
        }
    }

    @PostMapping("/chat")
    @ApiOperation("AI对话")
    ResultVO<String> chat(@RequestBody Map<String, Object> params) {
        try {
            String question = params.get("question") != null ? params.get("question").toString() : "";
            String skillName = params.get("skillName") != null ? params.get("skillName").toString() : null;
            if (question.isEmpty()) {
                return new ResultVO<>(-1, "问题不能为空", null);
            }
            String answer = aiChatService.chat(question, skillName);
            return new ResultVO<>(0, "获取成功", answer);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败：" + e.getMessage(), null);
        }
    }

    @PostMapping("/chat-with-knowledge")
    @ApiOperation("结合知识点的AI对话")
    ResultVO<String> chatWithKnowledge(@RequestBody Map<String, Object> params) {
        try {
            String question = params.get("question") != null ? params.get("question").toString() : "";
            Integer categoryId = params.get("categoryId") != null ? Integer.valueOf(params.get("categoryId").toString()) : null;
            String skillName = params.get("skillName") != null ? params.get("skillName").toString() : null;
            if (question.isEmpty()) {
                return new ResultVO<>(-1, "问题不能为空", null);
            }
            String answer = aiChatService.chatWithKnowledge(question, categoryId, skillName);
            return new ResultVO<>(0, "获取成功", answer);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败：" + e.getMessage(), null);
        }
    }
}
