package br.com.occupational.exams.examination.breathalyzer.dto;

import br.com.occupational.exams.examination.common.ExaminationResult;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record BreathalyzerExamDataDTO(
    UUID id,
    String examinerName,
    String examinerCoren,
    LocalDate testDate,
    LocalTime testTime,
    @NotNull String deviceNumber,
    @NotNull BigDecimal detectedValue,
    @NotNull Integer testNumber,
    String occurrences,
    @NotNull ExaminationResult finalResult,
    String examinerSignature,
    LocalDate signatureDate
) {}

public record BreathalyzerExamCreateDTO(
    @NotNull UUID employeeId,
    @NotNull UUID companyId,
    @NotNull UUID technicianId,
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

public record BreathalyzerConsentDTO(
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

public record BreathalyzerConsentCreateDTO(
    @NotNull String employeeFullName,
    @NotNull LocalDate employeeBirthDate,
    @NotNull String employeeCompany,
    @NotNull String employeeRegistration,
    String employeeContact,
    @NotNull String consentText,
    String employeeSignature,
    LocalDate signatureDate
) {}