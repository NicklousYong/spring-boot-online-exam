package lsgwr.exam.service.impl;

import lsgwr.exam.service.SkillService;
import lsgwr.exam.vo.SkillVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SkillServiceImpl implements SkillService {

    private final Map<String, SkillInfo> skillMap = new HashMap<>();

    private static class SkillInfo {
        String name;
        String displayName;
        String description;
        String systemPrompt;

        SkillInfo(String name, String displayName, String description, String systemPrompt) {
            this.name = name;
            this.displayName = displayName;
            this.description = description;
            this.systemPrompt = systemPrompt;
        }
    }

    @PostConstruct
    public void init() {
        loadSkills();
    }

    private void loadSkills() {
        try {
            ClassPathResource skillsDir = new ClassPathResource("skills");
            if (!skillsDir.exists()) {
                log.warn("skills目录不存在");
                return;
            }

            String[] skillNames = {"gongkao_tutor", "general_study"};

            for (String skillName : skillNames) {
                try {
                    ClassPathResource skillFile = new ClassPathResource("skills/" + skillName + "/SKILL.md");
                    if (skillFile.exists()) {
                        try (BufferedReader reader = new BufferedReader(
                                new InputStreamReader(skillFile.getInputStream(), StandardCharsets.UTF_8))) {
                            String content = reader.lines().collect(Collectors.joining("\n"));
                            SkillInfo skillInfo = parseSkillMd(skillName, content);
                            if (skillInfo != null) {
                                skillMap.put(skillName, skillInfo);
                                log.info("加载skill成功: {}", skillName);
                            }
                        }
                    }
                } catch (Exception e) {
                    log.error("加载skill失败: {}", skillName, e);
                }
            }
        } catch (Exception e) {
            log.error("初始化skills失败", e);
        }
    }

    private SkillInfo parseSkillMd(String skillName, String content) {
        String displayName = skillName;
        String description = "";

        String[] lines = content.split("\n");
        boolean foundSkillNameSection = false;
        for (String line : lines) {
            if (line.startsWith(">name:")) {
                // 元数据
            } else if (line.startsWith(">description:")) {
                description = line.substring(">description:".length()).trim();
            } else if (line.startsWith("# ")) {
                String heading = line.substring(2).trim();
                if (heading.contains("技能名称")) {
                    foundSkillNameSection = true;
                } else if (foundSkillNameSection && !heading.isEmpty()) {
                    displayName = heading;
                    break;
                }
            } else if (foundSkillNameSection && !line.trim().isEmpty() && !line.startsWith("#")) {
                displayName = line.trim();
                break;
            }
        }

        return new SkillInfo(skillName, displayName, description, content);
    }

    @Override
    public List<SkillVO> listSkills() {
        return skillMap.values().stream()
                .map(info -> new SkillVO(info.name, info.displayName, info.description))
                .collect(Collectors.toList());
    }

    @Override
    public String getSkillSystemPrompt(String skillName) {
        if (skillName == null || skillName.isEmpty()) {
            return null;
        }
        SkillInfo info = skillMap.get(skillName);
        return info != null ? info.systemPrompt : null;
    }
}
