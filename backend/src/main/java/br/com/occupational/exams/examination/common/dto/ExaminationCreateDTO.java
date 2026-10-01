package br.com.occupational.exams.examination.common.dto;

import br.com.occupational.exams.examination.common.ExaminationMotive;
import br.com.occupational.exams.examination.common.ExaminationResult;
import br.com.occupational.exams.examination.common.ExaminationType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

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
