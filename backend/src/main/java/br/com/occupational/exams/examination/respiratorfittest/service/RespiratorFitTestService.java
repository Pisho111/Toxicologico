package br.com.occupational.exams.examination.respiratorfittest.service;

import br.com.occupational.exams.examination.common.Examination;
import br.com.occupational.exams.examination.common.ExaminationResult;
import br.com.occupational.exams.examination.common.ExaminationStatus;
import br.com.occupational.exams.examination.common.ExaminationType;
import br.com.occupational.exams.examination.common.service.ExaminationService;
import br.com.occupational.exams.examination.common.service.ExaminationSnapshotService;
import br.com.occupational.exams.examination.common.dto.EmployeeSnapshotDTO;
import br.com.occupational.exams.examination.common.dto.TechnicianSnapshotDTO;
import br.com.occupational.exams.examination.common.dto.CompanySnapshotDTO;
import br.com.occupational.exams.examination.respiratorfittest.RespiratorFitTest;
import br.com.occupational.exams.examination.respiratorfittest.RespiratorFitTestData;
import br.com.occupational.exams.examination.respiratorfittest.RespiratorFitTestRepository;
import br.com.occupational.exams.examination.respiratorfittest.RespiratorTestResult;
import br.com.occupational.exams.examination.respiratorfittest.dto.RespiratorFitTestDataDTO;
import br.com.occupational.exams.examination.respiratorfittest.dto.RespiratorFitTestCreateDTO;
import br.com.occupational.exams.examination.respiratorfittest.dto.RespiratorFitTestUpdateDTO;
import br.com.occupational.exams.examination.respiratorfittest.dto.RespiratorFitTestAdaptationDTO;
import br.com.occupational.exams.examination.respiratorfittest.dto.RespiratorFitTestMedicalEvaluationDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class RespiratorFitTestService {

    private final ExaminationService examinationService;
    private final RespiratorFitTestRepository respiratorFitTestRepository;
    private final ExaminationSnapshotService snapshotService;

    public RespiratorFitTestService(ExaminationService examinationService,
                                    RespiratorFitTestRepository respiratorFitTestRepository,
                                    ExaminationSnapshotService snapshotService) {
        this.examinationService = examinationService;
        this.respiratorFitTestRepository = respiratorFitTestRepository;
        this.snapshotService = snapshotService;
    }

    public Optional<RespiratorFitTest> findById(UUID id) {
        return respiratorFitTestRepository.findById(id);
    }

    @Transactional
        public RespiratorFitTest create(RespiratorFitTestCreateDTO dto) {
            // Create base examination manually since Examination is abstract
            Examination baseExam = new Examination() {};
            baseExam.setEmployeeId(dto.employeeId());
            baseExam.setCompanyId(dto.companyId());
            baseExam.setTechnicianId(dto.technicianId());
            baseExam.setType(ExaminationType.RESPIRATOR_FIT_TEST);
            baseExam.setMotive(dto.motive());
            baseExam.setExaminationDate(dto.testDate());
            baseExam.setExaminationTime(java.time.LocalTime.now());
            baseExam.setResult(dto.testResult() == RespiratorTestResult.SATISFACTORIO 
                    ? ExaminationResult.APTO : ExaminationResult.INAPTO);
            baseExam.setObservations(dto.comments() != null ? dto.comments() : "");
            baseExam.setStatus(ExaminationStatus.DRAFT);
        
            // Save the base exam using the repository through examinationService
            baseExam = examinationService.save(baseExam);
        
            // Create snapshots
            snapshotService.createSnapshots(baseExam);
        
            RespiratorFitTest respiratorFitTest = new RespiratorFitTest();
            respiratorFitTest.setId(baseExam.getId());
        
            RespiratorFitTestData data = new RespiratorFitTestData();
            data.setId(baseExam.getId());
            data.setExamination(respiratorFitTest);
            copyCreateDtoToData(dto, data);
        
            respiratorFitTest.setData(data);
            updateSnapshots(respiratorFitTest);
        
            return respiratorFitTestRepository.save(respiratorFitTest);
        }

    @Transactional
    public RespiratorFitTest update(UUID id, RespiratorFitTestUpdateDTO dto) {
        RespiratorFitTest exam = respiratorFitTestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ensaio de vedação não encontrado: " + id));
        
        Examination baseExam = exam;
        if (baseExam.getStatus() == ExaminationStatus.FINALIZED) {
            throw new IllegalStateException("Não é possível editar um exame finalizado");
        }
        
        RespiratorFitTestData data = exam.getData();
        copyUpdateDtoToData(dto, data);
        
        baseExam.setResult(data.getTestResult() == RespiratorTestResult.SATISFACTORIO 
                ? ExaminationResult.APTO : ExaminationResult.INAPTO);
        
        updateSnapshots(exam);
        
        return respiratorFitTestRepository.save(exam);
    }

    @Transactional
    public RespiratorFitTest updateAdaptation(UUID id, RespiratorFitTestAdaptationDTO dto) {
        RespiratorFitTest exam = respiratorFitTestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ensaio de vedação não encontrado: " + id));
        
        RespiratorFitTestData data = exam.getData();
        data.setAdaptationApproved(dto.adaptationApproved());
        data.setAdaptationDate(dto.adaptationDate());
        data.setAdaptationSignature(dto.adaptationSignature());
        
        return respiratorFitTestRepository.save(exam);
    }

    @Transactional
    public RespiratorFitTest updateMedicalEvaluation(UUID id, RespiratorFitTestMedicalEvaluationDTO dto) {
        RespiratorFitTest exam = respiratorFitTestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ensaio de vedação não encontrado: " + id));
        
        RespiratorFitTestData data = exam.getData();
        data.setMedicalFacialDeformities(dto.medicalFacialDeformities());
        data.setMedicalPulmonaryDiseases(dto.medicalPulmonaryDiseases());
        data.setMedicalCardiovascularDiseases(dto.medicalCardiovascularDiseases());
        data.setMedicalNeurologicalDiseases(dto.medicalNeurologicalDiseases());
        data.setMedicalPsychiatricConditions(dto.medicalPsychiatricConditions());
        data.setMedicalOtherConditions(dto.medicalOtherConditions());
        data.setMedicalOtherDescription(dto.medicalOtherDescription());
        data.setSpirometryPerformed(dto.spirometryPerformed());
        data.setSpirometryDate(dto.spirometryDate());
        data.setSpirometryResult(dto.spirometryResult());
        data.setSpirometryDescription(dto.spirometryDescription());
        data.setMedicalEvaluationResult(dto.medicalEvaluationResult());
        data.setMedicalRestrictionType(dto.medicalRestrictionType());
        data.setNextTestDate(dto.nextTestDate());
        data.setNextSpirometryDate(dto.nextSpirometryDate());
        data.setMedicalEvaluationCity(dto.medicalEvaluationCity());
        data.setMedicalEvaluationDate(dto.medicalEvaluationDate());
        data.setMedicalSignature(dto.medicalSignature());
        
        return respiratorFitTestRepository.save(exam);
    }

    public RespiratorFitTestDataDTO toDataDTO(RespiratorFitTest exam) {
        RespiratorFitTestData data = exam.getData();
        return new RespiratorFitTestDataDTO(
                data.getId(),
                data.getEmployeeName(),
                data.getEmployeeR3(),
                data.getTestDate(),
                data.getExtension(),
                data.getSectorSignal(),
                data.getFunction(),
                data.getSensitiveTestType(),
                data.getSensitiveTestOtherDescription(),
                data.getRespiratorEvaluatedWithoutValve(),
                data.getRespiratorModel(),
                data.getRespiratorCa(),
                data.getRespiratorType(),
                data.getRespiratorSize(),
                data.getFilter1Model(),
                data.getFilter1Ca(),
                data.getFilter1IndicatedDate(),
                data.getFilter2Model(),
                data.getFilter2Ca(),
                data.getFilter2IndicatedDate(),
                data.getPumpCount(),
                data.getVisionCorrection(),
                data.getPositivePressureTest(),
                data.getNegativePressureTest(),
                data.getTestResult(),
                data.getExercise1NormalBreathing(),
                data.getExercise2DeepBreathing(),
                data.getExercise3HeadSideToSide(),
                data.getExercise4HeadUpDown(),
                data.getExercise5ReadText(),
                data.getExercise6WalkInPlace(),
                data.getExercise7NormalBreathingAgain(),
                data.getComments(),
                data.getRiskAgents(),
                data.getUsageHoursPerDay(),
                data.getUsageDaysPerWeek(),
                data.getPhysicalEffortOver17kg(),
                data.getRespiratorAcceptance(),
                data.getTestOperatorName(),
                data.getTestOperatorRegistration(),
                data.getEmployeeSignature(),
                data.getAdaptationApproved(),
                data.getAdaptationDate(),
                data.getAdaptationSignature(),
                data.getMedicalFacialDeformities(),
                data.getMedicalPulmonaryDiseases(),
                data.getMedicalCardiovascularDiseases(),
                data.getMedicalNeurologicalDiseases(),
                data.getMedicalPsychiatricConditions(),
                data.getMedicalOtherConditions(),
                data.getMedicalOtherDescription(),
                data.getSpirometryPerformed(),
                data.getSpirometryDate(),
                data.getSpirometryResult(),
                data.getSpirometryDescription(),
                data.getMedicalEvaluationResult(),
                data.getMedicalRestrictionType(),
                data.getNextTestDate(),
                data.getNextSpirometryDate(),
                data.getMedicalEvaluationCity(),
                data.getMedicalEvaluationDate(),
                data.getMedicalSignature()
        );
    }

    private void copyCreateDtoToData(RespiratorFitTestCreateDTO dto, RespiratorFitTestData data) {
        data.setEmployeeName(dto.employeeName());
        data.setEmployeeR3(dto.employeeR3());
        data.setTestDate(dto.testDate());
        data.setExtension(dto.extension());
        data.setSectorSignal(dto.sectorSignal());
        data.setFunction(dto.function());
        data.setSensitiveTestType(dto.sensitiveTestType());
        data.setSensitiveTestOtherDescription(dto.sensitiveTestOtherDescription());
        data.setRespiratorEvaluatedWithoutValve(dto.respiratorEvaluatedWithoutValve());
        data.setRespiratorModel(dto.respiratorModel());
        data.setRespiratorCa(dto.respiratorCa());
        data.setRespiratorType(dto.respiratorType());
        data.setRespiratorSize(dto.respiratorSize());
        data.setFilter1Model(dto.filter1Model());
        data.setFilter1Ca(dto.filter1Ca());
        data.setFilter1IndicatedDate(dto.filter1IndicatedDate());
        data.setFilter2Model(dto.filter2Model());
        data.setFilter2Ca(dto.filter2Ca());
        data.setFilter2IndicatedDate(dto.filter2IndicatedDate());
        data.setPumpCount(dto.pumpCount());
        data.setVisionCorrection(dto.visionCorrection());
        data.setPositivePressureTest(dto.positivePressureTest());
        data.setNegativePressureTest(dto.negativePressureTest());
        data.setTestResult(dto.testResult());
        data.setExercise1NormalBreathing(dto.exercise1NormalBreathing());
        data.setExercise2DeepBreathing(dto.exercise2DeepBreathing());
        data.setExercise3HeadSideToSide(dto.exercise3HeadSideToSide());
        data.setExercise4HeadUpDown(dto.exercise4HeadUpDown());
        data.setExercise5ReadText(dto.exercise5ReadText());
        data.setExercise6WalkInPlace(dto.exercise6WalkInPlace());
        data.setExercise7NormalBreathingAgain(dto.exercise7NormalBreathingAgain());
        data.setComments(dto.comments());
        data.setRiskAgents(dto.riskAgents());
        data.setUsageHoursPerDay(dto.usageHoursPerDay());
        data.setUsageDaysPerWeek(dto.usageDaysPerWeek());
        data.setPhysicalEffortOver17kg(dto.physicalEffortOver17kg());
        data.setRespiratorAcceptance(dto.respiratorAcceptance());
        data.setTestOperatorName(dto.testOperatorName());
        data.setTestOperatorRegistration(dto.testOperatorRegistration());
        data.setEmployeeSignature(dto.employeeSignature());
        data.setAdaptationApproved(dto.adaptationApproved());
        data.setAdaptationDate(dto.adaptationDate());
        data.setAdaptationSignature(dto.adaptationSignature());
        data.setMedicalFacialDeformities(dto.medicalFacialDeformities());
        data.setMedicalPulmonaryDiseases(dto.medicalPulmonaryDiseases());
        data.setMedicalCardiovascularDiseases(dto.medicalCardiovascularDiseases());
        data.setMedicalNeurologicalDiseases(dto.medicalNeurologicalDiseases());
        data.setMedicalPsychiatricConditions(dto.medicalPsychiatricConditions());
        data.setMedicalOtherConditions(dto.medicalOtherConditions());
        data.setMedicalOtherDescription(dto.medicalOtherDescription());
        data.setSpirometryPerformed(dto.spirometryPerformed());
        data.setSpirometryDate(dto.spirometryDate());
        data.setSpirometryResult(dto.spirometryResult());
        data.setSpirometryDescription(dto.spirometryDescription());
        data.setMedicalEvaluationResult(dto.medicalEvaluationResult());
        data.setMedicalRestrictionType(dto.medicalRestrictionType());
        data.setNextTestDate(dto.nextTestDate());
        data.setNextSpirometryDate(dto.nextSpirometryDate());
        data.setMedicalEvaluationCity(dto.medicalEvaluationCity());
        data.setMedicalEvaluationDate(dto.medicalEvaluationDate());
        data.setMedicalSignature(dto.medicalSignature());
    }

    private void copyUpdateDtoToData(RespiratorFitTestUpdateDTO dto, RespiratorFitTestData data) {
        data.setEmployeeName(dto.employeeName());
        data.setEmployeeR3(dto.employeeR3());
        data.setTestDate(dto.testDate());
        data.setExtension(dto.extension());
        data.setSectorSignal(dto.sectorSignal());
        data.setFunction(dto.function());
        data.setSensitiveTestType(dto.sensitiveTestType());
        data.setSensitiveTestOtherDescription(dto.sensitiveTestOtherDescription());
        data.setRespiratorEvaluatedWithoutValve(dto.respiratorEvaluatedWithoutValve());
        data.setRespiratorModel(dto.respiratorModel());
        data.setRespiratorCa(dto.respiratorCa());
        data.setRespiratorType(dto.respiratorType());
        data.setRespiratorSize(dto.respiratorSize());
        data.setFilter1Model(dto.filter1Model());
        data.setFilter1Ca(dto.filter1Ca());
        data.setFilter1IndicatedDate(dto.filter1IndicatedDate());
        data.setFilter2Model(dto.filter2Model());
        data.setFilter2Ca(dto.filter2Ca());
        data.setFilter2IndicatedDate(dto.filter2IndicatedDate());
        data.setPumpCount(dto.pumpCount());
        data.setVisionCorrection(dto.visionCorrection());
        data.setPositivePressureTest(dto.positivePressureTest());
        data.setNegativePressureTest(dto.negativePressureTest());
        data.setTestResult(dto.testResult());
        data.setExercise1NormalBreathing(dto.exercise1NormalBreathing());
        data.setExercise2DeepBreathing(dto.exercise2DeepBreathing());
        data.setExercise3HeadSideToSide(dto.exercise3HeadSideToSide());
        data.setExercise4HeadUpDown(dto.exercise4HeadUpDown());
        data.setExercise5ReadText(dto.exercise5ReadText());
        data.setExercise6WalkInPlace(dto.exercise6WalkInPlace());
        data.setExercise7NormalBreathingAgain(dto.exercise7NormalBreathingAgain());
        data.setComments(dto.comments());
        data.setRiskAgents(dto.riskAgents());
        data.setUsageHoursPerDay(dto.usageHoursPerDay());
        data.setUsageDaysPerWeek(dto.usageDaysPerWeek());
        data.setPhysicalEffortOver17kg(dto.physicalEffortOver17kg());
        data.setRespiratorAcceptance(dto.respiratorAcceptance());
        data.setTestOperatorName(dto.testOperatorName());
        data.setTestOperatorRegistration(dto.testOperatorRegistration());
        data.setEmployeeSignature(dto.employeeSignature());
        data.setAdaptationApproved(dto.adaptationApproved());
        data.setAdaptationDate(dto.adaptationDate());
        data.setAdaptationSignature(dto.adaptationSignature());
        data.setMedicalFacialDeformities(dto.medicalFacialDeformities());
        data.setMedicalPulmonaryDiseases(dto.medicalPulmonaryDiseases());
        data.setMedicalCardiovascularDiseases(dto.medicalCardiovascularDiseases());
        data.setMedicalNeurologicalDiseases(dto.medicalNeurologicalDiseases());
        data.setMedicalPsychiatricConditions(dto.medicalPsychiatricConditions());
        data.setMedicalOtherConditions(dto.medicalOtherConditions());
        data.setMedicalOtherDescription(dto.medicalOtherDescription());
        data.setSpirometryPerformed(dto.spirometryPerformed());
        data.setSpirometryDate(dto.spirometryDate());
        data.setSpirometryResult(dto.spirometryResult());
        data.setSpirometryDescription(dto.spirometryDescription());
        data.setMedicalEvaluationResult(dto.medicalEvaluationResult());
        data.setMedicalRestrictionType(dto.medicalRestrictionType());
        data.setNextTestDate(dto.nextTestDate());
        data.setNextSpirometryDate(dto.nextSpirometryDate());
        data.setMedicalEvaluationCity(dto.medicalEvaluationCity());
        data.setMedicalEvaluationDate(dto.medicalEvaluationDate());
        data.setMedicalSignature(dto.medicalSignature());
    }

    private void updateSnapshots(RespiratorFitTest exam) {
        Examination baseExam = exam;
        RespiratorFitTestData data = exam.getData();
        
        EmployeeSnapshotDTO employeeSnapshot = new EmployeeSnapshotDTO(
                data.getEmployeeName(), "", "", "", "", "", "", null, "", ""
        );
        snapshotService.updateEmployeeSnapshot(baseExam.getId(), employeeSnapshot);
        
        TechnicianSnapshotDTO technicianSnapshot = new TechnicianSnapshotDTO(
                data.getTestOperatorName() != null ? data.getTestOperatorName() : "Técnico",
                ""
        );
        snapshotService.updateTechnicianSnapshot(baseExam.getId(), technicianSnapshot);
        
        CompanySnapshotDTO companySnapshot = new CompanySnapshotDTO("");
        snapshotService.updateCompanySnapshot(baseExam.getId(), companySnapshot);
    }
}
