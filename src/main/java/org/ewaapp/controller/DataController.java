package org.ewaapp.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.ewaapp.model.SurveyResult;
import org.ewaapp.service.ExportSurveyService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Survey Management", description = "Выгрузка результатов конкретного пользователя")
public class DataController {
    private final ExportSurveyService exportSurveyService;

    @GetMapping("/export/{id}")
    public ResponseEntity<String> exportResult(@PathVariable Long id) {
        SurveyResult result = exportSurveyService.exportSurveyById(id);

        // Генерация PDF/CSV отчета
        String report = "report";
        //byte[] report = generatePdfReport(result);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=result-" + id + ".pdf")
                .body(report);
    }

//    public ResponseEntity<Resource> exportResult(@PathVariable Long id) {
//        SurveyResult result = repository.findById(id).orElseThrow();
//
//        // Генерация PDF/CSV отчета
//        byte[] report = generatePdfReport(result);
//
//        return ResponseEntity.ok()
//                .header(HttpHeaders.CONTENT_DISPOSITION,
//                        "attachment; filename=result-" + id + ".pdf")
//                .body(new ByteArrayResource(report));
//    }

}
