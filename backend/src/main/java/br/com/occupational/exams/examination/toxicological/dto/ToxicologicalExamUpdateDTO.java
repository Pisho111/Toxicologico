package br.com.occupational.exams.examination.toxicological.dto;

import br.com.occupational.exams.examination.common.ExaminationResult;
import br.com.occupational.exams.examination.toxicological.ToxicologicalTestResult;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record ToxicologicalExamUpdateDTO(
    @NotNull String collectorName,
    @NotNull String collectorCoren,
    @NotNull LocalDate collectionDate,
    @NotNull LocalTime collectionTime,
    BigDecimal urineTemperature,
    String medications,
    @NotNull ToxicologicalTestResult testResult,
    String positiveSubstances,
    @NotNull ExaminationResult finalResult,
    String examinerSignature,
    LocalDate signatureDate
) {}
