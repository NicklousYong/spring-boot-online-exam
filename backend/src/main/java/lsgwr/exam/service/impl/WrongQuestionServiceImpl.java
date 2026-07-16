package lsgwr.exam.service.impl;

import cn.hutool.core.util.IdUtil;
import lsgwr.exam.entity.Exam;
import lsgwr.exam.entity.ExamRecord;
import lsgwr.exam.entity.Question;
import lsgwr.exam.enums.QuestionEnum;
import lsgwr.exam.repository.ExamRecordRepository;
import lsgwr.exam.repository.ExamRepository;
import lsgwr.exam.repository.QuestionRepository;
import lsgwr.exam.service.ExamService;
import lsgwr.exam.service.WrongQuestionService;
import lsgwr.exam.vo.QuestionVo;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class WrongQuestionServiceImpl implements WrongQuestionService {

    private final ExamRecordRepository examRecordRepository;
    private final QuestionRepository questionRepository;
    private final ExamRepository examRepository;
    private final ExamService examService;

    public WrongQuestionServiceImpl(ExamRecordRepository examRecordRepository, QuestionRepository questionRepository, ExamRepository examRepository, ExamService examService) {
        this.examRecordRepository = examRecordRepository;
        this.questionRepository = questionRepository;
        this.examRepository = examRepository;
        this.examService = examService;
    }

    @Override
    public List<QuestionVo> getWrongQuestions(String userId, Integer categoryId) {
        Set<String> wrongQuestionIds = getWrongQuestionIdSet(userId);
        if (wrongQuestionIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<QuestionVo> allQuestions = examService.getQuestionAll();
        return allQuestions.stream()
                .filter(q -> wrongQuestionIds.contains(q.getQuestionId()))
                .filter(q -> categoryId == null || q.getQuestionCategoryId() == categoryId)
                .collect(Collectors.toList());
    }

    @Override
    public Exam generateWrongExam(String userId, Integer categoryId, Integer questionCount, String examName) {
        List<QuestionVo> wrongQuestions = getWrongQuestions(userId, categoryId);
        if (wrongQuestions.isEmpty()) {
            throw new RuntimeException("没有错题，无法生成错题试卷");
        }

        Collections.shuffle(wrongQuestions);
        if (questionCount != null && questionCount > 0 && wrongQuestions.size() > questionCount) {
            wrongQuestions = wrongQuestions.subList(0, questionCount);
        }

        List<QuestionVo> radioList = new ArrayList<>();
        List<QuestionVo> checkList = new ArrayList<>();
        List<QuestionVo> judgeList = new ArrayList<>();

        for (QuestionVo q : wrongQuestions) {
            if (q.getQuestionTypeId() == QuestionEnum.RADIO.getId()) {
                radioList.add(q);
            } else if (q.getQuestionTypeId() == QuestionEnum.CHECK.getId()) {
                checkList.add(q);
            } else if (q.getQuestionTypeId() == QuestionEnum.JUDGE.getId()) {
                judgeList.add(q);
            }
        }

        String radioIds = joinIds(radioList);
        String checkIds = joinIds(checkList);
        String judgeIds = joinIds(judgeList);
        String allIds = joinAll(radioIds, checkIds, judgeIds);

        int radioScore = 5;
        int checkScore = 5;
        int judgeScore = 5;
        int totalScore = radioList.size() * radioScore + checkList.size() * checkScore + judgeList.size() * judgeScore;

        Exam exam = new Exam();
        exam.setExamId(IdUtil.simpleUUID());
        exam.setExamName(examName != null ? examName : "错题练习");
        exam.setExamDescription("根据错题自动生成的练习试卷");
        exam.setExamAvatar("");
        exam.setExamQuestionIds(allIds);
        exam.setExamQuestionIdsRadio(radioIds);
        exam.setExamQuestionIdsCheck(checkIds);
        exam.setExamQuestionIdsJudge(judgeIds);
        exam.setExamScore(totalScore);
        exam.setExamScoreRadio(radioScore);
        exam.setExamScoreCheck(checkScore);
        exam.setExamScoreJudge(judgeScore);
        exam.setExamCreatorId(userId);
        exam.setExamTimeLimit(60);
        exam.setExamStartDate(new Date());
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, 30);
        exam.setExamEndDate(calendar.getTime());
        exam.setCreateTime(new Date());
        exam.setUpdateTime(new Date());

        examRepository.save(exam);
        return exam;
    }

    private Set<String> getWrongQuestionIdSet(String userId) {
        Set<String> wrongIds = new HashSet<>();
        List<ExamRecord> recordList = examRecordRepository.findByExamJoinerIdOrderByExamJoinDateDesc(userId);
        for (ExamRecord record : recordList) {
            String answerOptionIds = record.getAnswerOptionIds();
            if (answerOptionIds == null || answerOptionIds.isEmpty()) {
                continue;
            }
            String[] questionArr = answerOptionIds.split("[$]");
            for (String questionStr : questionArr) {
                String[] parts = questionStr.split("_");
                if (parts.length < 2) continue;
                String[] titleAndResult = parts[0].split("@");
                if (titleAndResult.length >= 2 && "False".equals(titleAndResult[1])) {
                    wrongIds.add(titleAndResult[0]);
                }
            }
        }
        return wrongIds;
    }

    private String joinIds(List<QuestionVo> list) {
        StringBuilder sb = new StringBuilder();
        for (QuestionVo q : list) {
            sb.append(q.getQuestionId()).append("-");
        }
        String result = sb.toString();
        if (result.endsWith("-")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    private String joinAll(String... ids) {
        StringBuilder sb = new StringBuilder();
        for (String id : ids) {
            if (id != null && !id.isEmpty()) {
                sb.append(id).append("-");
            }
        }
        String result = sb.toString();
        if (result.endsWith("-")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }
}
