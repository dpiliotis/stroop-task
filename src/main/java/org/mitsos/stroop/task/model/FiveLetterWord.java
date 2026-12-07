package org.mitsos.stroop.task.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.Instant;

@Getter
@Setter
@ToString
public class FiveLetterWord {

    private String id;
    private Integer numOfQuestions;
    private String word;
    private String response;
    private Instant generatedAt;
    private Instant respondedAt;

}
