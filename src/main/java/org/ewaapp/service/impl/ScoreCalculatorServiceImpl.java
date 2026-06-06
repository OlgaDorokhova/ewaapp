package org.ewaapp.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.ewaapp.service.ScoreCalculatorService;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class ScoreCalculatorServiceImpl implements ScoreCalculatorService {

    public int calculateTotalScore(List<String> answers) {
        // Логика расчета будет в основном сервисе
        return 0;
    }

    public String determineRiskLevel(int totalScore) {
        if (totalScore <= 15){
            return "LOW";
        } else if (totalScore <= 25) {
            return "MEDIUM";
        } else {
            return "HIGH";
        }
    }
}
