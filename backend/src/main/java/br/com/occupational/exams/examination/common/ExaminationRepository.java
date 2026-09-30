package br.com.occupational.exams.examination.common;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExaminationRepository extends JpaRepository<Examination, UUID> {

    List<Examination> findByEmployeeId(UUID employeeId);

    List<Examination> findByCompanyId(UUID companyId);

    List<Examination> findByTechnicianId(UUID technicianId);

    List<Examination> findByType(ExaminationType type);

    List<Examination> findByStatus(ExaminationStatus status);

    List<Examination> findByExaminationDateBetween(LocalDate start, LocalDate end);

    List<Examination> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT e FROM Examination e WHERE " +
           "(:employeeId IS NULL OR e.employeeId = :employeeId) AND " +
           "(:companyId IS NULL OR e.companyId = :companyId) AND " +
           "(:technicianId IS NULL OR e.technicianId = :technicianId) AND " +
           "(:type IS NULL OR e.type = :type) AND " +
           "(:status IS NULL OR e.status = :status) AND " +
           "(:motive IS NULL OR e.motive = :motive) AND " +
           "(:result IS NULL OR e.result = :result) AND " +
           "(:startDate IS NULL OR e.examinationDate >= :startDate) AND " +
           "(:endDate IS NULL OR e.examinationDate <= :endDate) " +
           "ORDER BY e.examinationDate DESC, e.examinationTime DESC")
    List<Examination> findWithFilters(
            @Param("employeeId") UUID employeeId,
            @Param("companyId") UUID companyId,
            @Param("technicianId") UUID technicianId,
            @Param("type") ExaminationType type,
            @Param("status") ExaminationStatus status,
            @Param("motive") ExaminationMotive motive,
            @Param("result") ExaminationResult result,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}