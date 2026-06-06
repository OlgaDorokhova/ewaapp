package org.ewaapp.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private CsvProperties csv = new CsvProperties();
    private SurveyProperties survey = new SurveyProperties();

    @Data
    public static class CsvProperties {
        private String encoding = "UTF-8";
        private char delimiter = ',';
        private boolean hasHeader = true;
    }

    @Data
    public static class SurveyProperties {
        private int maxScore = 30;
        private RiskLevels riskLevels = new RiskLevels();

        @Data
        public static class RiskLevels {
            private int low = 15;
            private int medium = 25;
        }
    }
}
