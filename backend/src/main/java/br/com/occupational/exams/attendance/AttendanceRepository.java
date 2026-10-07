package br.com.occupational.exams.attendance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceRepository extends JpaRepository<AttendanceEntity, Long> {

    long countByStatus(String status);

    @Query("""
            SELECT attendance FROM AttendanceEntity attendance
            WHERE (:employeeId IS NULL OR attendance.employeeId = :employeeId)
              AND (:companyId IS NULL OR attendance.companyId = :companyId)
              AND (:fromDate IS NULL OR attendance.attendanceDate >= :fromDate)
              AND (:toDate IS NULL OR attendance.attendanceDate <= :toDate)
              AND (:status IS NULL OR attendance.status = :status)
            ORDER BY attendance.attendanceDate DESC, attendance.attendanceTime DESC
            """)
    List<AttendanceEntity> filter(
            @Param("employeeId") String employeeId,
            @Param("companyId") String companyId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("status") AttendanceStatus status
    );

    List<AttendanceEntity> findByEmployeeIdOrderByAttendanceDateDescAttendanceTimeDesc(String employeeId);
}