package lsgwr.exam.entity;

import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

@Data
@Entity
@Table(name = "question_tag_rel")
public class QuestionTagRel {

    @Id
    @GeneratedValue
    private Integer id;

    private String questionId;

    private Integer questionTagId;
}
