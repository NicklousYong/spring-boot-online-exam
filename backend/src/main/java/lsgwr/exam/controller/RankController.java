package lsgwr.exam.controller;

import lsgwr.exam.entity.ExamRank;
import lsgwr.exam.entity.MockExamRecord;
import lsgwr.exam.entity.User;
import lsgwr.exam.repository.ExamRankRepository;
import lsgwr.exam.repository.MockExamRecordRepository;
import lsgwr.exam.repository.UserRepository;
import lsgwr.exam.vo.ResultVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/rank")
public class RankController {

    @Resource
    private ExamRankRepository rankRepository;

    @Resource
    private MockExamRecordRepository recordRepository;

    @Resource
    private UserRepository userRepository;

    @GetMapping("/exam/{examId}")
    ResultVO<List<Map<String, Object>>> examRank(@PathVariable Integer examId) {
        try {
            List<ExamRank> ranks = rankRepository.findByExamIdOrderByRankAsc(examId);
            List<Map<String, Object>> result = new ArrayList<>();
            for (ExamRank r : ranks) {
                Map<String, Object> item = new HashMap<>();
                item.put("rank", r.getRank());
                item.put("userId", r.getUserId());
                item.put("score", r.getScore());
                item.put("username", getUsername(r.getUserId()));
                result.add(item);
            }
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/user/{userId}")
    ResultVO<List<Map<String, Object>>> userRank(@PathVariable String userId) {
        try {
            List<ExamRank> ranks = rankRepository.findTop10ByUserIdOrderByCreateTimeDesc(userId);
            List<Map<String, Object>> result = new ArrayList<>();
            for (ExamRank r : ranks) {
                Map<String, Object> item = new HashMap<>();
                item.put("examId", r.getExamId());
                item.put("score", r.getScore());
                item.put("rank", r.getRank());
                item.put("createTime", formatDateTime(r.getCreateTime()));
                result.add(item);
            }
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/user/current/{userId}")
    ResultVO<Map<String, Object>> currentRank(@PathVariable String userId) {
        try {
            List<ExamRank> ranks = rankRepository.findByUserIdOrderByCreateTimeDesc(userId);
            if (ranks.isEmpty()) {
                return new ResultVO<>(0, "暂无排名", null);
            }
            ExamRank latest = ranks.get(0);
            Map<String, Object> result = new HashMap<>();
            result.put("examId", latest.getExamId());
            result.put("score", latest.getScore());
            result.put("rank", latest.getRank());
            result.put("createTime", formatDateTime(latest.getCreateTime()));
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @PostMapping("/generate/{examId}")
    ResultVO<Void> generateRank(@PathVariable Integer examId) {
        try {
            List<MockExamRecord> records = recordRepository.findByExamIdAndStatus(examId, 1);
            if (records.isEmpty()) {
                return new ResultVO<>(-1, "该考试暂无已提交记录", null);
            }

            List<ExamRank> oldRanks = rankRepository.findByExamIdOrderByRankAsc(examId);
            rankRepository.deleteAll(oldRanks);

            List<MockExamRecord> sorted = records.stream()
                    .sorted((a, b) -> Double.compare(b.getScore(), a.getScore()))
                    .collect(Collectors.toList());

            int currentRank = 1;
            Double prevScore = null;
            for (int i = 0; i < sorted.size(); i++) {
                MockExamRecord r = sorted.get(i);
                if (prevScore != null && !prevScore.equals(r.getScore())) {
                    currentRank = i + 1;
                }
                prevScore = r.getScore();

                ExamRank rank = new ExamRank();
                rank.setExamId(examId);
                rank.setUserId(r.getUserId());
                rank.setScore(r.getScore());
                rank.setRank(currentRank);
                rank.setCreateTime(new Date());
                rankRepository.save(rank);
            }
            return new ResultVO<>(0, "排名生成成功，共" + sorted.size() + "人", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "生成失败", null);
        }
    }

    @GetMapping("/leaderboard")
    ResultVO<List<Map<String, Object>>> leaderboard(@RequestParam(required = false, defaultValue = "10") Integer limit) {
        try {
            List<ExamRank> allRanks = rankRepository.findAll();
            Map<String, Double> userMaxScores = new HashMap<>();
            for (ExamRank r : allRanks) {
                userMaxScores.merge(r.getUserId(), r.getScore(), Math::max);
            }

            List<Map.Entry<String, Double>> sortedList = userMaxScores.entrySet().stream()
                    .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                    .limit(limit)
                    .collect(Collectors.toList());

            List<Map<String, Object>> result = new ArrayList<>();
            for (int i = 0; i < sortedList.size(); i++) {
                Map.Entry<String, Double> entry = sortedList.get(i);
                Map<String, Object> item = new HashMap<>();
                item.put("rank", i + 1);
                item.put("userId", entry.getKey());
                item.put("username", getUsername(entry.getKey()));
                item.put("maxScore", entry.getValue());
                result.add(item);
            }
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/trend/{userId}")
    ResultVO<List<Map<String, Object>>> trend(@PathVariable String userId) {
        try {
            List<ExamRank> ranks = rankRepository.findByUserIdOrderByCreateTimeDesc(userId);
            List<Map<String, Object>> result = new ArrayList<>();
            for (ExamRank r : ranks) {
                Map<String, Object> item = new HashMap<>();
                item.put("score", r.getScore());
                item.put("rank", r.getRank());
                item.put("date", formatDate(r.getCreateTime()));
                result.add(item);
            }
            Collections.reverse(result);
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    private String getUsername(String userId) {
        try {
            User user = userRepository.findById(userId).orElse(null);
            return user != null ? (user.getUserNickname() != null ? user.getUserNickname() : user.getUserUsername()) : userId;
        } catch (Exception e) {
            return userId;
        }
    }

    private String formatDate(Date date) {
        if (date == null) return "";
        return new java.text.SimpleDateFormat("yyyy-MM-dd").format(date);
    }

    private String formatDateTime(Date date) {
        if (date == null) return "";
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date);
    }
}
