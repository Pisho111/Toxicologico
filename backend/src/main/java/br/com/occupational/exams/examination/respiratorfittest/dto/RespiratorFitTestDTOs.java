package br.com.occupational.exams.examination.respiratorfittest.dto;

import br.com.occupational.exams.examination.common.ExaminationResult;
import br.com.occupational.exams.examination.respiratorfittest.RespiratorAcceptance;
import br.com.occupational.exams.examination.respiratorfittest.RespiratorSize;
import br.com.occupational.exams.examination.respiratorfittest.RespiratorTestResult;
import br.com.occupational.exams.examination.respiratorfittest.RespiratorType;
import br.com.occupational.exams.examination.respiratorfittest.SealTestResult;
import br.com.occupational.exams.examination.respiratorfittest.SensitiveTestType;
import br.com.occupational.exams.examination.respiratorfittest.SpirometryResult;
import br.com.occupational.exams.examination.respiratorfittest.VisionCorrection;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;

public record RespiratorFitTestDataDTO(
    UUID id,
    // Identificação
    @NotNull String employeeName,
    String employeeR3,
    @NotNull LocalDate testDate,
    String extension,
    String sectorSignal,
    String function,
    // Tipo de teste sensitivo
    @NotNull SensitiveTestType sensitiveTestType,
    String sensitiveTestOtherDescription,
    // Respirador
    @NotNull Boolean respiratorEvaluatedWithoutValve,
    @NotNull String respiratorModel,
    @NotNull String respiratorCa,
    // Tipo de respirador
    @NotNull RespiratorType respiratorType,
    // Tamanho
    @NotNull RespiratorSize respiratorSize,
    // Filtro 1
    String filter1Model,
    String filter1Ca,
    LocalDate filter1IndicatedDate,
    // Filtro 2
    String filter2Model,
    String filter2Ca,
    LocalDate filter2IndicatedDate,
    // Número de bombeadas
    @NotNull Integer pumpCount,
    // Correção de visão
    @NotNull VisionCorrection visionCorrection,
    // Teste qualitativo de vedação
    @NotNull SealTestResult positivePressureTest,
    @NotNull SealTestResult negativePressureTest,
    // Resultado do teste
    @NotNull RespiratorTestResult testResult,
    // Exercícios
    @NotNull Boolean exercise1NormalBreathing,
    @NotNull Boolean exercise2DeepBreathing,
    @NotNull Boolean exercise3HeadSideToSide,
    @NotNull Boolean exercise4HeadUpDown,
    @NotNull Boolean exercise5ReadText,
    @NotNull Boolean exercise6WalkInPlace,
    @NotNull Boolean exercise7NormalBreathingAgain,
    // Comentários e agentes de risco
    String comments,
    String riskAgents,
    // Uso do respirador
    Integer usageHoursPerDay,
    Integer usageDaysPerWeek,
    // Esforço físico
    @NotNull Boolean physicalEffortOver17kg,
    // Aceitação do respirador pelo empregado
    @NotNull RespiratorAcceptance respiratorAcceptance,
    String testOperatorName,
    String testOperatorRegistration,
    String employeeSignature,
    // Adaptação após 7 dias
    Boolean adaptationApproved,
    LocalDate adaptationDate,
    String adaptationSignature,
    // Avaliação médica
    @NotNull Boolean medicalFacialDeformities,
    @NotNull Boolean medicalPulmonaryDiseases,
    @NotNull Boolean medicalCardiovascularDiseases,
    @NotNull Boolean medicalNeurologicalDiseases,
    @NotNull Boolean medicalPsychiatricConditions,
    @NotNull Boolean medicalOtherConditions,
    String medicalOtherDescription,
    // Espirometria
    @NotNull Boolean spirometryPerformed,
    LocalDate spirometryDate,
    SpirometryResult spirometryResult,
    String spirometryDescription,
    // Resultado da avaliação médica
    @NotNull Integer medicalEvaluationResult,
    String medicalRestrictionType,
    LocalDate nextTestDate,
    LocalDate nextSpirometryDate,
    String medicalEvaluationCity,
    LocalDate medicalEvaluationDate,
    String medicalSignature
) {}

public record RespiratorFitTestCreateDTO(
    @NotNull UUID employeeId,
    @NotNull UUID companyId,
    @NotNull UUID technicianId,
    @NotNull String employeeName,
    String employeeR3,
    @NotNull LocalDate testDate,
    String extension,
    String sectorSignal,
    String function,
    @NotNull SensitiveTestType sensitiveTestType,
    String sensitiveTestOtherDescription,
    @NotNull Boolean respiratorEvaluatedWithoutValve,
    @NotNull String respiratorModel,
    @NotNull String respiratorCa,
    @NotNull RespiratorType respiratorType,
    @NotNull RespiratorSize respiratorSize,
    String filter1Model,
    String filter1Ca,
    LocalDate filter1IndicatedDate,
    String filter2Model,
    String filter2Ca,
    LocalDate filter2IndicatedDate,
    @NotNull Integer pumpCount,
    @NotNull VisionCorrection visionCorrection,
    @NotNull SealTestResult positivePressureTest,
    @NotNull SealTestResult negativePressureTest,
    @NotNull RespiratorTestResult testResult,
    @NotNull Boolean exercise1NormalBreathing,
    @NotNull Boolean exercise2DeepBreathing,
    @NotNull Boolean exercise3HeadSideToSide,
    @NotNull Boolean exercise4HeadUpDown,
    @NotNull Boolean exercise5ReadText,
    @NotNull Boolean exercise6WalkInPlace,
    @NotNull Boolean exercise7NormalBreathingAgain,
    String comments,
    String riskAgents,
    Integer usageHoursPerDay,
    Integer usageDaysPerWeek,
    @NotNull Boolean physicalEffortOver17kg,
    @NotNull RespiratorAcceptance respiratorAcceptance,
    String testOperatorName,
    String testOperatorRegistration,
    String employeeSignature,
    Boolean adaptationApproved,
    LocalDate adaptationDate,
    String adaptationSignature,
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
    LocalDate medicalEvaluationDate,
    String medicalSignature
) {}

public record RespiratorFitTestUpdateDTO(
    @NotNull String employeeName,
    String employeeR3,
    @NotNull LocalDate testDate,
    String extension,
    String sectorSignal,
    String function,
    @NotNull SensitiveTestType sensitiveTestType,
    String sensitiveTestOtherDescription,
    @NotNull Boolean respiratorEvaluatedWithoutValve,
    @NotNull String respiratorModel,
    @NotNull String respiratorCa,
    @NotNull RespiratorType respiratorType,
    @NotNull RespiratorSize respiratorSize,
    String filter1Model,
    String filter1Ca,
    LocalDate filter1IndicatedDate,
    String filter2Model,
    String filter2Ca,
    LocalDate filter2IndicatedDate,
    @NotNull Integer pumpCount,
    @NotNull VisionCorrection visionCorrection,
    @NotNull SealTestResult positivePressureTest,
    @NotNull SealTestResult negativePressureTest,
    @NotNull RespiratorTestResult testResult,
    @NotNull Boolean exercise1NormalBreathing,
    @NotNull Boolean exercise2DeepBreathing,
    @NotNull Boolean exercise3HeadSideToSide,
    @NotNull Boolean exercise4HeadUpDown,
    @NotNull Boolean exercise5ReadText,
    @NotNull Boolean exercise6WalkInPlace,
    @NotNull Boolean exercise7NormalBreathingAgain,
    String comments,
    String riskAgents,
    Integer usageHoursPerDay,
    Integer usageDaysPerWeek,
    @NotNull Boolean physicalEffortOver17kg,
    @NotNull RespiratorAcceptance respiratorAcceptance,
    String testOperatorName,
    String testOperatorRegistration,
    String employeeSignature,
    Boolean adaptationApproved,
    LocalDate adaptationDate,
    String adaptationSignature,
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
    LocalDate medicalEvaluationDate,
    String medicalSignature
) {}

public record RespiratorFitTestAdaptationDTO(
    @NotNull Boolean adaptationApproved,
    @NotNull LocalDate adaptationDate,
    String adaptationSignature
) {}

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