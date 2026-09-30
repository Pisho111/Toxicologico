package br.com.occupational.exams.examination.common.service;

import br.com.occupational.exams.examination.common.Examination;
import br.com.occupational.exams.examination.common.ExaminationMotive;
import br.com.occupational.exams.examination.common.ExaminationRepository;
import br.com.occupational.exams.examination.common.ExaminationResult;
import br.com.occupational.exams.examination.common.ExaminationStatus;
import br.com.occupational.exams.examination.common.ExaminationType;
import br.com.occupational.exams.examination.common.dto.ExaminationDetailDTO;
import br.com.occupational.exams.examination.common.dto.ExaminationListItemDTO;
import br.com.occupational.exams.examination.common.dto.ExaminationCreateDTO;
import br.com.occupational.exams.examination.common.dto.ExaminationUpdateDTO;
import br.com.occupational.exams.examination.common.dto.ExaminationFinalizeDTO;
import br.com.occupational.exams.examination.common.dto.EmployeeSnapshotDTO;
import br.com.occupational.exams.examination.common.dto.TechnicianSnapshotDTO;
import br.com.occupational.exams.examination.common.dto.CompanySnapshotDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ExaminationService {

    private final ExaminationRepository examinationRepository;
    private final ExaminationSnapshotService snapshotService;

    public ExaminationService(ExaminationRepository examinationRepository,
                              ExaminationSnapshotService snapshotService) {
        this.examinationRepository = examinationRepository;
        this.snapshotService = snapshotService;
    }

    public List<ExaminationListItemDTO> findAll() {
        return examinationRepository.findAll().stream()
                .map(this::toListItemDTO)
                .collect(Collectors.toList());
    }

    public Page<ExaminationListItemDTO> findWithFilters(UUID employeeId, UUID companyId, UUID technicianId,
                                                         ExaminationType type, ExaminationStatus status,
                                                         ExaminationMotive motive, ExaminationResult result,
                                                         LocalDate startDate, LocalDate endDate,
                                                         Pageable pageable) {
        List<Examination> examinations = examinationRepository.findWithFilters(
                employeeId, companyId, technicianId, type, status, motive, result, startDate, endDate);
        
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), examinations.size());
        List<ExaminationListItemDTO> content = examinations.subList(start, end).stream()
                .map(this::toListItemDTO)
                .collect(Collectors.toList());
        
        return new PageImpl<>(content, pageable, examinations.size());
    }

    public Optional<ExaminationDetailDTO> findDetailById(UUID id) {
        return examinationRepository.findById(id)
                .map(this::toDetailDTO);
    }

    @Transactional
    public Examination create(ExaminationCreateDTO dto) {
        Examination exam = new Examination();
        exam.setEmployeeId(dto.employeeId());
        exam.setCompanyId(dto.companyId());
        exam.setTechnicianId(dto.technicianId());
        exam.setType(dto.type());
        exam.setMotive(dto.motive());
        exam.setExaminationDate(dto.examinationDate());
        exam.setExaminationTime(dto.examinationTime());
        exam.setResult(dto.result());
        exam.setObservations(dto.observations());
        exam.setStatus(ExaminationStatus.DRAFT);
        
        Examination saved = examinationRepository.save(exam);
        
        // Create snapshots
        snapshotService.createSnapshots(saved);
        
        return saved;
    }

    @Transactional
    public Examination update(UUID id, ExaminationUpdateDTO dto) {
        Examination exam = examinationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exame não encontrado: " + id));
        
        if (exam.getStatus() == ExaminationStatus.FINALIZED) {
            throw new IllegalStateException("Não é possível editar um exame finalizado");
        }
        
        exam.setMotive(dto.motive());
        exam.setExaminationDate(dto.examinationDate());
        exam.setExaminationTime(dto.examinationTime());
        exam.setResult(dto.result());
        exam.setObservations(dto.observations());
        
        return examinationRepository.save(exam);
    }

    @Transactional
    public Examination finalize(UUID id, ExaminationFinalizeDTO dto) {
        Examination exam = examinationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exame não encontrado: " + id));
        
        if (exam.getStatus() == ExaminationStatus.FINALIZED) {
            throw new IllegalStateException("Exame já está finalizado");
        }
        
        exam.setStatus(ExaminationStatus.FINALIZED);
        exam.setFinalizedAt(LocalDateTime.now());
        exam.setFinalizedBy(dto.finalizedBy());
        
        return examinationRepository.save(exam);
    }

    @Transactional
    public void delete(UUID id) {
        Examination exam = examinationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exame não encontrado: " + id));
        
        if (exam.getStatus() == ExaminationStatus.FINALIZED) {
            throw new IllegalStateException("Não é possível excluir um exame finalizado");
        }
        
        examinationRepository.delete(exam);
    }

    private ExaminationListItemDTO toListItemDTO(Examination exam) {
        return new ExaminationListItemDTO(
                exam.getId(),
                exam.getEmployeeId(),
                "", // employeeName - would need join or separate query
                exam.getCompanyId(),
                "", // companyName
                exam.getTechnicianId(),
                "", // technicianName
                exam.getType(),
                exam.getMotive(),
                exam.getExaminationDate(),
                exam.getExaminationTime(),
                exam.getResult(),
                exam.getStatus(),
                exam.getObservations()
        );
    }

    private ExaminationDetailDTO toDetailDTO(Examination exam) {
        EmployeeSnapshotDTO employeeSnapshot = snapshotService.getEmployeeSnapshot(exam.getId());
        TechnicianSnapshotDTO technicianSnapshot = snapshotService.getTechnicianSnapshot(exam.getId());
        CompanySnapshotDTO companySnapshot = snapshotService.getCompanySnapshot(exam.getId());
        
        return new ExaminationDetailDTO(
                exam.getId(),
                exam.getEmployeeId(),
                employeeSnapshot != null ? employeeSnapshot.fullName() : "",
                exam.getCompanyId(),
                companySnapshot != null ? companySnapshot.name() : "",
                exam.getTechnicianId(),
                technicianSnapshot != null ? technicianSnapshot.name() : "",
                exam.getType(),
                exam.getMotive(),
                exam.getExaminationDate(),
                exam.getExaminationTime(),
                exam.getResult(),
                exam.getStatus(),
                exam.getObservations(),
                exam.getCreatedAt(),
                exam.getUpdatedAt(),
                exam.getFinalizedAt(),
                exam.getFinalizedBy(),
                employeeSnapshot,
                technicianSnapshot,
                companySnapshot
        );
    }
}