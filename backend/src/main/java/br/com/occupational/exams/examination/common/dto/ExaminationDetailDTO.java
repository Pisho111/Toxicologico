package br.com.occupational.exams.examination.common.dto;

import br.com.occupational.exams.examination.common.ExaminationMotive;
import br.com.occupational.exams.examination.common.ExaminationResult;
import br.com.occupational.exams.examination.common.ExaminationStatus;
import br.com.occupational.exams.examination.common.ExaminationType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public record ExaminationDetailDTO(
    UUID id,
    UUID employeeId,
    String employeeName,
    UUID companyId,
    String companyName,
    UUID technicianId,
    String technicianName,
    ExaminationType type,
    ExaminationMotive motive,
    LocalDate examinationDate,
    LocalTime examinationTime,
    ExaminationResult result,
    ExaminationStatus status,
    String observations,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    LocalDateTime finalizedAt,
    UUID finalizedBy,
    EmployeeSnapshotDTO employeeSnapshot,
    TechnicianSnapshotDTO technicianSnapshot,
    CompanySnapshotDTO companySnapshot
) {}
