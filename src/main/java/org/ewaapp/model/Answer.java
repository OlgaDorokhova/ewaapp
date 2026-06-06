package org.ewaapp.model;

import lombok.Data;

@Data
public class Answer {
    private Long id;
    private String questionKey;
    private String questionText;
    private String selectedOption;
    private Integer score;
}
