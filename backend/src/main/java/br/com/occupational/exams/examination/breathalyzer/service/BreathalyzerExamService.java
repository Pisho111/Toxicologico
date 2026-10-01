package br.com.occupational.exams.examination.breathalyzer.service;

import br.com.occupational.exams.examination.common.Examination;
import br.com.occupational.exams.examination.common.ExaminationStatus;
import br.com.occupational.exams.examination.common.ExaminationType;
import br.com.occupational.exams.examination.common.service.ExaminationService;
import br.com.occupational.exams.examination.common.service.ExaminationSnapshotService;
import br.com.occupational.exams.examination.common.dto.EmployeeSnapshotDTO;
import br.com.occupational.exams.examination.common.dto.TechnicianSnapshotDTO;
import br.com.occupational.exams.examination.common.dto.CompanySnapshotDTO;
import br.com.occupational.exams.examination.breathalyzer.BreathalyzerExam;
import br.com.occupational.exams.examination.breathalyzer.BreathalyzerExamData;
import br.com.occupational.exams.examination.breathalyzer.BreathalyzerConsent;
import br.com.occupational.exams.examination.breathalyzer.BreathalyzerExamRepository;
import br.com.occupational.exams.examination.breathalyzer.dto.BreathalyzerExamDataDTO;
import br.com.occupational.exams.examination.breathalyzer.dto.BreathalyzerExamCreateDTO;
import br.com.occupational.exams.examination.breathalyzer.dto.BreathalyzerExamUpdateDTO;
import br.com.occupational.exams.examination.breathalyzer.dto.BreathalyzerConsentDTO;
import br.com.occupational.exams.examination.breathalyzer.dto.BreathalyzerConsentCreateDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class BreathalyzerExamService {

    private final ExaminationService examinationService;
    private final BreathalyzerExamRepository breathalyzerExamRepository;
    private final ExaminationSnapshotService snapshotService;

    public BreathalyzerExamService(ExaminationService examinationService,
                                   BreathalyzerExamRepository breathalyzerExamRepository,
                                   ExaminationSnapshotService snapshotService) {
        this.examinationService = examinationService;
        this.breathalyzerExamRepository = breathalyzerExamRepository;
        this.snapshotService = snapshotService;
    }

    public Optional<BreathalyzerExam> findById(UUID id) {
        return breathalyzerExamRepository.findById(id);
    }

    @Transactional
    public BreathalyzerExam create(BreathalyzerExamCreateDTO dto) {
        // Create base examination manually since Examination is abstract
        Examination baseExam = new Examination() {};
        baseExam.setEmployeeId(dto.employeeId());
        baseExam.setCompanyId(dto.companyId());
        baseExam.setTechnicianId(dto.technicianId());
        baseExam.setType(ExaminationType.BREATHALYZER);
        baseExam.setMotive(dto.motive());
        baseExam.setExaminationDate(dto.testDate());
        baseExam.setExaminationTime(dto.testTime());
        baseExam.setResult(dto.finalResult());
        baseExam.setObservations(dto.occurrences() != null ? dto.occurrences() : "");
        baseExam.setStatus(ExaminationStatus.DRAFT);
        
        // Save the base exam using the repository through examinationService
        baseExam = examinationService.save(baseExam);
        
        // Create snapshots
        snapshotService.createSnapshots(baseExam);
        
        BreathalyzerExam breathalyzerExam = new BreathalyzerExam();
        breathalyzerExam.setId(baseExam.getId());
        
        BreathalyzerExamData data = new BreathalyzerExamData();
        data.setId(baseExam.getId());
        data.setExamination(breathalyzerExam);
        data.setExaminerName(dto.examinerName());
        data.setExaminerCoren(dto.examinerCoren());
        data.setTestDate(dto.testDate());
        data.setTestTime(dto.testTime());
        data.setDeviceNumber(dto.deviceNumber());
        data.setDetectedValue(dto.detectedValue());
        data.setTestNumber(dto.testNumber());
        data.setOccurrences(dto.occurrences());
        data.setFinalResult(dto.finalResult());
        data.setExaminerSignature(dto.examinerSignature());
        data.setSignatureDate(dto.signatureDate());
        
        breathalyzerExam.setData(data);
        
        if (dto.consentText() != null && !dto.consentText().isBlank()) {
            BreathalyzerConsent consent = new BreathalyzerConsent();
            consent.setExamination(breathalyzerExam);
            consent.setEmployeeFullName(dto.employeeFullName());
            consent.setEmployeeBirthDate(dto.employeeBirthDate());
            consent.setEmployeeCompany(dto.employeeCompany());
            consent.setEmployeeRegistration(dto.employeeRegistration());
            consent.setEmployeeContact(dto.employeeContact());
            consent.setConsentText(dto.consentText());
            consent.setEmployeeSignature(dto.employeeSignature());
            consent.setSignatureDate(dto.signatureDate());
            breathalyzerExam.setConsent(consent);
        }
        
        updateSnapshots(breathalyzerExam);
        
        return breathalyzerExamRepository.save(breathalyzerExam);
    }

    @Transactional
    public BreathalyzerExam update(UUID id, BreathalyzerExamUpdateDTO dto) {
        BreathalyzerExam exam = breathalyzerExamRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exame etilômetro não encontrado: " + id));
        
        Examination baseExam = exam;
        if (baseExam.getStatus() == ExaminationStatus.FINALIZED) {
            throw new IllegalStateException("Não é possível editar um exame finalizado");
        }
        
        BreathalyzerExamData data = exam.getData();
        data.setExaminerName(dto.examinerName());
        data.setExaminerCoren(dto.examinerCoren());
        data.setTestDate(dto.testDate());
        data.setTestTime(dto.testTime());
        data.setDeviceNumber(dto.deviceNumber());
        data.setDetectedValue(dto.detectedValue());
        data.setTestNumber(dto.testNumber());
        data.setOccurrences(dto.occurrences());
        data.setFinalResult(dto.finalResult());
        data.setExaminerSignature(dto.examinerSignature());
        data.setSignatureDate(dto.signatureDate());
        
        baseExam.setResult(dto.finalResult());
        
        updateSnapshots(exam);
        
        return breathalyzerExamRepository.save(exam);
    }

    @Transactional
    public BreathalyzerConsent createConsent(UUID examinationId, BreathalyzerConsentCreateDTO dto) {
        BreathalyzerExam exam = breathalyzerExamRepository.findById(examinationId)
                .orElseThrow(() -> new IllegalArgumentException("Exame não encontrado: " + examinationId));
        
        BreathalyzerConsent consent = new BreathalyzerConsent();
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
        breathalyzerExamRepository.save(exam);
        
        return consent;
    }

    public BreathalyzerExamDataDTO toDataDTO(BreathalyzerExam exam) {
        BreathalyzerExamData data = exam.getData();
        return new BreathalyzerExamDataDTO(
                data.getId(),
                data.getExaminerName(),
                data.getExaminerCoren(),
                data.getTestDate(),
                data.getTestTime(),
                data.getDeviceNumber(),
                data.getDetectedValue(),
                data.getTestNumber(),
                data.getOccurrences(),
                data.getFinalResult(),
                data.getExaminerSignature(),
                data.getSignatureDate()
        );
    }

    public BreathalyzerConsentDTO toConsentDTO(BreathalyzerConsent consent) {
        return new BreathalyzerConsentDTO(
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

    private void updateSnapshots(BreathalyzerExam exam) {
        Examination baseExam = exam;
        BreathalyzerExamData data = exam.getData();
        
        EmployeeSnapshotDTO employeeSnapshot = new EmployeeSnapshotDTO(
                data.getExaminerName(), "", "", "", "", "", "", null, "", ""
        );
        snapshotService.updateEmployeeSnapshot(baseExam.getId(), employeeSnapshot);
        
        TechnicianSnapshotDTO technicianSnapshot = new TechnicianSnapshotDTO(
                data.getExaminerName(),
                data.getExaminerCoren()
        );
        snapshotService.updateTechnicianSnapshot(baseExam.getId(), technicianSnapshot);
        
        CompanySnapshotDTO companySnapshot = new CompanySnapshotDTO("");
        snapshotService.updateCompanySnapshot(baseExam.getId(), companySnapshot);
    }
}