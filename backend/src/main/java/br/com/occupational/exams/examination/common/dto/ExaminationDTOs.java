package br.com.occupational.exams.examination.common.dto;

import br.com.occupational.exams.examination.common.ExaminationMotive;
import br.com.occupational.exams.examination.common.ExaminationResult;
import br.com.occupational.exams.examination.common.ExaminationStatus;
import br.com.occupational.exams.examination.common.ExaminationType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record ExaminationListItemDTO(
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
    String observations
) {}

public record ExaminationCreateDTO(
    @NotNull UUID employeeId,
    @NotNull UUID companyId,
    @NotNull UUID technicianId,
    @NotNull ExaminationType type,
    @NotNull ExaminationMotive motive,
    @NotNull LocalDate examinationDate,
    @NotNull LocalTime examinationTime,
    @NotNull ExaminationResult result,
    @Size(max = 2000) String observations
) {}

public record ExaminationUpdateDTO(
    @NotNull ExaminationMotive motive,
    @NotNull LocalDate examinationDate,
    @NotNull LocalTime examinationTime,
    @NotNull ExaminationResult result,
    @Size(max = 2000) String observations
) {}

public record ExaminationFinalizeDTO(
    @NotNull UUID finalizedBy
) {}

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
    java.time.LocalDateTime createdAt,
    java.time.LocalDateTime updatedAt,
    java.time.LocalDateTime finalizedAt,
    UUID finalizedBy,
    EmployeeSnapshotDTO employeeSnapshot,
    TechnicianSnapshotDTO technicianSnapshot,
    CompanySnapshotDTO companySnapshot
) {}

public record EmployeeSnapshotDTO(
    String fullName,
    String cpf,
    String registration,
    String companyName,
    String area,
    String sector,
    String position,
    LocalDate birthDate,
    String phone,
    String email
) {}

public record TechnicianSnapshotDTO(
    String name,
    String coren
) {}

public record CompanySnapshotDTO(
    String name
) {}