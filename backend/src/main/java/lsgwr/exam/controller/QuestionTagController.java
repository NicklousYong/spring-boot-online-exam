package lsgwr.exam.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lsgwr.exam.entity.QuestionTag;
import lsgwr.exam.service.QuestionTagService;
import lsgwr.exam.vo.ResultVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Api(tags = "Question Tag APIs")
@RequestMapping("/api/question-tag")
public class QuestionTagController {

    private final QuestionTagService questionTagService;

    public QuestionTagController(QuestionTagService questionTagService) {
        this.questionTagService = questionTagService;
    }

    @GetMapping("/all")
    @ApiOperation("获取所有知识点标签")
    ResultVO<List<QuestionTag>> getAll() {
        try {
            return new ResultVO<>(0, "获取成功", questionTagService.findAll());
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/category/{categoryId}")
    @ApiOperation("按学科分类获取知识点标签")
    ResultVO<List<QuestionTag>> getByCategoryId(@PathVariable Integer categoryId) {
        try {
            return new ResultVO<>(0, "获取成功", questionTagService.findByCategoryId(categoryId));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/question/{questionId}")
    @ApiOperation("获取题目的知识点标签")
    ResultVO<List<QuestionTag>> getByQuestionId(@PathVariable String questionId) {
        try {
            return new ResultVO<>(0, "获取成功", questionTagService.findByQuestionId(questionId));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @PostMapping("/create")
    @ApiOperation("创建知识点标签")
    ResultVO<QuestionTag> create(@RequestBody QuestionTag questionTag) {
        try {
            QuestionTag tag = questionTagService.create(questionTag);
            return new ResultVO<>(0, "创建成功", tag);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "创建失败", null);
        }
    }

    @PostMapping("/update")
    @ApiOperation("更新知识点标签")
    ResultVO<QuestionTag> update(@RequestBody QuestionTag questionTag) {
        try {
            QuestionTag tag = questionTagService.update(questionTag);
            return new ResultVO<>(0, "更新成功", tag);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "更新失败", null);
        }
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除知识点标签")
    ResultVO<String> delete(@PathVariable Integer id) {
        try {
            questionTagService.delete(id);
            return new ResultVO<>(0, "删除成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "删除失败", null);
        }
    }
}
