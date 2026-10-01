package br.com.occupational.exams.attendance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public final class AttendanceRequests {

    private AttendanceRequests() {
    }

    public record Create(
            @NotBlank String employeeId,
            @NotBlank String employeeName,
            String employeeRegistration,
            String companyId,
            @NotBlank String companyName,
            String requester,
            String area,
            String emergencyPoint,
            String chiefComplaint,
            String pastMedicalHistory,
            String nursingResponsible,
            @NotNull LocalDate attendanceDate,
            @NotNull LocalTime attendanceTime,
            String bloodPressure,
            String heartRate,
            String respiratoryRate,
            String oxygenSaturation,
            String temperature,
            String ecg,
            String nursingObservations
    ) {
    }

    public record NursingPatch(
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
            String nursingObservations
    ) {
    }

    public record MedicalPatch(
            String clinicalAnamnesis,
            String medicalPrescription,
            Boolean discharged,
            String cid,
            LocalDate dischargeDate,
            LocalTime dischargeTime
    ) {
    }
}