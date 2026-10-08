package br.com.occupational.exams.comfortsurvey;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface ComfortSurveyRepository extends JpaRepository<HearingProtectorComfortSurveyEntity, Long> {

    @Query("""
            SELECT survey FROM HearingProtectorComfortSurveyEntity survey
            WHERE (:employeeId IS NULL OR survey.employee.id = :employeeId)
              AND (:fromDate IS NULL OR survey.surveyDate >= :fromDate)
              AND (:toDate IS NULL OR survey.surveyDate <= :toDate)
            ORDER BY survey.surveyDate DESC, survey.id DESC
            """)
    Page<HearingProtectorComfortSurveyEntity> search(
            @Param("employeeId") Long employeeId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            Pageable pageable);
}