package br.com.occupational.exams.attendance;

import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AttendanceService {

    private final AttendanceRepository repository;

    public AttendanceService(AttendanceRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public AttendanceResponse create(AttendanceRequests.Create request) {
        AttendanceEntity entity = new AttendanceEntity();
        entity.setEmployeeId(request.employeeId().trim());
        entity.setEmployeeName(request.employeeName().trim());
        entity.setEmployeeRegistration(request.employeeRegistration());
        entity.setCompanyId(request.companyId());
        entity.setCompanyName(request.companyName().trim());
        applyNursing(entity, request.requester(), request.area(), request.emergencyPoint(),
                request.chiefComplaint(), request.pastMedicalHistory(), request.nursingResponsible(),
                request.attendanceDate(), request.attendanceTime(), request.bloodPressure(), request.heartRate(),
                request.respiratoryRate(), request.oxygenSaturation(), request.temperature(), request.ecg(),
                request.nursingObservations());
        entity.setCreatedBy(currentActor());
        entity.setUpdatedBy(entity.getCreatedBy());
        return AttendanceResponse.from(repository.save(entity));
    }

    public AttendanceResponse get(Long id) {
        return AttendanceResponse.from(find(id));
    }

    public List<AttendanceResponse> list() {
        return repository.filter(null, null, null, null, null).stream().map(AttendanceResponse::from).toList();
    }

    public List<AttendanceResponse> filter(String employeeId, String companyId, LocalDate fromDate,
                                           LocalDate toDate, AttendanceStatus status) {
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("A data inicial deve ser anterior ou igual à data final.");
        }
        return repository.filter(blankToNull(employeeId), blankToNull(companyId), fromDate, toDate, status)
                .stream().map(AttendanceResponse::from).toList();
    }

    public List<AttendanceResponse> findByEmployee(String employeeId) {
        return repository.findByEmployeeIdOrderByAttendanceDateDescAttendanceTimeDesc(employeeId).stream()
                .map(AttendanceResponse::from).toList();
    }

    @Transactional
    public AttendanceResponse updateNursing(Long id, AttendanceRequests.NursingPatch request) {
        AttendanceEntity entity = find(id);
        applyNursing(entity, request.requester(), request.area(), request.emergencyPoint(), request.chiefComplaint(),
                request.pastMedicalHistory(), request.nursingResponsible(), request.attendanceDate(),
                request.attendanceTime(), request.bloodPressure(), request.heartRate(), request.respiratoryRate(),
                request.oxygenSaturation(), request.temperature(), request.ecg(), request.nursingObservations());
        entity.setUpdatedBy(currentActor());
        return AttendanceResponse.from(repository.save(entity));
    }

    @Transactional
    public AttendanceResponse updateMedical(Long id, AttendanceRequests.MedicalPatch request) {
        AttendanceEntity entity = find(id);
        if (request.clinicalAnamnesis() != null) entity.setClinicalAnamnesis(request.clinicalAnamnesis());
        if (request.medicalPrescription() != null) entity.setMedicalPrescription(request.medicalPrescription());
        if (request.discharged() != null) {
            entity.setDischarged(request.discharged());
            if (request.discharged()) {
                requireDischargeData(request);
                entity.setCid(request.cid().trim());
                entity.setDischargeDate(request.dischargeDate());
                entity.setDischargeTime(request.dischargeTime());
            } else {
                entity.setCid(null);
                entity.setDischargeDate(null);
                entity.setDischargeTime(null);
            }
        } else if (request.cid() != null || request.dischargeDate() != null || request.dischargeTime() != null) {
            throw new IllegalArgumentException("CID, data e hora só podem ser alterados ao registrar a alta.");
        }
        entity.setUpdatedBy(currentActor());
        return AttendanceResponse.from(repository.save(entity));
    }

    private void applyNursing(AttendanceEntity entity, String requester, String area, String emergencyPoint,
                              String chiefComplaint, String pastMedicalHistory, String nursingResponsible,
                              LocalDate attendanceDate, java.time.LocalTime attendanceTime, String bloodPressure,
                              String heartRate, String respiratoryRate, String oxygenSaturation, String temperature,
                              String ecg, String nursingObservations) {
        if (requester != null) entity.setRequester(requester);
        if (area != null) entity.setArea(area);
        if (emergencyPoint != null) entity.setEmergencyPoint(emergencyPoint);
        if (chiefComplaint != null) entity.setChiefComplaint(chiefComplaint);
        if (pastMedicalHistory != null) entity.setPastMedicalHistory(pastMedicalHistory);
        if (nursingResponsible != null) entity.setNursingResponsible(nursingResponsible);
        if (attendanceDate != null) entity.setAttendanceDate(attendanceDate);
        if (attendanceTime != null) entity.setAttendanceTime(attendanceTime);
        if (bloodPressure != null) entity.setBloodPressure(bloodPressure);
        if (heartRate != null) entity.setHeartRate(heartRate);
        if (respiratoryRate != null) entity.setRespiratoryRate(respiratoryRate);
        if (oxygenSaturation != null) entity.setOxygenSaturation(oxygenSaturation);
        if (temperature != null) entity.setTemperature(temperature);
        if (ecg != null) entity.setEcg(ecg);
        if (nursingObservations != null) entity.setNursingObservations(nursingObservations);
    }

    private void requireDischargeData(AttendanceRequests.MedicalPatch request) {
        if (request.cid() == null || request.cid().isBlank() || request.dischargeDate() == null
                || request.dischargeTime() == null) {
            throw new IllegalArgumentException("CID, data e hora são obrigatórios para registrar a alta médica.");
        }
    }

    public AttendanceEntity findEntity(Long id) {
        return find(id);
    }

    private AttendanceEntity find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Atendimento não encontrado: " + id));
    }

    private String currentActor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated() ? authentication.getName() : "unknown";
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}