package br.com.occupational.exams.examination.breathalyzer.dto;

import java.time.LocalDate;
import java.util.UUID;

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
