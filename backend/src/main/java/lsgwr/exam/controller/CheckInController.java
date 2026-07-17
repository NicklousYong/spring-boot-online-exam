package lsgwr.exam.controller;

import lsgwr.exam.entity.CheckIn;
import lsgwr.exam.repository.CheckInRepository;
import lsgwr.exam.vo.ResultVO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

@RestController
@RequestMapping("/api/checkin")
public class CheckInController {

    @Resource
    private CheckInRepository checkInRepository;

    @PostMapping("/today")
    ResultVO<CheckIn> checkIn(@RequestBody Map<String, Object> params) {
        try {
            String userId = (String) params.get("userId");
            Integer studyMinutes = params.get("studyMinutes") != null ? ((Number) params.get("studyMinutes")).intValue() : 0;
            String note = params.get("note") != null ? (String) params.get("note") : null;

            Date today = new Date();
            CheckIn existing = checkInRepository.findByUserIdAndDate(userId, today);

            if (existing != null) {
                existing.setStudyMinutes(existing.getStudyMinutes() + studyMinutes);
                if (note != null) existing.setNote(note);
                checkInRepository.save(existing);
                return new ResultVO<>(0, "今日已打卡，学习时长已更新", existing);
            }

            CheckIn checkIn = new CheckIn();
            checkIn.setUserId(userId);
            checkIn.setDate(today);
            checkIn.setStudyMinutes(studyMinutes);
            checkIn.setNote(note);
            checkIn.setCreateTime(new Date());
            CheckIn saved = checkInRepository.save(checkIn);
            return new ResultVO<>(0, "打卡成功", saved);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "打卡失败", null);
        }
    }

    @GetMapping("/status")
    ResultVO<Map<String, Object>> status(@RequestParam String userId) {
        try {
            Date today = new Date();
            CheckIn todayCheckIn = checkInRepository.findByUserIdAndDate(userId, today);

            List<CheckIn> allRecords = checkInRepository.findByUserIdOrderByDateDesc(userId);

            int streak = 0;
            Calendar cal = Calendar.getInstance();
            for (int i = 0; i < 365; i++) {
                CheckIn record = allRecords.stream()
                        .filter(r -> {
                            Calendar rc = Calendar.getInstance();
                            rc.setTime(r.getDate());
                            return rc.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
                                    rc.get(Calendar.DAY_OF_YEAR) == cal.get(Calendar.DAY_OF_YEAR);
                        })
                        .findFirst().orElse(null);

                if (record != null) {
                    streak++;
                } else if (i > 0) {
                    break;
                }
                cal.add(Calendar.DAY_OF_YEAR, -1);
            }

            int totalDays = allRecords.size();
            int totalMinutes = allRecords.stream().mapToInt(CheckIn::getStudyMinutes).sum();

            Map<String, Object> result = new HashMap<>();
            result.put("checkedToday", todayCheckIn != null);
            result.put("todayMinutes", todayCheckIn != null ? todayCheckIn.getStudyMinutes() : 0);
            result.put("streak", streak);
            result.put("totalDays", totalDays);
            result.put("totalMinutes", totalMinutes);
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/calendar")
    ResultVO<List<Map<String, Object>>> calendar(
            @RequestParam String userId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        try {
            List<CheckIn> records = checkInRepository.findByUserIdAndDateBetweenOrderByDateDesc(userId, startDate, endDate);
            List<Map<String, Object>> result = new ArrayList<>();
            for (CheckIn record : records) {
                Map<String, Object> item = new HashMap<>();
                item.put("date", record.getDate());
                item.put("studyMinutes", record.getStudyMinutes());
                item.put("note", record.getNote());
                result.add(item);
            }
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }
}
