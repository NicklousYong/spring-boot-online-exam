package lsgwr.exam.service.impl;

import lsgwr.exam.entity.QuestionTag;
import lsgwr.exam.entity.QuestionTagRel;
import lsgwr.exam.repository.QuestionTagRelRepository;
import lsgwr.exam.repository.QuestionTagRepository;
import lsgwr.exam.service.QuestionTagService;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class QuestionTagServiceImpl implements QuestionTagService {

    private final QuestionTagRepository questionTagRepository;
    private final QuestionTagRelRepository questionTagRelRepository;

    public QuestionTagServiceImpl(QuestionTagRepository questionTagRepository, QuestionTagRelRepository questionTagRelRepository) {
        this.questionTagRepository = questionTagRepository;
        this.questionTagRelRepository = questionTagRelRepository;
    }

    @Override
    public List<QuestionTag> findAll() {
        return questionTagRepository.findAll();
    }

    @Override
    public List<QuestionTag> findByCategoryId(Integer categoryId) {
        return questionTagRepository.findByQuestionCategoryId(categoryId);
    }

    @Override
    public QuestionTag findById(Integer id) {
        return questionTagRepository.findById(id).orElse(null);
    }

    @Override
    public QuestionTag create(QuestionTag questionTag) {
        return questionTagRepository.save(questionTag);
    }

    @Override
    public QuestionTag update(QuestionTag questionTag) {
        return questionTagRepository.save(questionTag);
    }

    @Override
    public void delete(Integer id) {
        questionTagRepository.deleteById(id);
    }

    @Override
    public List<QuestionTag> findByQuestionId(String questionId) {
        List<QuestionTagRel> relList = questionTagRelRepository.findByQuestionId(questionId);
        List<Integer> tagIds = relList.stream()
                .map(QuestionTagRel::getQuestionTagId)
                .collect(Collectors.toList());
        if (tagIds.isEmpty()) {
            return new ArrayList<>();
        }
        return questionTagRepository.findAllById(tagIds);
    }

    @Override
    public void updateQuestionTags(String questionId, List<Integer> tagIds) {
        questionTagRelRepository.deleteByQuestionId(questionId);
        if (tagIds != null && !tagIds.isEmpty()) {
            List<QuestionTagRel> relList = new ArrayList<>();
            for (Integer tagId : tagIds) {
                QuestionTagRel rel = new QuestionTagRel();
                rel.setQuestionId(questionId);
                rel.setQuestionTagId(tagId);
                relList.add(rel);
            }
            questionTagRelRepository.saveAll(relList);
        }
    }
}
