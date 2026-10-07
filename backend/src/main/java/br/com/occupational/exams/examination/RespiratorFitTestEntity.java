package br.com.occupational.exams.examination;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "respirator_fit_test_exams")
public class RespiratorFitTestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "exam_id", nullable = false, unique = true)
    private ExamEntity exam;

    @Column(name = "employee_r3", length = 128)
    private String employeeR3;

    @Column(name = "extension", length = 128)
    private String extension;

    @Column(name = "sector_signal", length = 255)
    private String sectorSignal;

    @Column(name = "job_function", length = 255)
    private String jobFunction;

    @Column(name = "sensitive_test_type", nullable = false, length = 64)
    private String sensitiveTestType;

    @Column(name = "sensitive_test_other", columnDefinition = "TEXT")
    private String sensitiveTestOther;

    @Column(name = "respirator_evaluated_without_valve", nullable = false)
    private boolean respiratorEvaluatedWithoutValve;

    @Column(name = "respirator_model", nullable = false, length = 255)
    private String respiratorModel;

    @Column(name = "respirator_ca", nullable = false, length = 64)
    private String respiratorCa;

    @Column(name = "respirator_type", nullable = false, length = 64)
    private String respiratorType;

    @Column(name = "respirator_size", nullable = false, length = 32)
    private String respiratorSize;

    @Column(name = "filter1_model", length = 255)
    private String filter1Model;

    @Column(name = "filter1_ca", length = 64)
    private String filter1Ca;

    @Column(name = "filter1_indicated_date")
    private LocalDate filter1IndicatedDate;

    @Column(name = "filter2_model", length = 255)
    private String filter2Model;

    @Column(name = "filter2_ca", length = 64)
    private String filter2Ca;

    @Column(name = "filter2_indicated_date")
    private LocalDate filter2IndicatedDate;

    @Column(name = "pump_count", nullable = false)
    private Integer pumpCount;

    @Column(name = "vision_correction", nullable = false, length = 64)
    private String visionCorrection;

    @Column(name = "positive_pressure_test", nullable = false, length = 32)
    private String positivePressureTest;

    @Column(name = "negative_pressure_test", nullable = false, length = 32)
    private String negativePressureTest;

    @Column(name = "fit_test_result", nullable = false, length = 32)
    private String fitTestResult;

    @Column(name = "exercise1_normal_breathing", nullable = false)
    private boolean exercise1NormalBreathing;

    @Column(name = "exercise2_deep_breathing", nullable = false)
    private boolean exercise2DeepBreathing;

    @Column(name = "exercise3_head_side_to_side", nullable = false)
    private boolean exercise3HeadSideToSide;

    @Column(name = "exercise4_head_up_down", nullable = false)
    private boolean exercise4HeadUpDown;

    @Column(name = "exercise5_read_text", nullable = false)
    private boolean exercise5ReadText;

    @Column(name = "exercise6_walk_in_place", nullable = false)
    private boolean exercise6WalkInPlace;

    @Column(name = "exercise7_normal_breathing_again", nullable = false)
    private boolean exercise7NormalBreathingAgain;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    @Column(name = "risk_agents", columnDefinition = "TEXT")
    private String riskAgents;

    @Column(name = "usage_hours_per_day")
    private Integer usageHoursPerDay;

    @Column(name = "usage_days_per_week")
    private Integer usageDaysPerWeek;

    @Column(name = "physical_effort_over_17kg", nullable = false)
    private boolean physicalEffortOver17kg;

    @Column(name = "respirator_acceptance", nullable = false, length = 64)
    private String respiratorAcceptance;

    @Column(name = "test_operator_name", length = 255)
    private String testOperatorName;

    @Column(name = "test_operator_registration", length = 128)
    private String testOperatorRegistration;

    @Column(name = "employee_signature", length = 255)
    private String employeeSignature;

    @Column(name = "adaptation_approved")
    private Boolean adaptationApproved;

    @Column(name = "adaptation_date")
    private LocalDate adaptationDate;

    @Column(name = "adaptation_signature", length = 255)
    private String adaptationSignature;

    @Column(name = "medical_facial_deformities", nullable = false)
    private boolean medicalFacialDeformities;

    @Column(name = "medical_pulmonary_diseases", nullable = false)
    private boolean medicalPulmonaryDiseases;

    @Column(name = "medical_cardiovascular_diseases", nullable = false)
    private boolean medicalCardiovascularDiseases;

    @Column(name = "medical_neurological_diseases", nullable = false)
    private boolean medicalNeurologicalDiseases;

    @Column(name = "medical_psychiatric_conditions", nullable = false)
    private boolean medicalPsychiatricConditions;

    @Column(name = "medical_other_conditions", nullable = false)
    private boolean medicalOtherConditions;

    @Column(name = "medical_other_description", columnDefinition = "TEXT")
    private String medicalOtherDescription;

    @Column(name = "spirometry_performed", nullable = false)
    private boolean spirometryPerformed;

    @Column(name = "spirometry_date")
    private LocalDate spirometryDate;

    @Column(name = "spirometry_result", length = 32)
    private String spirometryResult;

    @Column(name = "spirometry_description", columnDefinition = "TEXT")
    private String spirometryDescription;

    @Column(name = "medical_evaluation_result", nullable = false)
    private Integer medicalEvaluationResult;

    @Column(name = "medical_restriction_type", length = 255)
    private String medicalRestrictionType;

    @Column(name = "next_test_date")
    private LocalDate nextTestDate;

    @Column(name = "next_spirometry_date")
    private LocalDate nextSpirometryDate;

    @Column(name = "medical_evaluation_city", length = 255)
    private String medicalEvaluationCity;

    @Column(name = "medical_evaluation_date")
    private LocalDate medicalEvaluationDate;

    @Column(name = "medical_signature", length = 255)
    private String medicalSignature;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    protected RespiratorFitTestEntity() {
    }

    public Long getId() { return id; }
    public ExamEntity getExam() { return exam; }
    public void setExam(ExamEntity exam) { this.exam = exam; }
    public String getEmployeeR3() { return employeeR3; }
    public void setEmployeeR3(String employeeR3) { this.employeeR3 = employeeR3; }
    public String getExtension() { return extension; }
    public void setExtension(String extension) { this.extension = extension; }
    public String getSectorSignal() { return sectorSignal; }
    public void setSectorSignal(String sectorSignal) { this.sectorSignal = sectorSignal; }
    public String getJobFunction() { return jobFunction; }
    public void setJobFunction(String jobFunction) { this.jobFunction = jobFunction; }
    public String getSensitiveTestType() { return sensitiveTestType; }
    public void setSensitiveTestType(String sensitiveTestType) { this.sensitiveTestType = sensitiveTestType; }
    public String getSensitiveTestOther() { return sensitiveTestOther; }
    public void setSensitiveTestOther(String sensitiveTestOther) { this.sensitiveTestOther = sensitiveTestOther; }
    public boolean isRespiratorEvaluatedWithoutValve() { return respiratorEvaluatedWithoutValve; }
    public void setRespiratorEvaluatedWithoutValve(boolean respiratorEvaluatedWithoutValve) { this.respiratorEvaluatedWithoutValve = respiratorEvaluatedWithoutValve; }
    public String getRespiratorModel() { return respiratorModel; }
    public void setRespiratorModel(String respiratorModel) { this.respiratorModel = respiratorModel; }
    public String getRespiratorCa() { return respiratorCa; }
    public void setRespiratorCa(String respiratorCa) { this.respiratorCa = respiratorCa; }
    public String getRespiratorType() { return respiratorType; }
    public void setRespiratorType(String respiratorType) { this.respiratorType = respiratorType; }
    public String getRespiratorSize() { return respiratorSize; }
    public void setRespiratorSize(String respiratorSize) { this.respiratorSize = respiratorSize; }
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
    public String getVisionCorrection() { return visionCorrection; }
    public void setVisionCorrection(String visionCorrection) { this.visionCorrection = visionCorrection; }
    public String getPositivePressureTest() { return positivePressureTest; }
    public void setPositivePressureTest(String positivePressureTest) { this.positivePressureTest = positivePressureTest; }
    public String getNegativePressureTest() { return negativePressureTest; }
    public void setNegativePressureTest(String negativePressureTest) { this.negativePressureTest = negativePressureTest; }
    public String getFitTestResult() { return fitTestResult; }
    public void setFitTestResult(String fitTestResult) { this.fitTestResult = fitTestResult; }
    public boolean isExercise1NormalBreathing() { return exercise1NormalBreathing; }
    public void setExercise1NormalBreathing(boolean exercise1NormalBreathing) { this.exercise1NormalBreathing = exercise1NormalBreathing; }
    public boolean isExercise2DeepBreathing() { return exercise2DeepBreathing; }
    public void setExercise2DeepBreathing(boolean exercise2DeepBreathing) { this.exercise2DeepBreathing = exercise2DeepBreathing; }
    public boolean isExercise3HeadSideToSide() { return exercise3HeadSideToSide; }
    public void setExercise3HeadSideToSide(boolean exercise3HeadSideToSide) { this.exercise3HeadSideToSide = exercise3HeadSideToSide; }
    public boolean isExercise4HeadUpDown() { return exercise4HeadUpDown; }
    public void setExercise4HeadUpDown(boolean exercise4HeadUpDown) { this.exercise4HeadUpDown = exercise4HeadUpDown; }
    public boolean isExercise5ReadText() { return exercise5ReadText; }
    public void setExercise5ReadText(boolean exercise5ReadText) { this.exercise5ReadText = exercise5ReadText; }
    public boolean isExercise6WalkInPlace() { return exercise6WalkInPlace; }
    public void setExercise6WalkInPlace(boolean exercise6WalkInPlace) { this.exercise6WalkInPlace = exercise6WalkInPlace; }
    public boolean isExercise7NormalBreathingAgain() { return exercise7NormalBreathingAgain; }
    public void setExercise7NormalBreathingAgain(boolean exercise7NormalBreathingAgain) { this.exercise7NormalBreathingAgain = exercise7NormalBreathingAgain; }
    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
    public String getRiskAgents() { return riskAgents; }
    public void setRiskAgents(String riskAgents) { this.riskAgents = riskAgents; }
    public Integer getUsageHoursPerDay() { return usageHoursPerDay; }
    public void setUsageHoursPerDay(Integer usageHoursPerDay) { this.usageHoursPerDay = usageHoursPerDay; }
    public Integer getUsageDaysPerWeek() { return usageDaysPerWeek; }
    public void setUsageDaysPerWeek(Integer usageDaysPerWeek) { this.usageDaysPerWeek = usageDaysPerWeek; }
    public boolean isPhysicalEffortOver17kg() { return physicalEffortOver17kg; }
    public void setPhysicalEffortOver17kg(boolean physicalEffortOver17kg) { this.physicalEffortOver17kg = physicalEffortOver17kg; }
    public String getRespiratorAcceptance() { return respiratorAcceptance; }
    public void setRespiratorAcceptance(String respiratorAcceptance) { this.respiratorAcceptance = respiratorAcceptance; }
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
    public boolean isMedicalFacialDeformities() { return medicalFacialDeformities; }
    public void setMedicalFacialDeformities(boolean medicalFacialDeformities) { this.medicalFacialDeformities = medicalFacialDeformities; }
    public boolean isMedicalPulmonaryDiseases() { return medicalPulmonaryDiseases; }
    public void setMedicalPulmonaryDiseases(boolean medicalPulmonaryDiseases) { this.medicalPulmonaryDiseases = medicalPulmonaryDiseases; }
    public boolean isMedicalCardiovascularDiseases() { return medicalCardiovascularDiseases; }
    public void setMedicalCardiovascularDiseases(boolean medicalCardiovascularDiseases) { this.medicalCardiovascularDiseases = medicalCardiovascularDiseases; }
    public boolean isMedicalNeurologicalDiseases() { return medicalNeurologicalDiseases; }
    public void setMedicalNeurologicalDiseases(boolean medicalNeurologicalDiseases) { this.medicalNeurologicalDiseases = medicalNeurologicalDiseases; }
    public boolean isMedicalPsychiatricConditions() { return medicalPsychiatricConditions; }
    public void setMedicalPsychiatricConditions(boolean medicalPsychiatricConditions) { this.medicalPsychiatricConditions = medicalPsychiatricConditions; }
    public boolean isMedicalOtherConditions() { return medicalOtherConditions; }
    public void setMedicalOtherConditions(boolean medicalOtherConditions) { this.medicalOtherConditions = medicalOtherConditions; }
    public String getMedicalOtherDescription() { return medicalOtherDescription; }
    public void setMedicalOtherDescription(String medicalOtherDescription) { this.medicalOtherDescription = medicalOtherDescription; }
    public boolean isSpirometryPerformed() { return spirometryPerformed; }
    public void setSpirometryPerformed(boolean spirometryPerformed) { this.spirometryPerformed = spirometryPerformed; }
    public LocalDate getSpirometryDate() { return spirometryDate; }
    public void setSpirometryDate(LocalDate spirometryDate) { this.spirometryDate = spirometryDate; }
    public String getSpirometryResult() { return spirometryResult; }
    public void setSpirometryResult(String spirometryResult) { this.spirometryResult = spirometryResult; }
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
