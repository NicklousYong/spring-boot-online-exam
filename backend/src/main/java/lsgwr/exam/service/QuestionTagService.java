package lsgwr.exam.service;

import lsgwr.exam.entity.QuestionTag;

import java.util.List;

public interface QuestionTagService {
    List<QuestionTag> findAll();
    List<QuestionTag> findByCategoryId(Integer categoryId);
    QuestionTag findById(Integer id);
    QuestionTag create(QuestionTag questionTag);
    QuestionTag update(QuestionTag questionTag);
    void delete(Integer id);
    List<QuestionTag> findByQuestionId(String questionId);
    void updateQuestionTags(String questionId, List<Integer> tagIds);
}
