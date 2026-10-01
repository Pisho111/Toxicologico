package br.com.occupational.exams.examination.toxicological.dto;

import java.time.LocalDate;
import java.util.UUID;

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
