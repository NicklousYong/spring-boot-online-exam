package lsgwr.exam.service;

import lsgwr.exam.vo.SkillVO;

import java.util.List;

public interface SkillService {
    List<SkillVO> listSkills();

    String getSkillSystemPrompt(String skillName);
}
