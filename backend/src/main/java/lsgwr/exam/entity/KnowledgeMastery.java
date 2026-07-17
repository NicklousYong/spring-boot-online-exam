package lsgwr.exam.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@DynamicUpdate
@Table(name = "knowledge_mastery")
public class KnowledgeMastery {
    @Id
    @GeneratedValue
    private Integer id;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "category_id")
    private Integer categoryId;

    @Column(name = "total_count")
    private Integer totalCount = 0;

    @Column(name = "correct_count")
    private Integer correctCount = 0;

    @Column(name = "mastery_rate")
    private Double masteryRate = 0.0;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "update_time")
    private Date updateTime;
}
