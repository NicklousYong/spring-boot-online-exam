package lsgwr.exam.entity;

import lombok.Data;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;

@Data
@Entity
@DynamicUpdate
@Table(name = "mock_exam_answer")
public class MockExamAnswer {

    @Id
    @GeneratedValue
    private Integer id;

    @Column(name = "record_id")
    private Integer recordId;

    @Column(name = "question_id")
    private Integer questionId;

    @Column(name = "user_answer", columnDefinition = "TEXT")
    private String userAnswer;

    @Column(name = "is_correct")
    private Boolean isCorrect;

    @Column(name = "answer_time")
    private Integer answerTime = 0;
}
