package br.com.occupational.exams.examination.toxicological.controller;

import br.com.occupational.exams.examination.toxicological.ToxicologicalExam;
import br.com.occupational.exams.examination.toxicological.service.ToxicologicalExamService;
import br.com.occupational.exams.examination.toxicological.service.ToxicologicalPdfService;
import br.com.occupational.exams.examination.toxicological.dto.ToxicologicalExamCreateDTO;
import br.com.occupational.exams.examination.toxicological.dto.ToxicologicalExamUpdateDTO;
import br.com.occupational.exams.examination.toxicological.dto.ToxicologicalConsentCreateDTO;
import br.com.occupational.exams.examination.toxicological.dto.ToxicologicalExamDataDTO;
import br.com.occupational.exams.examination.toxicological.dto.ToxicologicalConsentDTO;
import br.com.occupational.exams.examination.common.dto.ExaminationDetailDTO;
import br.com.occupational.exams.examination.common.service.ExaminationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/examinations/toxicological")
public class ToxicologicalExamController {

    private final ToxicologicalExamService toxicologicalExamService;
    private final ToxicologicalPdfService toxicologicalPdfService;
    private final ExaminationService examinationService;

    public ToxicologicalExamController(ToxicologicalExamService toxicologicalExamService,
                                        ToxicologicalPdfService toxicologicalPdfService,
                                        ExaminationService examinationService) {
        this.toxicologicalExamService = toxicologicalExamService;
        this.toxicologicalPdfService = toxicologicalPdfService;
        this.examinationService = examinationService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ToxicologicalExam> getById(@PathVariable UUID id) {
        return toxicologicalExamService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ToxicologicalExam> create(@Valid @RequestBody ToxicologicalExamCreateDTO dto) {
        ToxicologicalExam exam = toxicologicalExamService.create(dto);
        return ResponseEntity.ok(exam);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ToxicologicalExam> update(@PathVariable UUID id, @Valid @RequestBody ToxicologicalExamUpdateDTO dto) {
        ToxicologicalExam exam = toxicologicalExamService.update(id, dto);
        return ResponseEntity.ok(exam);
    }

    @GetMapping("/{id}/data")
    public ResponseEntity<ToxicologicalExamDataDTO> getData(@PathVariable UUID id) {
        return toxicologicalExamService.findById(id)
                .map(toxicologicalExamService::toDataDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/consent")
    public ResponseEntity<ToxicologicalConsentDTO> createConsent(@PathVariable UUID id, @Valid @RequestBody ToxicologicalConsentCreateDTO dto) {
        var consent = toxicologicalExamService.createConsent(id, dto);
        return ResponseEntity.ok(toxicologicalExamService.toConsentDTO(consent));
    }

    @GetMapping("/{id}/consent")
    public ResponseEntity<ToxicologicalConsentDTO> getConsent(@PathVariable UUID id) {
        return toxicologicalExamService.findById(id)
                .map(ToxicologicalExam::getConsent)
                .map(toxicologicalExamService::toConsentDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/pdf/exam")
    public ResponseEntity<byte[]> generateExamPdf(@PathVariable UUID id) {
        return toxicologicalExamService.findById(id)
                .map(exam -> {
                    ExaminationDetailDTO detail = examinationService.findDetailById(id).orElse(null);
                    ToxicologicalExamDataDTO data = toxicologicalExamService.toDataDTO(exam);
                    byte[] pdf = toxicologicalPdfService.generateExamPdf(exam, detail, data);
                    
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_PDF);
                    headers.setContentDispositionFormData("inline", "teste-toxicologico-" + id + ".pdf");
                    return ResponseEntity.ok()
                            .headers(headers)
                            .body(pdf);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/pdf/consent")
    public ResponseEntity<byte[]> generateConsentPdf(@PathVariable UUID id) {
        return toxicologicalExamService.findById(id)
                .map(exam -> {
                    ExaminationDetailDTO detail = examinationService.findDetailById(id).orElse(null);
                    ToxicologicalConsentDTO consent = toxicologicalExamService.toConsentDTO(exam.getConsent());
                    byte[] pdf = toxicologicalPdfService.generateConsentPdf(exam, detail, consent);
                    
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_PDF);
                    headers.setContentDispositionFormData("inline", "termo-anuencia-toxicologico-" + id + ".pdf");
                    return ResponseEntity.ok()
                            .headers(headers)
                            .body(pdf);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}