package br.com.occupational.exams.examination.breathalyzer.dto;

import br.com.occupational.exams.examination.common.ExaminationResult;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record BreathalyzerExamUpdateDTO(
    @NotNull String examinerName,
    @NotNull String examinerCoren,
    @NotNull LocalDate testDate,
    @NotNull LocalTime testTime,
    @NotNull String deviceNumber,
    @NotNull BigDecimal detectedValue,
    @NotNull Integer testNumber,
    String occurrences,
    @NotNull ExaminationResult finalResult,
    String examinerSignature,
    LocalDate signatureDate
) {}
