package br.com.occupational.exams.examination.common.service;

import br.com.occupational.exams.examination.common.Examination;
import br.com.occupational.exams.examination.common.ExaminationEmployeeSnapshot;
import br.com.occupational.exams.examination.common.ExaminationTechnicianSnapshot;
import br.com.occupational.exams.examination.common.ExaminationCompanySnapshot;
import br.com.occupational.exams.examination.common.dto.EmployeeSnapshotDTO;
import br.com.occupational.exams.examination.common.dto.TechnicianSnapshotDTO;
import br.com.occupational.exams.examination.common.dto.CompanySnapshotDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class ExaminationSnapshotService {

    private final ExaminationEmployeeSnapshotRepository employeeSnapshotRepository;
    private final ExaminationTechnicianSnapshotRepository technicianSnapshotRepository;
    private final ExaminationCompanySnapshotRepository companySnapshotRepository;

    public ExaminationSnapshotService(ExaminationEmployeeSnapshotRepository employeeSnapshotRepository,
                                      ExaminationTechnicianSnapshotRepository technicianSnapshotRepository,
                                      ExaminationCompanySnapshotRepository companySnapshotRepository) {
        this.employeeSnapshotRepository = employeeSnapshotRepository;
        this.technicianSnapshotRepository = technicianSnapshotRepository;
        this.companySnapshotRepository = companySnapshotRepository;
    }

    public void createSnapshots(Examination examination) {
        // In a real implementation, these would fetch actual data from Employee/Company/Technician entities
        // For now, we create placeholder snapshots that will be populated when the specific exam data is created
        ExaminationEmployeeSnapshot employeeSnapshot = new ExaminationEmployeeSnapshot();
        employeeSnapshot.setExamination(examination);
        employeeSnapshot.setFullName(""); // Will be populated from specific exam
        employeeSnapshot.setCpf("");
        employeeSnapshot.setRegistration("");
        employeeSnapshot.setCompanyName("");
        employeeSnapshotRepository.save(employeeSnapshot);

        ExaminationTechnicianSnapshot technicianSnapshot = new ExaminationTechnicianSnapshot();
        technicianSnapshot.setExamination(examination);
        technicianSnapshot.setName("");
        technicianSnapshot.setCoren("");
        technicianSnapshotRepository.save(technicianSnapshot);

        ExaminationCompanySnapshot companySnapshot = new ExaminationCompanySnapshot();
        companySnapshot.setExamination(examination);
        companySnapshot.setName("");
        companySnapshotRepository.save(companySnapshot);
    }

    public EmployeeSnapshotDTO getEmployeeSnapshot(UUID examinationId) {
        return employeeSnapshotRepository.findByExaminationId(examinationId)
                .map(this::toEmployeeSnapshotDTO)
                .orElse(null);
    }

    public TechnicianSnapshotDTO getTechnicianSnapshot(UUID examinationId) {
        return technicianSnapshotRepository.findByExaminationId(examinationId)
                .map(this::toTechnicianSnapshotDTO)
                .orElse(null);
    }

    public CompanySnapshotDTO getCompanySnapshot(UUID examinationId) {
        return companySnapshotRepository.findByExaminationId(examinationId)
                .map(this::toCompanySnapshotDTO)
                .orElse(null);
    }

    public void updateEmployeeSnapshot(UUID examinationId, EmployeeSnapshotDTO dto) {
        employeeSnapshotRepository.findByExaminationId(examinationId)
                .ifPresent(snapshot -> {
                    snapshot.setFullName(dto.fullName());
                    snapshot.setCpf(dto.cpf());
                    snapshot.setRegistration(dto.registration());
                    snapshot.setCompanyName(dto.companyName());
                    snapshot.setArea(dto.area());
                    snapshot.setSector(dto.sector());
                    snapshot.setPosition(dto.position());
                    snapshot.setBirthDate(dto.birthDate());
                    snapshot.setPhone(dto.phone());
                    snapshot.setEmail(dto.email());
                    employeeSnapshotRepository.save(snapshot);
                });
    }

    public void updateTechnicianSnapshot(UUID examinationId, TechnicianSnapshotDTO dto) {
        technicianSnapshotRepository.findByExaminationId(examinationId)
                .ifPresent(snapshot -> {
                    snapshot.setName(dto.name());
                    snapshot.setCoren(dto.coren());
                    technicianSnapshotRepository.save(snapshot);
                });
    }

    public void updateCompanySnapshot(UUID examinationId, CompanySnapshotDTO dto) {
        companySnapshotRepository.findByExaminationId(examinationId)
                .ifPresent(snapshot -> {
                    snapshot.setName(dto.name());
                    companySnapshotRepository.save(snapshot);
                });
    }

    private EmployeeSnapshotDTO toEmployeeSnapshotDTO(ExaminationEmployeeSnapshot snapshot) {
        return new EmployeeSnapshotDTO(
                snapshot.getFullName(),
                snapshot.getCpf(),
                snapshot.getRegistration(),
                snapshot.getCompanyName(),
                snapshot.getArea(),
                snapshot.getSector(),
                snapshot.getPosition(),
                snapshot.getBirthDate(),
                snapshot.getPhone(),
                snapshot.getEmail()
        );
    }

    private TechnicianSnapshotDTO toTechnicianSnapshotDTO(ExaminationTechnicianSnapshot snapshot) {
        return new TechnicianSnapshotDTO(
                snapshot.getName(),
                snapshot.getCoren()
        );
    }

    private CompanySnapshotDTO toCompanySnapshotDTO(ExaminationCompanySnapshot snapshot) {
        return new CompanySnapshotDTO(
                snapshot.getName()
        );
    }
}