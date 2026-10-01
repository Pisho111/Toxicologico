package br.com.occupational.exams.examination.toxicological.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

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
