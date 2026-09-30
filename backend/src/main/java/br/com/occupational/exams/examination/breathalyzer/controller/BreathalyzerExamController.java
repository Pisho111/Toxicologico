package br.com.occupational.exams.examination.breathalyzer.controller;

import br.com.occupational.exams.examination.breathalyzer.BreathalyzerExam;
import br.com.occupational.exams.examination.breathalyzer.service.BreathalyzerExamService;
import br.com.occupational.exams.examination.breathalyzer.service.BreathalyzerPdfService;
import br.com.occupational.exams.examination.breathalyzer.dto.BreathalyzerExamCreateDTO;
import br.com.occupational.exams.examination.breathalyzer.dto.BreathalyzerExamUpdateDTO;
import br.com.occupational.exams.examination.breathalyzer.dto.BreathalyzerConsentCreateDTO;
import br.com.occupational.exams.examination.breathalyzer.dto.BreathalyzerExamDataDTO;
import br.com.occupational.exams.examination.breathalyzer.dto.BreathalyzerConsentDTO;
import br.com.occupational.exams.examination.common.dto.ExaminationDetailDTO;
import br.com.occupational.exams.examination.common.service.ExaminationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/examinations/breathalyzer")
public class BreathalyzerExamController {

    private final BreathalyzerExamService breathalyzerExamService;
    private final BreathalyzerPdfService breathalyzerPdfService;
    private final ExaminationService examinationService;

    public BreathalyzerExamController(BreathalyzerExamService breathalyzerExamService,
                                       BreathalyzerPdfService breathalyzerPdfService,
                                       ExaminationService examinationService) {
        this.breathalyzerExamService = breathalyzerExamService;
        this.breathalyzerPdfService = breathalyzerPdfService;
        this.examinationService = examinationService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<BreathalyzerExam> getById(@PathVariable UUID id) {
        return breathalyzerExamService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<BreathalyzerExam> create(@Valid @RequestBody BreathalyzerExamCreateDTO dto) {
        BreathalyzerExam exam = breathalyzerExamService.create(dto);
        return ResponseEntity.ok(exam);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BreathalyzerExam> update(@PathVariable UUID id, @Valid @RequestBody BreathalyzerExamUpdateDTO dto) {
        BreathalyzerExam exam = breathalyzerExamService.update(id, dto);
        return ResponseEntity.ok(exam);
    }

    @GetMapping("/{id}/data")
    public ResponseEntity<BreathalyzerExamDataDTO> getData(@PathVariable UUID id) {
        return breathalyzerExamService.findById(id)
                .map(breathalyzerExamService::toDataDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/consent")
    public ResponseEntity<BreathalyzerConsentDTO> createConsent(@PathVariable UUID id, @Valid @RequestBody BreathalyzerConsentCreateDTO dto) {
        var consent = breathalyzerExamService.createConsent(id, dto);
        return ResponseEntity.ok(breathalyzerExamService.toConsentDTO(consent));
    }

    @GetMapping("/{id}/consent")
    public ResponseEntity<BreathalyzerConsentDTO> getConsent(@PathVariable UUID id) {
        return breathalyzerExamService.findById(id)
                .map(BreathalyzerExam::getConsent)
                .map(breathalyzerExamService::toConsentDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/pdf/exam")
    public ResponseEntity<byte[]> generateExamPdf(@PathVariable UUID id) {
        return breathalyzerExamService.findById(id)
                .map(exam -> {
                    ExaminationDetailDTO detail = examinationService.findDetailById(id).orElse(null);
                    BreathalyzerExamDataDTO data = breathalyzerExamService.toDataDTO(exam);
                    byte[] pdf = breathalyzerPdfService.generateExamPdf(exam, detail, data);
                    
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_PDF);
                    headers.setContentDispositionFormData("inline", "teste-etilometro-" + id + ".pdf");
                    return ResponseEntity.ok()
                            .headers(headers)
                            .body(pdf);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/pdf/consent")
    public ResponseEntity<byte[]> generateConsentPdf(@PathVariable UUID id) {
        return breathalyzerExamService.findById(id)
                .map(exam -> {
                    ExaminationDetailDTO detail = examinationService.findDetailById(id).orElse(null);
                    BreathalyzerConsentDTO consent = breathalyzerExamService.toConsentDTO(exam.getConsent());
                    byte[] pdf = breathalyzerPdfService.generateConsentPdf(exam, detail, consent);
                    
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_PDF);
                    headers.setContentDispositionFormData("inline", "termo-anuencia-etilometro-" + id + ".pdf");
                    return ResponseEntity.ok()
                            .headers(headers)
                            .body(pdf);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}