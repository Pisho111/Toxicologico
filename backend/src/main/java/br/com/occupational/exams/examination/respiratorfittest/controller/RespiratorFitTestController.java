package br.com.occupational.exams.examination.respiratorfittest.controller;

import br.com.occupational.exams.examination.respiratorfittest.RespiratorFitTest;
import br.com.occupational.exams.examination.respiratorfittest.service.RespiratorFitTestService;
import br.com.occupational.exams.examination.respiratorfittest.service.RespiratorFitTestPdfService;
import br.com.occupational.exams.examination.respiratorfittest.dto.RespiratorFitTestCreateDTO;
import br.com.occupational.exams.examination.respiratorfittest.dto.RespiratorFitTestUpdateDTO;
import br.com.occupational.exams.examination.respiratorfittest.dto.RespiratorFitTestDataDTO;
import br.com.occupational.exams.examination.respiratorfittest.dto.RespiratorFitTestAdaptationDTO;
import br.com.occupational.exams.examination.respiratorfittest.dto.RespiratorFitTestMedicalEvaluationDTO;
import br.com.occupational.exams.examination.common.dto.ExaminationDetailDTO;
import br.com.occupational.exams.examination.common.service.ExaminationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/examinations/respirator-fit-test")
public class RespiratorFitTestController {

    private final RespiratorFitTestService respiratorFitTestService;
    private final RespiratorFitTestPdfService respiratorFitTestPdfService;
    private final ExaminationService examinationService;

    public RespiratorFitTestController(RespiratorFitTestService respiratorFitTestService,
                                       RespiratorFitTestPdfService respiratorFitTestPdfService,
                                       ExaminationService examinationService) {
        this.respiratorFitTestService = respiratorFitTestService;
        this.respiratorFitTestPdfService = respiratorFitTestPdfService;
        this.examinationService = examinationService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<RespiratorFitTest> getById(@PathVariable UUID id) {
        return respiratorFitTestService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<RespiratorFitTest> create(@Valid @RequestBody RespiratorFitTestCreateDTO dto) {
        RespiratorFitTest exam = respiratorFitTestService.create(dto);
        return ResponseEntity.ok(exam);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RespiratorFitTest> update(@PathVariable UUID id, @Valid @RequestBody RespiratorFitTestUpdateDTO dto) {
        RespiratorFitTest exam = respiratorFitTestService.update(id, dto);
        return ResponseEntity.ok(exam);
    }

    @GetMapping("/{id}/data")
    public ResponseEntity<RespiratorFitTestDataDTO> getData(@PathVariable UUID id) {
        return respiratorFitTestService.findById(id)
                .map(respiratorFitTestService::toDataDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/adaptation")
    public ResponseEntity<RespiratorFitTest> updateAdaptation(@PathVariable UUID id, @Valid @RequestBody RespiratorFitTestAdaptationDTO dto) {
        RespiratorFitTest exam = respiratorFitTestService.updateAdaptation(id, dto);
        return ResponseEntity.ok(exam);
    }

    @PostMapping("/{id}/medical-evaluation")
    public ResponseEntity<RespiratorFitTest> updateMedicalEvaluation(@PathVariable UUID id, @Valid @RequestBody RespiratorFitTestMedicalEvaluationDTO dto) {
        RespiratorFitTest exam = respiratorFitTestService.updateMedicalEvaluation(id, dto);
        return ResponseEntity.ok(exam);
    }

    @GetMapping("/{id}/pdf/exam")
    public ResponseEntity<byte[]> generateExamPdf(@PathVariable UUID id) {
        return respiratorFitTestService.findById(id)
                .map(exam -> {
                    ExaminationDetailDTO detail = examinationService.findDetailById(id).orElse(null);
                    RespiratorFitTestDataDTO data = respiratorFitTestService.toDataDTO(exam);
                    byte[] pdf = respiratorFitTestPdfService.generateExamPdf(exam, detail, data);
                    
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_PDF);
                    headers.setContentDispositionFormData("inline", "ensaio-vedacao-epr-" + id + ".pdf");
                    return ResponseEntity.ok()
                            .headers(headers)
                            .body(pdf);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}