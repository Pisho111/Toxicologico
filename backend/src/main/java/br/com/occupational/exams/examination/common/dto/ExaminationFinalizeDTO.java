package br.com.occupational.exams.examination.common.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record ExaminationFinalizeDTO(
    @NotNull UUID finalizedBy
) {}
