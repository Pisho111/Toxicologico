package br.com.occupational.exams.examination.common.controller;

import br.com.occupational.exams.examination.common.Examination;
import br.com.occupational.exams.examination.common.ExaminationMotive;
import br.com.occupational.exams.examination.common.ExaminationResult;
import br.com.occupational.exams.examination.common.ExaminationStatus;
import br.com.occupational.exams.examination.common.ExaminationType;
import br.com.occupational.exams.examination.common.dto.ExaminationDetailDTO;
import br.com.occupational.exams.examination.common.dto.ExaminationListItemDTO;
import br.com.occupational.exams.examination.common.dto.ExaminationCreateDTO;
import br.com.occupational.exams.examination.common.dto.ExaminationUpdateDTO;
import br.com.occupational.exams.examination.common.dto.ExaminationFinalizeDTO;
import br.com.occupational.exams.examination.common.service.ExaminationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/examinations")
public class ExaminationController {

    private final ExaminationService examinationService;

    public ExaminationController(ExaminationService examinationService) {
        this.examinationService = examinationService;
    }

    @GetMapping
    public ResponseEntity<List<ExaminationListItemDTO>> listAll() {
        return ResponseEntity.ok(examinationService.findAll());
    }

    @GetMapping("/filter")
    public ResponseEntity<Page<ExaminationListItemDTO>> findWithFilters(
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) UUID companyId,
            @RequestParam(required = false) UUID technicianId,
            @RequestParam(required = false) ExaminationType type,
            @RequestParam(required = false) ExaminationStatus status,
            @RequestParam(required = false) ExaminationMotive motive,
            @RequestParam(required = false) ExaminationResult result,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @PageableDefault(size = 20, sort = "examinationDate") Pageable pageable) {
        return ResponseEntity.ok(examinationService.findWithFilters(
                employeeId, companyId, technicianId, type, status, motive, result, startDate, endDate, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExaminationDetailDTO> getById(@PathVariable UUID id) {
        return examinationService.findDetailById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Examination> create(@Valid @RequestBody ExaminationCreateDTO dto) {
        Examination exam = examinationService.create(dto);
        return ResponseEntity.ok(exam);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Examination> update(@PathVariable UUID id, @Valid @RequestBody ExaminationUpdateDTO dto) {
        Examination exam = examinationService.update(id, dto);
        return ResponseEntity.ok(exam);
    }

    @PostMapping("/{id}/finalize")
    public ResponseEntity<Examination> finalize(@PathVariable UUID id, @Valid @RequestBody ExaminationFinalizeDTO dto) {
        Examination exam = examinationService.finalize(id, dto);
        return ResponseEntity.ok(exam);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        examinationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}