package lsgwr.exam.service.impl;

import lsgwr.exam.entity.WrongQuestion;
import lsgwr.exam.repository.WrongQuestionRepository;
import lsgwr.exam.service.WrongQuestionService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
public class WrongQuestionServiceImpl implements WrongQuestionService {

    @Resource
    private WrongQuestionRepository wrongQuestionRepository;

    @Override
    public List<WrongQuestion> findByUserId(String userId) {
        return wrongQuestionRepository.findByUserId(userId);
    }

    @Override
    public List<WrongQuestion> findByUserIdAndMasteryLevel(String userId, Integer masteryLevel) {
        return wrongQuestionRepository.findByUserIdAndMasteryLevel(userId, masteryLevel);
    }

    @Override
    public WrongQuestion addOrUpdate(String userId, Integer questionId) {
        WrongQuestion existing = wrongQuestionRepository.findByUserIdAndQuestionId(userId, questionId);
        if (existing != null) {
            existing.setWrongCount(existing.getWrongCount() + 1);
            existing.setLastWrongTime(new Date());
            return wrongQuestionRepository.save(existing);
        } else {
            WrongQuestion wrongQuestion = new WrongQuestion();
            wrongQuestion.setUserId(userId);
            wrongQuestion.setQuestionId(questionId);
            wrongQuestion.setWrongCount(1);
            wrongQuestion.setLastWrongTime(new Date());
            wrongQuestion.setMasteryLevel(0);
            wrongQuestion.setCreateTime(new Date());
            wrongQuestion.setUpdateTime(new Date());
            return wrongQuestionRepository.save(wrongQuestion);
        }
    }

    @Override
    public void updateMasteryLevel(Integer id, Integer masteryLevel) {
        WrongQuestion wrongQuestion = wrongQuestionRepository.findById(id).orElse(null);
        if (wrongQuestion != null) {
            wrongQuestion.setMasteryLevel(masteryLevel);
            wrongQuestion.setUpdateTime(new Date());
            wrongQuestionRepository.save(wrongQuestion);
        }
    }

    @Override
    public void remove(String userId, Integer questionId) {
        wrongQuestionRepository.deleteByUserIdAndQuestionId(userId, questionId);
    }

    @Override
    public WrongQuestion findById(Integer id) {
        return wrongQuestionRepository.findById(id).orElse(null);
    }
}
