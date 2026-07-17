package lsgwr.exam.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@DynamicUpdate
@Table(name = "favorite_question")
public class FavoriteQuestion {
    @Id
    @GeneratedValue
    private Integer id;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "question_id")
    private String questionId;

    @Column(name = "folder_name")
    private String folderName = "默认";

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "create_time")
    private Date createTime;
}
