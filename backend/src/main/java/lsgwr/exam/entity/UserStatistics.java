package lsgwr.exam.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@DynamicUpdate
@Table(name = "user_statistics")
public class UserStatistics {

    @Id
    @GeneratedValue
    private Integer id;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "total_study_days")
    private Integer totalStudyDays = 0;

    @Column(name = "total_study_minutes")
    private Integer totalStudyMinutes = 0;

    @Column(name = "total_questions")
    private Integer totalQuestions = 0;

    @Column(name = "total_correct")
    private Integer totalCorrect = 0;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "update_time")
    private Date updateTime;
}
