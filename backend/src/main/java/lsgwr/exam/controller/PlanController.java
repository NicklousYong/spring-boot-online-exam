package lsgwr.exam.controller;

import lsgwr.exam.entity.PlanTask;
import lsgwr.exam.entity.StudyPlan;
import lsgwr.exam.repository.PlanTaskRepository;
import lsgwr.exam.repository.StudyPlanRepository;
import lsgwr.exam.vo.ResultVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@RequestMapping("/api/plan")
public class PlanController {

    @Resource
    private StudyPlanRepository planRepository;

    @Resource
    private PlanTaskRepository taskRepository;

    @PostMapping("/create")
    ResultVO<StudyPlan> create(@RequestBody Map<String, Object> params) {
        try {
            StudyPlan plan = new StudyPlan();
            plan.setUserId((String) params.get("userId"));
            plan.setTitle((String) params.get("title"));
            plan.setDescription((String) params.get("description"));
            plan.setStartDate(parseDate((String) params.get("startDate")));
            plan.setEndDate(parseDate((String) params.get("endDate")));
            plan.setStatus(0);
            plan.setCreateTime(new Date());
            plan = planRepository.save(plan);
            return new ResultVO<>(0, "创建成功", plan);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "创建失败", null);
        }
    }

    @GetMapping("/list")
    ResultVO<List<Map<String, Object>>> list(@RequestParam String userId,
                                              @RequestParam(required = false) Integer status) {
        try {
            List<StudyPlan> plans;
            if (status != null) {
                plans = planRepository.findByUserIdAndStatusOrderByCreateTimeDesc(userId, status);
            } else {
                plans = planRepository.findByUserIdOrderByCreateTimeDesc(userId);
            }
            List<Map<String, Object>> result = new ArrayList<>();
            for (StudyPlan p : plans) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", p.getId());
                item.put("title", p.getTitle());
                item.put("description", p.getDescription());
                item.put("startDate", formatDate(p.getStartDate()));
                item.put("endDate", formatDate(p.getEndDate()));
                item.put("status", p.getStatus());
                item.put("statusName", getStatusName(p.getStatus()));
                item.put("createTime", formatDateTime(p.getCreateTime()));

                List<PlanTask> tasks = taskRepository.findByPlanIdOrderByTargetDateAsc(p.getId());
                int total = tasks.size();
                int completed = (int) tasks.stream().filter(t -> t.getStatus() == 1).count();
                item.put("totalTasks", total);
                item.put("completedTasks", completed);
                item.put("progress", total > 0 ? Math.round(completed * 100.0 / total) : 0);
                result.add(item);
            }
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/detail/{id}")
    ResultVO<Map<String, Object>> detail(@PathVariable Integer id) {
        try {
            StudyPlan plan = planRepository.findById(id).orElse(null);
            if (plan == null) {
                return new ResultVO<>(-1, "计划不存在", null);
            }
            Map<String, Object> result = new HashMap<>();
            result.put("id", plan.getId());
            result.put("title", plan.getTitle());
            result.put("description", plan.getDescription());
            result.put("startDate", formatDate(plan.getStartDate()));
            result.put("endDate", formatDate(plan.getEndDate()));
            result.put("status", plan.getStatus());
            result.put("statusName", getStatusName(plan.getStatus()));

            List<PlanTask> tasks = taskRepository.findByPlanIdOrderByTargetDateAsc(id);
            List<Map<String, Object>> taskList = new ArrayList<>();
            for (PlanTask t : tasks) {
                Map<String, Object> taskItem = new HashMap<>();
                taskItem.put("id", t.getId());
                taskItem.put("content", t.getContent());
                taskItem.put("targetDate", formatDate(t.getTargetDate()));
                taskItem.put("status", t.getStatus());
                taskItem.put("statusName", t.getStatus() == 1 ? "已完成" : "未完成");
                taskList.add(taskItem);
            }
            result.put("tasks", taskList);
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @PutMapping("/update/{id}")
    ResultVO<Void> update(@PathVariable Integer id, @RequestBody Map<String, Object> params) {
        try {
            StudyPlan plan = planRepository.findById(id).orElse(null);
            if (plan == null) return new ResultVO<>(-1, "计划不存在", null);
            if (params.containsKey("title")) plan.setTitle((String) params.get("title"));
            if (params.containsKey("description")) plan.setDescription((String) params.get("description"));
            if (params.containsKey("startDate")) plan.setStartDate(parseDate((String) params.get("startDate")));
            if (params.containsKey("endDate")) plan.setEndDate(parseDate((String) params.get("endDate")));
            if (params.containsKey("status")) plan.setStatus(((Number) params.get("status")).intValue());
            planRepository.save(plan);
            return new ResultVO<>(0, "更新成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "更新失败", null);
        }
    }

    @DeleteMapping("/delete/{id}")
    ResultVO<Void> delete(@PathVariable Integer id) {
        try {
            planRepository.deleteById(id);
            taskRepository.deleteAll(taskRepository.findByPlanIdOrderByTargetDateAsc(id));
            return new ResultVO<>(0, "删除成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "删除失败", null);
        }
    }

    @PostMapping("/task/add")
    ResultVO<PlanTask> addTask(@RequestBody Map<String, Object> params) {
        try {
            PlanTask task = new PlanTask();
            task.setPlanId(((Number) params.get("planId")).intValue());
            task.setContent((String) params.get("content"));
            task.setTargetDate(parseDate((String) params.get("targetDate")));
            task.setStatus(0);
            task.setCreateTime(new Date());
            task = taskRepository.save(task);
            return new ResultVO<>(0, "添加成功", task);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "添加失败", null);
        }
    }

    @PutMapping("/task/status/{id}")
    ResultVO<Void> updateTaskStatus(@PathVariable Integer id, @RequestParam Integer status) {
        try {
            PlanTask task = taskRepository.findById(id).orElse(null);
            if (task == null) return new ResultVO<>(-1, "任务不存在", null);
            task.setStatus(status);
            taskRepository.save(task);
            return new ResultVO<>(0, "更新成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "更新失败", null);
        }
    }

    @DeleteMapping("/task/delete/{id}")
    ResultVO<Void> deleteTask(@PathVariable Integer id) {
        try {
            taskRepository.deleteById(id);
            return new ResultVO<>(0, "删除成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "删除失败", null);
        }
    }

    @GetMapping("/today")
    ResultVO<List<Map<String, Object>>> todayTasks(@RequestParam String userId) {
        try {
            List<StudyPlan> plans = planRepository.findByUserIdAndStatusOrderByCreateTimeDesc(userId, 0);
            List<Map<String, Object>> result = new ArrayList<>();
            Date today = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String todayStr = sdf.format(today);
            Date todayDate = sdf.parse(todayStr);

            for (StudyPlan plan : plans) {
                List<PlanTask> tasks = taskRepository.findByPlanIdAndTargetDate(plan.getId(), todayDate);
                for (PlanTask t : tasks) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("taskId", t.getId());
                    item.put("planId", plan.getId());
                    item.put("planTitle", plan.getTitle());
                    item.put("content", t.getContent());
                    item.put("status", t.getStatus());
                    result.add(item);
                }
            }
            return new ResultVO<>(0, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    private String getStatusName(Integer s) {
        if (s == null) return "未知";
        switch (s) {
            case 0: return "进行中";
            case 1: return "已完成";
            case 2: return "已取消";
            default: return "未知";
        }
    }

    private Date parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
        try {
            return new SimpleDateFormat("yyyy-MM-dd").parse(dateStr);
        } catch (Exception e) {
            return null;
        }
    }

    private String formatDate(Date date) {
        if (date == null) return "";
        return new SimpleDateFormat("yyyy-MM-dd").format(date);
    }

    private String formatDateTime(Date date) {
        if (date == null) return "";
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date);
    }
}
