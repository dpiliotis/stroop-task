package org.mitsos.stroop.task.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.Instant;
import java.util.Map;

@Getter
@Setter
@ToString
public class ColorWord {

    private String id;
    private Integer numOfQuestions;
    private String language;
    private Map<String, String> languageLabels;
    private String word;
    private String color;
    private String response;
    private Instant generatedAt;
    private Instant respondedAt;
}
