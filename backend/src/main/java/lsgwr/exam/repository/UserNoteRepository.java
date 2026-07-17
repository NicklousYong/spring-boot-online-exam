package lsgwr.exam.repository;

import lsgwr.exam.entity.UserNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserNoteRepository extends JpaRepository<UserNote, Integer> {
    List<UserNote> findByUserIdOrderByUpdateTimeDesc(String userId);
    List<UserNote> findByUserIdAndTypeOrderByUpdateTimeDesc(String userId, Integer type);
    UserNote findByUserIdAndTypeAndTargetId(String userId, Integer type, String targetId);
    List<UserNote> findByUserIdAndTitleContainingOrContentContainingOrderByUpdateTimeDesc(String userId, String title, String content);
}
