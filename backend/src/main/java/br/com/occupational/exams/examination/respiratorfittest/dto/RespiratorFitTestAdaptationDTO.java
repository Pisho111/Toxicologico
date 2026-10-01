package br.com.occupational.exams.examination.respiratorfittest.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record RespiratorFitTestAdaptationDTO(
    @NotNull Boolean adaptationApproved,
    @NotNull LocalDate adaptationDate,
    String adaptationSignature
) {}
