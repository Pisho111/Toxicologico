package br.com.occupational.exams.attendance;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record AttendanceResponse(
        Long id,
        String employeeId,
        String employeeName,
        String employeeRegistration,
        String companyId,
        String companyName,
        String requester,
        String area,
        String emergencyPoint,
        String chiefComplaint,
        String pastMedicalHistory,
        String nursingResponsible,
        LocalDate attendanceDate,
        LocalTime attendanceTime,
        String bloodPressure,
        String heartRate,
        String respiratoryRate,
        String oxygenSaturation,
        String temperature,
        String ecg,
        String nursingObservations,
        String clinicalAnamnesis,
        String medicalPrescription,
        boolean discharged,
        String cid,
        LocalDate dischargeDate,
        LocalTime dischargeTime,
        AttendanceStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        String createdBy,
        String updatedBy
) {
    static AttendanceResponse from(AttendanceEntity entity) {
        return new AttendanceResponse(
                entity.getId(), entity.getEmployeeId(), entity.getEmployeeName(),
                entity.getEmployeeRegistration(), entity.getCompanyId(), entity.getCompanyName(),
                entity.getRequester(), entity.getArea(), entity.getEmergencyPoint(),
                entity.getChiefComplaint(), entity.getPastMedicalHistory(), entity.getNursingResponsible(),
                entity.getAttendanceDate(), entity.getAttendanceTime(), entity.getBloodPressure(),
                entity.getHeartRate(), entity.getRespiratoryRate(), entity.getOxygenSaturation(),
                entity.getTemperature(), entity.getEcg(), entity.getNursingObservations(),
                entity.getClinicalAnamnesis(), entity.getMedicalPrescription(), entity.isDischarged(),
                entity.getCid(), entity.getDischargeDate(), entity.getDischargeTime(), entity.getStatus(),
                entity.getCreatedAt(), entity.getUpdatedAt(), entity.getCreatedBy(), entity.getUpdatedBy()
        );
    }
}