package lsgwr.exam.controller;

import cn.hutool.core.util.IdUtil;
import lsgwr.exam.entity.Question;
import lsgwr.exam.repository.QuestionRepository;
import lsgwr.exam.vo.ResultVO;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

@RestController
@RequestMapping("/api/import")
public class ImportController {

    @Resource
    private QuestionRepository questionRepository;

    @PostMapping("/questions/json")
    ResultVO<Map<String, Object>> importJson(@RequestParam("file") MultipartFile file) {
        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            Gson gson = new Gson();
            List<Question> questions = gson.fromJson(content, new TypeToken<List<Question>>() {}.getType());
            return saveQuestions(questions);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "JSON解析失败: " + e.getMessage(), null);
        }
    }

    @PostMapping("/questions/csv")
    ResultVO<Map<String, Object>> importCsv(@RequestParam("file") MultipartFile file) {
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
            String header = reader.readLine();
            if (header == null) {
                return new ResultVO<>(-1, "CSV文件为空", null);
            }

            List<Question> questions = new ArrayList<>();
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                try {
                    String[] parts = line.split(",", -1);
                    if (parts.length < 5) continue;

                    Question q = new Question();
                    q.setQuestionId(IdUtil.simpleUUID());
                    q.setQuestionName(parts[0]);
                    q.setQuestionDescription(parts.length > 1 ? parts[1] : "");
                    q.setQuestionTypeId(parseInt(parts.length > 2 ? parts[2] : "1"));
                    q.setQuestionCategoryId(parseInt(parts.length > 3 ? parts[3] : "1"));
                    q.setQuestionAnswerOptionIds(parts.length > 4 ? parts[4] : "");
                    q.setQuestionOptionIds(parts.length > 5 ? parts[5] : "");
                    q.setDifficulty(parseInt(parts.length > 6 ? parts[6] : "2"));
                    if (parts.length > 7) q.setAnalysis(parts[7]);
                    if (parts.length > 8) q.setKeyPoints(parts[8]);
                    if (parts.length > 9) q.setEasyMistakes(parts[9]);
                    questions.add(q);
                } catch (Exception e) {
                    System.err.println("第" + lineNum + "行解析失败: " + e.getMessage());
                }
            }
            return saveQuestions(questions);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "CSV解析失败: " + e.getMessage(), null);
        }
    }

    @PostMapping("/questions/batch")
    ResultVO<Map<String, Object>> importBatch(@RequestBody List<Question> questions) {
        return saveQuestions(questions);
    }

    private ResultVO<Map<String, Object>> saveQuestions(List<Question> questions) {
        try {
            int success = 0, failed = 0;
            for (Question q : questions) {
                try {
                    if (q.getQuestionId() == null || q.getQuestionId().isEmpty()) {
                        q.setQuestionId(IdUtil.simpleUUID());
                    }
                    if (q.getQuestionTypeId() == null) q.setQuestionTypeId(1);
                    if (q.getQuestionCategoryId() == null) q.setQuestionCategoryId(1);
                    if (q.getDifficulty() == null) q.setDifficulty(2);
                    q.setCreateTime(new Date());
                    questionRepository.save(q);
                    success++;
                } catch (Exception e) {
                    failed++;
                }
            }
            Map<String, Object> result = new HashMap<>();
            result.put("total", questions.size());
            result.put("success", success);
            result.put("failed", failed);
            return new ResultVO<>(0, "导入完成", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "保存失败: " + e.getMessage(), null);
        }
    }

    @GetMapping("/template")
    ResultVO<Map<String, Object>> getTemplate() {
        Map<String, Object> template = new HashMap<>();
        template.put("csv_columns", "题目名称,题目描述,题型ID,学科ID,正确答案选项ID,所有选项ID,难度,解析,考点,易错点");
        template.put("json_example", "[{\"questionName\":\"题目名称\",\"questionDescription\":\"题目描述\",\"questionTypeId\":1,\"questionCategoryId\":1,\"questionAnswerOptionIds\":\"A\",\"questionOptionIds\":\"A|B|C|D\",\"difficulty\":2}]");
        template.put("question_types", "1-单选 2-多选 3-判断");
        template.put("categories", "1-英语 2-高数 3-大物 4-线代 5-程序设计 11-言语理解与表达 12-判断推理 13-图形推理 14-数量关系 15-资料分析");
        template.put("difficulty", "1-简单 2-中等 3-困难");
        return new ResultVO<>(0, "获取成功", template);
    }

    private Integer parseInt(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
