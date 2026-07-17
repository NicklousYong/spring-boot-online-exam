package lsgwr.exam.controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lsgwr.exam.entity.LearningRecord;
import lsgwr.exam.entity.Question;
import lsgwr.exam.entity.WrongQuestion;
import lsgwr.exam.repository.LearningRecordRepository;
import lsgwr.exam.repository.QuestionRepository;
import lsgwr.exam.repository.WrongQuestionRepository;
import lsgwr.exam.vo.ResultVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.*;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    @Resource
    private QuestionRepository questionRepository;

    @Resource
    private WrongQuestionRepository wrongQuestionRepository;

    @Resource
    private LearningRecordRepository learningRecordRepository;

    private Gson gson = new GsonBuilder().setPrettyPrinting().create();

    @GetMapping("/questions/json")
    void exportQuestionsJson(HttpServletResponse response,
                             @RequestParam(required = false) Integer categoryId) {
        try {
            List<Question> questions = categoryId != null
                    ? questionRepository.findByQuestionCategoryId(categoryId)
                    : questionRepository.findAll();
            String json = gson.toJson(questions);
            writeResponse(response, "questions.json", "application/json", json);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @GetMapping("/questions/csv")
    void exportQuestionsCsv(HttpServletResponse response,
                            @RequestParam(required = false) Integer categoryId) {
        try {
            List<Question> questions = categoryId != null
                    ? questionRepository.findByQuestionCategoryId(categoryId)
                    : questionRepository.findAll();
            StringBuilder csv = new StringBuilder();
            csv.append("题目ID,题目名称,题型,学科,难度,解析,考点,易错点\n");
            for (Question q : questions) {
                csv.append(escapeCsv(q.getQuestionId())).append(",");
                csv.append(escapeCsv(q.getQuestionName())).append(",");
                csv.append(getTypeName(q.getQuestionTypeId())).append(",");
                csv.append(getCategoryName(q.getQuestionCategoryId())).append(",");
                csv.append(getDifficultyName(q.getDifficulty())).append(",");
                csv.append(escapeCsv(q.getAnalysis())).append(",");
                csv.append(escapeCsv(q.getKeyPoints())).append(",");
                csv.append(escapeCsv(q.getEasyMistakes())).append("\n");
            }
            writeResponse(response, "questions.csv", "text/csv", csv.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @GetMapping("/wrong/json")
    void exportWrongJson(HttpServletResponse response, @RequestParam String userId) {
        try {
            List<WrongQuestion> wrongs = wrongQuestionRepository.findByUserIdOrderByWrongCountDesc(userId);
            List<Map<String, Object>> result = new ArrayList<>();
            for (WrongQuestion w : wrongs) {
                Map<String, Object> item = new HashMap<>();
                item.put("questionId", w.getQuestionId());
                item.put("wrongCount", w.getWrongCount());
                item.put("masteryLevel", w.getMasteryLevel());
                item.put("note", w.getNote());
                item.put("lastWrongTime", w.getLastWrongTime());
                Question q = questionRepository.findById(w.getQuestionId() != null ? w.getQuestionId().toString() : "").orElse(null);
                if (q != null) {
                    item.put("questionName", q.getQuestionName());
                    item.put("questionDescription", q.getQuestionDescription());
                }
                result.add(item);
            }
            String json = gson.toJson(result);
            writeResponse(response, "wrong_questions.json", "application/json", json);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @GetMapping("/wrong/csv")
    void exportWrongCsv(HttpServletResponse response, @RequestParam String userId) {
        try {
            List<WrongQuestion> wrongs = wrongQuestionRepository.findByUserIdOrderByWrongCountDesc(userId);
            StringBuilder csv = new StringBuilder();
            csv.append("题目ID,题目名称,错误次数,掌握程度,最后错误时间,笔记\n");
            for (WrongQuestion w : wrongs) {
                Question q = questionRepository.findById(w.getQuestionId() != null ? w.getQuestionId().toString() : "").orElse(null);
                csv.append(escapeCsv(w.getQuestionId() != null ? w.getQuestionId().toString() : "")).append(",");
                csv.append(escapeCsv(q != null ? q.getQuestionName() : "")).append(",");
                csv.append(w.getWrongCount()).append(",");
                csv.append(getMasteryName(w.getMasteryLevel())).append(",");
                csv.append(w.getLastWrongTime()).append(",");
                csv.append(escapeCsv(w.getNote())).append("\n");
            }
            writeResponse(response, "wrong_questions.csv", "text/csv", csv.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @GetMapping("/learning/json")
    void exportLearningJson(HttpServletResponse response, @RequestParam String userId) {
        try {
            List<LearningRecord> records = learningRecordRepository.findByUserIdOrderByDateDesc(userId);
            String json = gson.toJson(records);
            writeResponse(response, "learning_records.json", "application/json", json);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @GetMapping("/learning/csv")
    void exportLearningCsv(HttpServletResponse response, @RequestParam String userId) {
        try {
            List<LearningRecord> records = learningRecordRepository.findByUserIdOrderByDateDesc(userId);
            StringBuilder csv = new StringBuilder();
            csv.append("日期,学习时长(分钟),答题总数,正确数,学科ID\n");
            for (LearningRecord r : records) {
                csv.append(r.getDate()).append(",");
                csv.append(r.getStudyMinutes()).append(",");
                csv.append(r.getTotalQuestions()).append(",");
                csv.append(r.getCorrectCount()).append(",");
                csv.append(r.getCategoryId()).append("\n");
            }
            writeResponse(response, "learning_records.csv", "text/csv", csv.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @GetMapping("/exam/report")
    void exportExamReport(HttpServletResponse response, @RequestParam String userId) {
        try {
            Map<String, Object> report = new HashMap<>();
            List<WrongQuestion> wrongs = wrongQuestionRepository.findByUserIdOrderByWrongCountDesc(userId);
            List<LearningRecord> records = learningRecordRepository.findByUserIdOrderByDateDesc(userId);

            report.put("userId", userId);
            report.put("reportDate", new Date());
            report.put("wrongQuestionCount", wrongs.size());
            report.put("totalStudyDays", records.size());
            report.put("totalStudyMinutes", records.stream().mapToInt(LearningRecord::getStudyMinutes).sum());
            report.put("totalQuestions", records.stream().mapToInt(LearningRecord::getTotalQuestions).sum());
            report.put("totalCorrect", records.stream().mapToInt(LearningRecord::getCorrectCount).sum());

            List<Map<String, Object>> wrongList = new ArrayList<>();
            for (WrongQuestion w : wrongs) {
                Map<String, Object> item = new HashMap<>();
                Question q = questionRepository.findById(w.getQuestionId() != null ? w.getQuestionId().toString() : "").orElse(null);
                item.put("questionId", w.getQuestionId());
                item.put("questionName", q != null ? q.getQuestionName() : "");
                item.put("wrongCount", w.getWrongCount());
                item.put("masteryLevel", w.getMasteryLevel());
                wrongList.add(item);
            }
            report.put("wrongQuestions", wrongList);

            String json = gson.toJson(report);
            writeResponse(response, "exam_report.json", "application/json", json);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void writeResponse(HttpServletResponse response, String filename, String contentType, String content) throws IOException {
        response.setContentType(contentType + "; charset=utf-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + new String(filename.getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1) + "\"");
        PrintWriter writer = response.getWriter();
        writer.print(content);
        writer.flush();
        writer.close();
    }

    private String escapeCsv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private String getTypeName(Integer t) {
        if (t == null) return "未知";
        switch (t) {
            case 1: return "单选";
            case 2: return "多选";
            case 3: return "判断";
            default: return "未知";
        }
    }

    private String getCategoryName(Integer c) {
        Map<Integer, String> map = new HashMap<>();
        map.put(1, "英语"); map.put(2, "高数"); map.put(3, "大物"); map.put(4, "线代"); map.put(5, "程序设计");
        map.put(11, "言语理解与表达"); map.put(12, "判断推理"); map.put(13, "图形推理");
        map.put(14, "数量关系"); map.put(15, "资料分析");
        return map.getOrDefault(c, "未知");
    }

    private String getDifficultyName(Integer d) {
        if (d == null) return "未设置";
        switch (d) {
            case 1: return "简单";
            case 2: return "中等";
            case 3: return "困难";
            default: return "未设置";
        }
    }

    private String getMasteryName(Integer m) {
        if (m == null) return "未掌握";
        switch (m) {
            case 0: return "未掌握";
            case 1: return "部分掌握";
            case 2: return "已掌握";
            default: return "未掌握";
        }
    }
}
