package br.com.occupational.exams.examination.toxicological.dto;

import br.com.occupational.exams.examination.common.ExaminationResult;
import br.com.occupational.exams.examination.toxicological.ToxicologicalTestResult;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record ToxicologicalExamDataDTO(
    UUID id,
    String collectorName,
    String collectorCoren,
    LocalDate collectionDate,
    LocalTime collectionTime,
    BigDecimal urineTemperature,
    String medications,
    @NotNull ToxicologicalTestResult testResult,
    String positiveSubstances,
    @NotNull ExaminationResult finalResult,
    String examinerSignature,
    LocalDate signatureDate
) {}

public record ToxicologicalExamCreateDTO(
    @NotNull UUID employeeId,
    @NotNull UUID companyId,
    @NotNull UUID technicianId,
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

public record ToxicologicalConsentDTO(
    UUID id,
    String employeeFullName,
    LocalDate employeeBirthDate,
    String employeeCompany,
    String employeeRegistration,
    String employeeContact,
    String consentText,
    String employeeSignature,
    LocalDate signatureDate
) {}

public record ToxicologicalConsentCreateDTO(
    @NotNull String employeeFullName,
    @NotNull LocalDate employeeBirthDate,
    @NotNull String employeeCompany,
    @NotNull String employeeRegistration,
    String employeeContact,
    @NotNull String consentText,
    String employeeSignature,
    LocalDate signatureDate
) {}