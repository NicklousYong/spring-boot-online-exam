package lsgwr.exam.controller;

import lsgwr.exam.entity.UserNote;
import lsgwr.exam.repository.UserNoteRepository;
import lsgwr.exam.vo.ResultVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/note")
public class NoteController {

    @Resource
    private UserNoteRepository noteRepository;

    @PostMapping("/create")
    ResultVO<UserNote> create(@RequestBody UserNote note) {
        try {
            note.setCreateTime(new Date());
            note.setUpdateTime(new Date());
            UserNote saved = noteRepository.save(note);
            return new ResultVO<>(0, "创建成功", saved);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "创建失败", null);
        }
    }

    @PutMapping("/update/{id}")
    ResultVO<UserNote> update(@PathVariable Integer id, @RequestBody UserNote note) {
        try {
            UserNote existing = noteRepository.findById(id).orElse(null);
            if (existing == null) {
                return new ResultVO<>(-1, "笔记不存在", null);
            }
            if (note.getTitle() != null) existing.setTitle(note.getTitle());
            if (note.getContent() != null) existing.setContent(note.getContent());
            existing.setUpdateTime(new Date());
            UserNote saved = noteRepository.save(existing);
            return new ResultVO<>(0, "更新成功", saved);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "更新失败", null);
        }
    }

    @GetMapping("/list")
    ResultVO<List<UserNote>> list(@RequestParam String userId,
                                   @RequestParam(required = false) Integer type) {
        try {
            List<UserNote> notes;
            if (type != null) {
                notes = noteRepository.findByUserIdAndTypeOrderByUpdateTimeDesc(userId, type);
            } else {
                notes = noteRepository.findByUserIdOrderByUpdateTimeDesc(userId);
            }
            return new ResultVO<>(0, "获取成功", notes);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @GetMapping("/search")
    ResultVO<List<UserNote>> search(@RequestParam String userId, @RequestParam String keyword) {
        try {
            List<UserNote> notes = noteRepository
                    .findByUserIdAndTitleContainingOrContentContainingOrderByUpdateTimeDesc(userId, keyword, keyword);
            return new ResultVO<>(0, "获取成功", notes);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultVO<>(-1, "搜索失败", null);
        }
    }

    @GetMapping("/target")
    ResultVO<UserNote> getByTarget(@RequestParam String userId, @RequestParam Integer type, @RequestParam String targetId) {
        try {
            UserNote note = noteRepository.findByUserIdAndTypeAndTargetId(userId, type, targetId);
            return new ResultVO<>(0, "获取成功", note);
        } catch (Exception e) {
            return new ResultVO<>(-1, "获取失败", null);
        }
    }

    @DeleteMapping("/delete/{id}")
    ResultVO<Void> delete(@PathVariable Integer id) {
        try {
            noteRepository.deleteById(id);
            return new ResultVO<>(0, "删除成功", null);
        } catch (Exception e) {
            return new ResultVO<>(-1, "删除失败", null);
        }
    }
}
