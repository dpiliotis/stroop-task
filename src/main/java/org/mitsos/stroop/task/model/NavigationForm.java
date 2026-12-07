package org.mitsos.stroop.task.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class NavigationForm {
    private String destination;
    private Integer numOfQuestions;
}