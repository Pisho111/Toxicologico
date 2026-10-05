package br.com.occupational.exams.attendance;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "ambulatory_emergency_attendances")
public class AttendanceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false, length = 128, updatable = false)
    private String employeeId;

    @Column(name = "employee_name", nullable = false, length = 255, updatable = false)
    private String employeeName;

    @Column(name = "employee_registration", length = 128, updatable = false)
    private String employeeRegistration;

    @Column(name = "company_id", length = 128, updatable = false)
    private String companyId;

    @Column(name = "company_name", nullable = false, length = 255, updatable = false)
    private String companyName;

    @Column(length = 255)
    private String requester;

    @Column(length = 128)
    private String area;

    @Column(name = "emergency_point", length = 255)
    private String emergencyPoint;

    @Column(name = "chief_complaint", columnDefinition = "TEXT")
    private String chiefComplaint;

    @Column(name = "past_medical_history", columnDefinition = "TEXT")
    private String pastMedicalHistory;

    @Column(name = "nursing_responsible", length = 255)
    private String nursingResponsible;

    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;

    @Column(name = "attendance_time", nullable = false)
    private LocalTime attendanceTime;

    @Column(name = "blood_pressure", length = 32)
    private String bloodPressure;

    @Column(name = "heart_rate", length = 32)
    private String heartRate;

    @Column(name = "respiratory_rate", length = 32)
    private String respiratoryRate;

    @Column(name = "oxygen_saturation", length = 32)
    private String oxygenSaturation;

    @Column(name = "temperature", length = 32)
    private String temperature;

    @Column(name = "ecg", length = 255)
    private String ecg;

    @Column(name = "nursing_observations", columnDefinition = "TEXT")
    private String nursingObservations;

    @Column(name = "clinical_anamnesis", columnDefinition = "TEXT")
    private String clinicalAnamnesis;

    @Column(name = "medical_prescription", columnDefinition = "TEXT")
    private String medicalPrescription;

    @Column(nullable = false)
    private boolean discharged;

    @Column(length = 32)
    private String cid;

    @Column(name = "discharge_date")
    private LocalDate dischargeDate;

    @Column(name = "discharge_time")
    private LocalTime dischargeTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AttendanceStatus status = AttendanceStatus.OPEN;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by", nullable = false, updatable = false, length = 255)
    private String createdBy;

    @Column(name = "updated_by", nullable = false, length = 255)
    private String updatedBy;

    @PrePersist
    void prePersist() {
        var now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        updateStatus();
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
        updateStatus();
    }

    private void updateStatus() {
        status = discharged ? AttendanceStatus.DISCHARGED : AttendanceStatus.OPEN;
    }

    public Long getId() { return id; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getEmployeeRegistration() { return employeeRegistration; }
    public void setEmployeeRegistration(String employeeRegistration) { this.employeeRegistration = employeeRegistration; }
    public String getCompanyId() { return companyId; }
    public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getRequester() { return requester; }
    public void setRequester(String requester) { this.requester = requester; }
    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
    public String getEmergencyPoint() { return emergencyPoint; }
    public void setEmergencyPoint(String emergencyPoint) { this.emergencyPoint = emergencyPoint; }
    public String getChiefComplaint() { return chiefComplaint; }
    public void setChiefComplaint(String chiefComplaint) { this.chiefComplaint = chiefComplaint; }
    public String getPastMedicalHistory() { return pastMedicalHistory; }
    public void setPastMedicalHistory(String pastMedicalHistory) { this.pastMedicalHistory = pastMedicalHistory; }
    public String getNursingResponsible() { return nursingResponsible; }
    public void setNursingResponsible(String nursingResponsible) { this.nursingResponsible = nursingResponsible; }
    public LocalDate getAttendanceDate() { return attendanceDate; }
    public void setAttendanceDate(LocalDate attendanceDate) { this.attendanceDate = attendanceDate; }
    public LocalTime getAttendanceTime() { return attendanceTime; }
    public void setAttendanceTime(LocalTime attendanceTime) { this.attendanceTime = attendanceTime; }
    public String getBloodPressure() { return bloodPressure; }
    public void setBloodPressure(String bloodPressure) { this.bloodPressure = bloodPressure; }
    public String getHeartRate() { return heartRate; }
    public void setHeartRate(String heartRate) { this.heartRate = heartRate; }
    public String getRespiratoryRate() { return respiratoryRate; }
    public void setRespiratoryRate(String respiratoryRate) { this.respiratoryRate = respiratoryRate; }
    public String getOxygenSaturation() { return oxygenSaturation; }
    public void setOxygenSaturation(String oxygenSaturation) { this.oxygenSaturation = oxygenSaturation; }
    public String getTemperature() { return temperature; }
    public void setTemperature(String temperature) { this.temperature = temperature; }
    public String getEcg() { return ecg; }
    public void setEcg(String ecg) { this.ecg = ecg; }
    public String getNursingObservations() { return nursingObservations; }
    public void setNursingObservations(String nursingObservations) { this.nursingObservations = nursingObservations; }
    public String getClinicalAnamnesis() { return clinicalAnamnesis; }
    public void setClinicalAnamnesis(String clinicalAnamnesis) { this.clinicalAnamnesis = clinicalAnamnesis; }
    public String getMedicalPrescription() { return medicalPrescription; }
    public void setMedicalPrescription(String medicalPrescription) { this.medicalPrescription = medicalPrescription; }
    public boolean isDischarged() { return discharged; }
    public void setDischarged(boolean discharged) {
        this.discharged = discharged;
        updateStatus();
    }
    public String getCid() { return cid; }
    public void setCid(String cid) { this.cid = cid; }
    public LocalDate getDischargeDate() { return dischargeDate; }
    public void setDischargeDate(LocalDate dischargeDate) { this.dischargeDate = dischargeDate; }
    public LocalTime getDischargeTime() { return dischargeTime; }
    public void setDischargeTime(LocalTime dischargeTime) { this.dischargeTime = dischargeTime; }
    public AttendanceStatus getStatus() { return status; }
    public void setStatus(AttendanceStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
}