package br.com.occupational.exams.examination.respiratorfittest.dto;

import br.com.occupational.exams.examination.respiratorfittest.SpirometryResult;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record RespiratorFitTestMedicalEvaluationDTO(
    @NotNull Boolean medicalFacialDeformities,
    @NotNull Boolean medicalPulmonaryDiseases,
    @NotNull Boolean medicalCardiovascularDiseases,
    @NotNull Boolean medicalNeurologicalDiseases,
    @NotNull Boolean medicalPsychiatricConditions,
    @NotNull Boolean medicalOtherConditions,
    String medicalOtherDescription,
    @NotNull Boolean spirometryPerformed,
    LocalDate spirometryDate,
    SpirometryResult spirometryResult,
    String spirometryDescription,
    @NotNull Integer medicalEvaluationResult,
    String medicalRestrictionType,
    LocalDate nextTestDate,
    LocalDate nextSpirometryDate,
    String medicalEvaluationCity,
    @NotNull LocalDate medicalEvaluationDate,
    String medicalSignature
) {}
