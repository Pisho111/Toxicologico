package br.com.occupational.exams.examination.toxicological.service;

import br.com.occupational.exams.examination.common.Examination;
import br.com.occupational.exams.examination.common.ExaminationStatus;
import br.com.occupational.exams.examination.common.ExaminationType;
import br.com.occupational.exams.examination.common.service.ExaminationService;
import br.com.occupational.exams.examination.common.service.ExaminationSnapshotService;
import br.com.occupational.exams.examination.common.dto.EmployeeSnapshotDTO;
import br.com.occupational.exams.examination.common.dto.TechnicianSnapshotDTO;
import br.com.occupational.exams.examination.common.dto.CompanySnapshotDTO;
import br.com.occupational.exams.examination.toxicological.ToxicologicalExam;
import br.com.occupational.exams.examination.toxicological.ToxicologicalExamData;
import br.com.occupational.exams.examination.toxicological.ToxicologicalConsent;
import br.com.occupational.exams.examination.toxicological.ToxicologicalTestResult;
import br.com.occupational.exams.examination.toxicological.ToxicologicalExamRepository;
import br.com.occupational.exams.examination.toxicological.dto.ToxicologicalExamDataDTO;
import br.com.occupational.exams.examination.toxicological.dto.ToxicologicalExamCreateDTO;
import br.com.occupational.exams.examination.toxicological.dto.ToxicologicalExamUpdateDTO;
import br.com.occupational.exams.examination.toxicological.dto.ToxicologicalConsentDTO;
import br.com.occupational.exams.examination.toxicological.dto.ToxicologicalConsentCreateDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class ToxicologicalExamService {

    private final ExaminationService examinationService;
    private final ToxicologicalExamRepository toxicologicalExamRepository;
    private final ExaminationSnapshotService snapshotService;

    public ToxicologicalExamService(ExaminationService examinationService,
                                    ToxicologicalExamRepository toxicologicalExamRepository,
                                    ExaminationSnapshotService snapshotService) {
        this.examinationService = examinationService;
        this.toxicologicalExamRepository = toxicologicalExamRepository;
        this.snapshotService = snapshotService;
    }

    public Optional<ToxicologicalExam> findById(UUID id) {
        return toxicologicalExamRepository.findById(id);
    }

    @Transactional
    public ToxicologicalExam create(ToxicologicalExamCreateDTO dto) {
        // Create base examination manually since Examination is abstract
        Examination baseExam = new Examination() {};
        baseExam.setEmployeeId(dto.employeeId());
        baseExam.setCompanyId(dto.companyId());
        baseExam.setTechnicianId(dto.technicianId());
        baseExam.setType(ExaminationType.TOXICOLOGICAL_URINE);
        baseExam.setMotive(dto.motive());
        baseExam.setExaminationDate(dto.collectionDate());
        baseExam.setExaminationTime(dto.collectionTime());
        baseExam.setResult(dto.finalResult());
        baseExam.setObservations(dto.medications() != null ? dto.medications() : "");
        baseExam.setStatus(ExaminationStatus.DRAFT);
        
        // Save the base exam using the repository through examinationService
        baseExam = examinationService.save(baseExam);
        
        // Create snapshots
        snapshotService.createSnapshots(baseExam);
        
        // Create toxicological exam data
        ToxicologicalExam toxicologicalExam = new ToxicologicalExam();
        toxicologicalExam.setId(baseExam.getId());
        
        ToxicologicalExamData data = new ToxicologicalExamData();
        data.setId(baseExam.getId());
        data.setExamination(toxicologicalExam);
        data.setCollectorName(dto.collectorName());
        data.setCollectorCoren(dto.collectorCoren());
        data.setCollectionDate(dto.collectionDate());
        data.setCollectionTime(dto.collectionTime());
        data.setUrineTemperature(dto.urineTemperature());
        data.setMedications(dto.medications());
        data.setTestResult(dto.testResult());
        data.setPositiveSubstances(dto.positiveSubstances());
        data.setFinalResult(dto.finalResult());
        data.setExaminerSignature(dto.examinerSignature());
        data.setSignatureDate(dto.signatureDate());
        
        toxicologicalExam.setData(data);
        
        // Create consent if provided
        if (dto.consentText() != null && !dto.consentText().isBlank()) {
            ToxicologicalConsent consent = new ToxicologicalConsent();
            consent.setExamination(toxicologicalExam);
            consent.setEmployeeFullName(dto.employeeFullName());
            consent.setEmployeeBirthDate(dto.employeeBirthDate());
            consent.setEmployeeCompany(dto.employeeCompany());
            consent.setEmployeeRegistration(dto.employeeRegistration());
            consent.setEmployeeContact(dto.employeeContact());
            consent.setConsentText(dto.consentText());
            consent.setEmployeeSignature(dto.employeeSignature());
            consent.setSignatureDate(dto.signatureDate());
            toxicologicalExam.setConsent(consent);
        }
        
        // Update snapshots with real data
        updateSnapshots(toxicologicalExam);
        
        return toxicologicalExamRepository.save(toxicologicalExam);
    }

    @Transactional
    public ToxicologicalExam update(UUID id, ToxicologicalExamUpdateDTO dto) {
        ToxicologicalExam exam = toxicologicalExamRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exame toxicológico não encontrado: " + id));
        
        Examination baseExam = exam;
        if (baseExam.getStatus() == ExaminationStatus.FINALIZED) {
            throw new IllegalStateException("Não é possível editar um exame finalizado");
        }
        
        ToxicologicalExamData data = exam.getData();
        data.setCollectorName(dto.collectorName());
        data.setCollectorCoren(dto.collectorCoren());
        data.setCollectionDate(dto.collectionDate());
        data.setCollectionTime(dto.collectionTime());
        data.setUrineTemperature(dto.urineTemperature());
        data.setMedications(dto.medications());
        data.setTestResult(dto.testResult());
        data.setPositiveSubstances(dto.positiveSubstances());
        data.setFinalResult(dto.finalResult());
        data.setExaminerSignature(dto.examinerSignature());
        data.setSignatureDate(dto.signatureDate());
        
        baseExam.setResult(dto.finalResult());
        
        updateSnapshots(exam);
        
        return toxicologicalExamRepository.save(exam);
    }

    @Transactional
    public ToxicologicalConsent createConsent(UUID examinationId, ToxicologicalConsentCreateDTO dto) {
        ToxicologicalExam exam = toxicologicalExamRepository.findById(examinationId)
                .orElseThrow(() -> new IllegalArgumentException("Exame não encontrado: " + examinationId));
        
        ToxicologicalConsent consent = new ToxicologicalConsent();
        consent.setExamination(exam);
        consent.setEmployeeFullName(dto.employeeFullName());
        consent.setEmployeeBirthDate(dto.employeeBirthDate());
        consent.setEmployeeCompany(dto.employeeCompany());
        consent.setEmployeeRegistration(dto.employeeRegistration());
        consent.setEmployeeContact(dto.employeeContact());
        consent.setConsentText(dto.consentText());
        consent.setEmployeeSignature(dto.employeeSignature());
        consent.setSignatureDate(dto.signatureDate());
        
        exam.setConsent(consent);
        toxicologicalExamRepository.save(exam);
        
        return consent;
    }

    public ToxicologicalExamDataDTO toDataDTO(ToxicologicalExam exam) {
        ToxicologicalExamData data = exam.getData();
        return new ToxicologicalExamDataDTO(
                data.getId(),
                data.getCollectorName(),
                data.getCollectorCoren(),
                data.getCollectionDate(),
                data.getCollectionTime(),
                data.getUrineTemperature(),
                data.getMedications(),
                data.getTestResult(),
                data.getPositiveSubstances(),
                data.getFinalResult(),
                data.getExaminerSignature(),
                data.getSignatureDate()
        );
    }

    public ToxicologicalConsentDTO toConsentDTO(ToxicologicalConsent consent) {
        return new ToxicologicalConsentDTO(
                consent.getId(),
                consent.getEmployeeFullName(),
                consent.getEmployeeBirthDate(),
                consent.getEmployeeCompany(),
                consent.getEmployeeRegistration(),
                consent.getEmployeeContact(),
                consent.getConsentText(),
                consent.getEmployeeSignature(),
                consent.getSignatureDate()
        );
    }

    private void updateSnapshots(ToxicologicalExam exam) {
        Examination baseExam = exam;
        ToxicologicalExamData data = exam.getData();
        
        EmployeeSnapshotDTO employeeSnapshot = new EmployeeSnapshotDTO(
                data.getCollectorName(), // This should come from employee data
                "", // CPF
                "", // Registration
                "", // Company name
                "", // Area
                "", // Sector
                "", // Position
                null, // Birth date
                "", // Phone
                ""  // Email
        );
        snapshotService.updateEmployeeSnapshot(baseExam.getId(), employeeSnapshot);
        
        TechnicianSnapshotDTO technicianSnapshot = new TechnicianSnapshotDTO(
                data.getCollectorName(),
                data.getCollectorCoren()
        );
        snapshotService.updateTechnicianSnapshot(baseExam.getId(), technicianSnapshot);
        
        CompanySnapshotDTO companySnapshot = new CompanySnapshotDTO(
                "" // Company name from employee data
        );
        snapshotService.updateCompanySnapshot(baseExam.getId(), companySnapshot);
    }
}