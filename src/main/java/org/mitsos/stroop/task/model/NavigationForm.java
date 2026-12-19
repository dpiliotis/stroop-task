package org.mitsos.stroop.task.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Map;

@Getter
@Setter
@ToString
public class NavigationForm {
    private String destination;
    private Integer numOfQuestions;
    private String language;
    private Map<String, String> availableLanguages;
}