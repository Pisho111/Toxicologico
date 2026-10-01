package br.com.occupational.exams.examination.toxicological.dto;

import br.com.occupational.exams.examination.common.ExaminationMotive;
import br.com.occupational.exams.examination.common.ExaminationResult;
import br.com.occupational.exams.examination.toxicological.ToxicologicalTestResult;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record ToxicologicalExamCreateDTO(
    @NotNull UUID employeeId,
    @NotNull UUID companyId,
    @NotNull UUID technicianId,
    @NotNull ExaminationMotive motive,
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
    LocalDate signatureDate,
    // Consent fields
    String consentText,
    String employeeFullName,
    LocalDate employeeBirthDate,
    String employeeCompany,
    String employeeRegistration,
    String employeeContact,
    String employeeSignature
) {}
