package org.ewaapp.service.impl;

import org.ewaapp.model.dto.SurveyRequestDTO;
import org.ewaapp.service.RecommendationService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class RecommendationServiceImpl implements RecommendationService {

    @Override
    public String generateRecommendations(String riskLevel, List<String> answers) {
        StringBuilder recommendations = new StringBuilder();

        // Общие рекомендации по уровню риска
        switch (riskLevel) {
            case "LOW":
                recommendations.append("✅ У вас хорошие привычки работы с экранами. ");
                recommendations.append("Продолжайте делать перерывы и следить за гигиеной зрения.\n\n");
                break;

            case "MEDIUM":
                recommendations.append("⚠️ Есть некоторые факторы риска. Рекомендации:\n");
                recommendations.append("• Делайте перерыв 5-10 минут каждый час работы за экраном\n");
                recommendations.append("• Используйте правило 20-20-20\n");
                recommendations.append("• Настройте яркость и контрастность экрана\n\n");
                break;

            case "HIGH":
                recommendations.append("🔴 Высокая нагрузка на зрение. Срочные рекомендации:\n");
                recommendations.append("• Консультация офтальмолога\n");
                recommendations.append("• Очки с защитой от синего света\n");
                recommendations.append("• Ограничьте экранное время\n");
                recommendations.append("• Ежедневная гимнастика для глаз\n\n");
                break;
        }

        // Персональные рекомендации на основе ответов
        if (answers.size() > 2) {
            if (answers.get(2).contains("темноте") || answers.get(2).contains("Часто")) {
                recommendations.append("💡 Работайте только при хорошем освещении!\n");
            }

            if (answers.size() > 3 && answers.get(3).equals("Нет")) {
                recommendations.append("👓 Используйте защиту от синего света на всех устройствах\n");
            }

            if (answers.size() > 5 && answers.get(5).contains("никогда")) {
                recommendations.append("🧘 Начните с простой гимнастики: каждые 20 минут смотрите вдаль на 20 секунд\n");
            }
        }

        return recommendations.toString();
    }
}
