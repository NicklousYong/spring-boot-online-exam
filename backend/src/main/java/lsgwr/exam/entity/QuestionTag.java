package lsgwr.exam.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

@Data
@Entity
public class QuestionTag {

    @Id
    @GeneratedValue
    @JsonProperty("id")
    private Integer questionTagId;

    @JsonProperty("name")
    private String questionTagName;

    @JsonProperty("categoryId")
    private Integer questionCategoryId;

    @JsonProperty("description")
    private String questionTagDescription;
}
