package br.com.occupational.exams.examination.respiratorfittest;

import br.com.occupational.exams.examination.common.ExaminationResult;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "respirator_fit_test")
public class RespiratorFitTestData {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "examination_id")
    private RespiratorFitTest examination;

    // Identificação
    @Column(name = "employee_name", nullable = false)
    private String employeeName;

    @Column(name = "employee_r3")
    private String employeeR3;

    @Column(name = "test_date", nullable = false)
    private LocalDate testDate;

    @Column(name = "extension")
    private String extension;

    @Column(name = "sector_signal")
    private String sectorSignal;

    @Column(name = "function")
    private String function;

    // Tipo de teste sensitivo
    @Enumerated(EnumType.STRING)
    @Column(name = "sensitive_test_type", nullable = false)
    private SensitiveTestType sensitiveTestType;

    @Column(name = "sensitive_test_other_description", columnDefinition = "TEXT")
    private String sensitiveTestOtherDescription;

    // Respirador
    @Column(name = "respirator_evaluated_without_valve", nullable = false)
    private Boolean respiratorEvaluatedWithoutValve = true;

    @Column(name = "respirator_model", nullable = false)
    private String respiratorModel;

    @Column(name = "respirator_ca", nullable = false)
    private String respiratorCa;

    // Tipo de respirador
    @Enumerated(EnumType.STRING)
    @Column(name = "respirator_type", nullable = false)
    private RespiratorType respiratorType;

    // Tamanho
    @Enumerated(EnumType.STRING)
    @Column(name = "respirator_size", nullable = false)
    private RespiratorSize respiratorSize;

    // Filtro 1
    @Column(name = "filter1_model")
    private String filter1Model;

    @Column(name = "filter1_ca")
    private String filter1Ca;

    @Column(name = "filter1_indicated_date")
    private LocalDate filter1IndicatedDate;

    // Filtro 2
    @Column(name = "filter2_model")
    private String filter2Model;

    @Column(name = "filter2_ca")
    private String filter2Ca;

    @Column(name = "filter2_indicated_date")
    private LocalDate filter2IndicatedDate;

    // Número de bombeadas
    @Column(name = "pump_count", nullable = false)
    private Integer pumpCount;

    // Correção de visão
    @Enumerated(EnumType.STRING)
    @Column(name = "vision_correction", nullable = false)
    private VisionCorrection visionCorrection;

    // Teste qualitativo de vedação
    @Enumerated(EnumType.STRING)
    @Column(name = "positive_pressure_test", nullable = false)
    private SealTestResult positivePressureTest;

    @Enumerated(EnumType.STRING)
    @Column(name = "negative_pressure_test", nullable = false)
    private SealTestResult negativePressureTest;

    // Resultado do teste
    @Enumerated(EnumType.STRING)
    @Column(name = "test_result", nullable = false)
    private RespiratorTestResult testResult;

    // Exercícios (7 exercícios)
    @Column(name = "exercise_1_normal_breathing", nullable = false)
    private Boolean exercise1NormalBreathing = false;

    @Column(name = "exercise_2_deep_breathing", nullable = false)
    private Boolean exercise2DeepBreathing = false;

    @Column(name = "exercise_3_head_side_to_side", nullable = false)
    private Boolean exercise3HeadSideToSide = false;

    @Column(name = "exercise_4_head_up_down", nullable = false)
    private Boolean exercise4HeadUpDown = false;

    @Column(name = "exercise_5_read_text", nullable = false)
    private Boolean exercise5ReadText = false;

    @Column(name = "exercise_6_walk_in_place", nullable = false)
    private Boolean exercise6WalkInPlace = false;

    @Column(name = "exercise_7_normal_breathing_again", nullable = false)
    private Boolean exercise7NormalBreathingAgain = false;

    // Comentários e agentes de risco
    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    @Column(name = "risk_agents", columnDefinition = "TEXT")
    private String riskAgents;

    // Uso do respirador
    @Column(name = "usage_hours_per_day")
    private Integer usageHoursPerDay;

    @Column(name = "usage_days_per_week")
    private Integer usageDaysPerWeek;

    // Esforço físico
    @Column(name = "physical_effort_over_17kg", nullable = false)
    private Boolean physicalEffortOver17kg = false;

    // Aceitação do respirador pelo empregado
    @Enumerated(EnumType.STRING)
    @Column(name = "respirator_acceptance", nullable = false)
    private RespiratorAcceptance respiratorAcceptance;

    @Column(name = "test_operator_name")
    private String testOperatorName;

    @Column(name = "test_operator_registration")
    private String testOperatorRegistration;

    @Column(name = "employee_signature", columnDefinition = "TEXT")
    private String employeeSignature;

    // Adaptação após 7 dias (etapa posterior, opcional)
    @Column(name = "adaptation_approved")
    private Boolean adaptationApproved;

    @Column(name = "adaptation_date")
    private LocalDate adaptationDate;

    @Column(name = "adaptation_signature", columnDefinition = "TEXT")
    private String adaptationSignature;

    // Avaliação médica para uso de respiradores
    @Column(name = "medical_facial_deformities", nullable = false)
    private Boolean medicalFacialDeformities = false;

    @Column(name = "medical_pulmonary_diseases", nullable = false)
    private Boolean medicalPulmonaryDiseases = false;

    @Column(name = "medical_cardiovascular_diseases", nullable = false)
    private Boolean medicalCardiovascularDiseases = false;

    @Column(name = "medical_neurological_diseases", nullable = false)
    private Boolean medicalNeurologicalDiseases = false;

    @Column(name = "medical_psychiatric_conditions", nullable = false)
    private Boolean medicalPsychiatricConditions = false;

    @Column(name = "medical_other_conditions", nullable = false)
    private Boolean medicalOtherConditions = false;

    @Column(name = "medical_other_description", columnDefinition = "TEXT")
    private String medicalOtherDescription;

    // Espirometria (dentro da avaliação médica)
    @Column(name = "spirometry_performed", nullable = false)
    private Boolean spirometryPerformed = false;

    @Column(name = "spirometry_date")
    private LocalDate spirometryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "spirometry_result")
    private SpirometryResult spirometryResult;

    @Column(name = "spirometry_description", columnDefinition = "TEXT")
    private String spirometryDescription;

    // Resultado da avaliação médica
    @Column(name = "medical_evaluation_result", nullable = false)
    private Integer medicalEvaluationResult;

    @Column(name = "medical_restriction_type", columnDefinition = "TEXT")
    private String medicalRestrictionType;

    @Column(name = "next_test_date")
    private LocalDate nextTestDate;

    @Column(name = "next_spirometry_date")
    private LocalDate nextSpirometryDate;

    @Column(name = "medical_evaluation_city")
    private String medicalEvaluationCity;

    @Column(name = "medical_evaluation_date")
    private LocalDate medicalEvaluationDate;

    @Column(name = "medical_signature", columnDefinition = "TEXT")
    private String medicalSignature;

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public RespiratorFitTest getExamination() { return examination; }
    public void setExamination(RespiratorFitTest examination) { this.examination = examination; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public String getEmployeeR3() { return employeeR3; }
    public void setEmployeeR3(String employeeR3) { this.employeeR3 = employeeR3; }

    public LocalDate getTestDate() { return testDate; }
    public void setTestDate(LocalDate testDate) { this.testDate = testDate; }

    public String getExtension() { return extension; }
    public void setExtension(String extension) { this.extension = extension; }

    public String getSectorSignal() { return sectorSignal; }
    public void setSectorSignal(String sectorSignal) { this.sectorSignal = sectorSignal; }

    public String getFunction() { return function; }
    public void setFunction(String function) { this.function = function; }

    public SensitiveTestType getSensitiveTestType() { return sensitiveTestType; }
    public void setSensitiveTestType(SensitiveTestType sensitiveTestType) { this.sensitiveTestType = sensitiveTestType; }

    public String getSensitiveTestOtherDescription() { return sensitiveTestOtherDescription; }
    public void setSensitiveTestOtherDescription(String sensitiveTestOtherDescription) { this.sensitiveTestOtherDescription = sensitiveTestOtherDescription; }

    public Boolean getRespiratorEvaluatedWithoutValve() { return respiratorEvaluatedWithoutValve; }
    public void setRespiratorEvaluatedWithoutValve(Boolean respiratorEvaluatedWithoutValve) { this.respiratorEvaluatedWithoutValve = respiratorEvaluatedWithoutValve; }

    public String getRespiratorModel() { return respiratorModel; }
    public void setRespiratorModel(String respiratorModel) { this.respiratorModel = respiratorModel; }

    public String getRespiratorCa() { return respiratorCa; }
    public void setRespiratorCa(String respiratorCa) { this.respiratorCa = respiratorCa; }

    public RespiratorType getRespiratorType() { return respiratorType; }
    public void setRespiratorType(RespiratorType respiratorType) { this.respiratorType = respiratorType; }

    public RespiratorSize getRespiratorSize() { return respiratorSize; }
    public void setRespiratorSize(RespiratorSize respiratorSize) { this.respiratorSize = respiratorSize; }

    public String getFilter1Model() { return filter1Model; }
    public void setFilter1Model(String filter1Model) { this.filter1Model = filter1Model; }

    public String getFilter1Ca() { return filter1Ca; }
    public void setFilter1Ca(String filter1Ca) { this.filter1Ca = filter1Ca; }

    public LocalDate getFilter1IndicatedDate() { return filter1IndicatedDate; }
    public void setFilter1IndicatedDate(LocalDate filter1IndicatedDate) { this.filter1IndicatedDate = filter1IndicatedDate; }

    public String getFilter2Model() { return filter2Model; }
    public void setFilter2Model(String filter2Model) { this.filter2Model = filter2Model; }

    public String getFilter2Ca() { return filter2Ca; }
    public void setFilter2Ca(String filter2Ca) { this.filter2Ca = filter2Ca; }

    public LocalDate getFilter2IndicatedDate() { return filter2IndicatedDate; }
    public void setFilter2IndicatedDate(LocalDate filter2IndicatedDate) { this.filter2IndicatedDate = filter2IndicatedDate; }

    public Integer getPumpCount() { return pumpCount; }
    public void setPumpCount(Integer pumpCount) { this.pumpCount = pumpCount; }

    public VisionCorrection getVisionCorrection() { return visionCorrection; }
    public void setVisionCorrection(VisionCorrection visionCorrection) { this.visionCorrection = visionCorrection; }

    public SealTestResult getPositivePressureTest() { return positivePressureTest; }
    public void setPositivePressureTest(SealTestResult positivePressureTest) { this.positivePressureTest = positivePressureTest; }

    public SealTestResult getNegativePressureTest() { return negativePressureTest; }
    public void setNegativePressureTest(SealTestResult negativePressureTest) { this.negativePressureTest = negativePressureTest; }

    public RespiratorTestResult getTestResult() { return testResult; }
    public void setTestResult(RespiratorTestResult testResult) { this.testResult = testResult; }

    public Boolean getExercise1NormalBreathing() { return exercise1NormalBreathing; }
    public void setExercise1NormalBreathing(Boolean exercise1NormalBreathing) { this.exercise1NormalBreathing = exercise1NormalBreathing; }

    public Boolean getExercise2DeepBreathing() { return exercise2DeepBreathing; }
    public void setExercise2DeepBreathing(Boolean exercise2DeepBreathing) { this.exercise2DeepBreathing = exercise2DeepBreathing; }

    public Boolean getExercise3HeadSideToSide() { return exercise3HeadSideToSide; }
    public void setExercise3HeadSideToSide(Boolean exercise3HeadSideToSide) { this.exercise3HeadSideToSide = exercise3HeadSideToSide; }

    public Boolean getExercise4HeadUpDown() { return exercise4HeadUpDown; }
    public void setExercise4HeadUpDown(Boolean exercise4HeadUpDown) { this.exercise4HeadUpDown = exercise4HeadUpDown; }

    public Boolean getExercise5ReadText() { return exercise5ReadText; }
    public void setExercise5ReadText(Boolean exercise5ReadText) { this.exercise5ReadText = exercise5ReadText; }

    public Boolean getExercise6WalkInPlace() { return exercise6WalkInPlace; }
    public void setExercise6WalkInPlace(Boolean exercise6WalkInPlace) { this.exercise6WalkInPlace = exercise6WalkInPlace; }

    public Boolean getExercise7NormalBreathingAgain() { return exercise7NormalBreathingAgain; }
    public void setExercise7NormalBreathingAgain(Boolean exercise7NormalBreathingAgain) { this.exercise7NormalBreathingAgain = exercise7NormalBreathingAgain; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public String getRiskAgents() { return riskAgents; }
    public void setRiskAgents(String riskAgents) { this.riskAgents = riskAgents; }

    public Integer getUsageHoursPerDay() { return usageHoursPerDay; }
    public void setUsageHoursPerDay(Integer usageHoursPerDay) { this.usageHoursPerDay = usageHoursPerDay; }

    public Integer getUsageDaysPerWeek() { return usageDaysPerWeek; }
    public void setUsageDaysPerWeek(Integer usageDaysPerWeek) { this.usageDaysPerWeek = usageDaysPerWeek; }

    public Boolean getPhysicalEffortOver17kg() { return physicalEffortOver17kg; }
    public void setPhysicalEffortOver17kg(Boolean physicalEffortOver17kg) { this.physicalEffortOver17kg = physicalEffortOver17kg; }

    public RespiratorAcceptance getRespiratorAcceptance() { return respiratorAcceptance; }
    public void setRespiratorAcceptance(RespiratorAcceptance respiratorAcceptance) { this.respiratorAcceptance = respiratorAcceptance; }

    public String getTestOperatorName() { return testOperatorName; }
    public void setTestOperatorName(String testOperatorName) { this.testOperatorName = testOperatorName; }

    public String getTestOperatorRegistration() { return testOperatorRegistration; }
    public void setTestOperatorRegistration(String testOperatorRegistration) { this.testOperatorRegistration = testOperatorRegistration; }

    public String getEmployeeSignature() { return employeeSignature; }
    public void setEmployeeSignature(String employeeSignature) { this.employeeSignature = employeeSignature; }

    public Boolean getAdaptationApproved() { return adaptationApproved; }
    public void setAdaptationApproved(Boolean adaptationApproved) { this.adaptationApproved = adaptationApproved; }

    public LocalDate getAdaptationDate() { return adaptationDate; }
    public void setAdaptationDate(LocalDate adaptationDate) { this.adaptationDate = adaptationDate; }

    public String getAdaptationSignature() { return adaptationSignature; }
    public void setAdaptationSignature(String adaptationSignature) { this.adaptationSignature = adaptationSignature; }

    public Boolean getMedicalFacialDeformities() { return medicalFacialDeformities; }
    public void setMedicalFacialDeformities(Boolean medicalFacialDeformities) { this.medicalFacialDeformities = medicalFacialDeformities; }

    public Boolean getMedicalPulmonaryDiseases() { return medicalPulmonaryDiseases; }
    public void setMedicalPulmonaryDiseases(Boolean medicalPulmonaryDiseases) { this.medicalPulmonaryDiseases = medicalPulmonaryDiseases; }

    public Boolean getMedicalCardiovascularDiseases() { return medicalCardiovascularDiseases; }
    public void setMedicalCardiovascularDiseases(Boolean medicalCardiovascularDiseases) { this.medicalCardiovascularDiseases = medicalCardiovascularDiseases; }

    public Boolean getMedicalNeurologicalDiseases() { return medicalNeurologicalDiseases; }
    public void setMedicalNeurologicalDiseases(Boolean medicalNeurologicalDiseases) { this.medicalNeurologicalDiseases = medicalNeurologicalDiseases; }

    public Boolean getMedicalPsychiatricConditions() { return medicalPsychiatricConditions; }
    public void setMedicalPsychiatricConditions(Boolean medicalPsychiatricConditions) { this.medicalPsychiatricConditions = medicalPsychiatricConditions; }

    public Boolean getMedicalOtherConditions() { return medicalOtherConditions; }
    public void setMedicalOtherConditions(Boolean medicalOtherConditions) { this.medicalOtherConditions = medicalOtherConditions; }

    public String getMedicalOtherDescription() { return medicalOtherDescription; }
    public void setMedicalOtherDescription(String medicalOtherDescription) { this.medicalOtherDescription = medicalOtherDescription; }

    public Boolean getSpirometryPerformed() { return spirometryPerformed; }
    public void setSpirometryPerformed(Boolean spirometryPerformed) { this.spirometryPerformed = spirometryPerformed; }

    public LocalDate getSpirometryDate() { return spirometryDate; }
    public void setSpirometryDate(LocalDate spirometryDate) { this.spirometryDate = spirometryDate; }

    public SpirometryResult getSpirometryResult() { return spirometryResult; }
    public void setSpirometryResult(SpirometryResult spirometryResult) { this.spirometryResult = spirometryResult; }

    public String getSpirometryDescription() { return spirometryDescription; }
    public void setSpirometryDescription(String spirometryDescription) { this.spirometryDescription = spirometryDescription; }

    public Integer getMedicalEvaluationResult() { return medicalEvaluationResult; }
    public void setMedicalEvaluationResult(Integer medicalEvaluationResult) { this.medicalEvaluationResult = medicalEvaluationResult; }

    public String getMedicalRestrictionType() { return medicalRestrictionType; }
    public void setMedicalRestrictionType(String medicalRestrictionType) { this.medicalRestrictionType = medicalRestrictionType; }

    public LocalDate getNextTestDate() { return nextTestDate; }
    public void setNextTestDate(LocalDate nextTestDate) { this.nextTestDate = nextTestDate; }

    public LocalDate getNextSpirometryDate() { return nextSpirometryDate; }
    public void setNextSpirometryDate(LocalDate nextSpirometryDate) { this.nextSpirometryDate = nextSpirometryDate; }

    public String getMedicalEvaluationCity() { return medicalEvaluationCity; }
    public void setMedicalEvaluationCity(String medicalEvaluationCity) { this.medicalEvaluationCity = medicalEvaluationCity; }

    public LocalDate getMedicalEvaluationDate() { return medicalEvaluationDate; }
    public void setMedicalEvaluationDate(LocalDate medicalEvaluationDate) { this.medicalEvaluationDate = medicalEvaluationDate; }

    public String getMedicalSignature() { return medicalSignature; }
    public void setMedicalSignature(String medicalSignature) { this.medicalSignature = medicalSignature; }
}