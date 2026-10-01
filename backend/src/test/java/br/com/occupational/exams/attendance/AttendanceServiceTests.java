package br.com.occupational.exams.attendance;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class AttendanceServiceTests {

    @Autowired
    private AttendanceService service;

    @Test
    void shouldPersistAttendanceAndEmployeeSnapshots() {
        var created = service.create(request("employee-snapshot", "Nome Histórico", "Empresa Histórica"));
        var loaded = service.get(created.id());

        assertThat(loaded.employeeId()).isEqualTo("employee-snapshot");
        assertThat(loaded.employeeName()).isEqualTo("Nome Histórico");
        assertThat(loaded.employeeRegistration()).isEqualTo("REG-1");
        assertThat(loaded.companyName()).isEqualTo("Empresa Histórica");
        assertThat(loaded.bloodPressure()).isEqualTo("120/80");
        assertThat(loaded.status()).isEqualTo(AttendanceStatus.OPEN);
        assertThat(loaded.createdAt()).isNotNull();
        assertThat(loaded.createdBy()).isEqualTo("unknown");
    }

    @Test
    void shouldSearchByEmployeeAndFilterByStatus() {
        var created = service.create(request("employee-search", "Empregado", "Empresa"));

        assertThat(service.findByEmployee("employee-search"))
                .extracting(AttendanceResponse::id).contains(created.id());
        assertThat(service.filter("employee-search", null, LocalDate.now(), LocalDate.now(), AttendanceStatus.OPEN))
                .extracting(AttendanceResponse::id).contains(created.id());
    }

    @Test
    void nursingUpdateMustNotChangeMedicalFieldsOrOriginalSnapshots() {
        var created = service.create(request("employee-nursing", "Nome Original", "Empresa Original"));
        service.updateMedical(created.id(), new AttendanceRequests.MedicalPatch(
                "Anamnese", "Prescrição", null, null, null, null));

        var updated = service.updateNursing(created.id(), new AttendanceRequests.NursingPatch(
                "Solicitante atualizado", "Área atualizada", null, "Queixa atualizada", null,
                "Novo responsável informado", LocalDate.now(), LocalTime.of(10, 30), "130/80", null,
                null, null, null, null, null));

        assertThat(updated.employeeName()).isEqualTo("Nome Original");
        assertThat(updated.companyName()).isEqualTo("Empresa Original");
        assertThat(updated.clinicalAnamnesis()).isEqualTo("Anamnese");
        assertThat(updated.medicalPrescription()).isEqualTo("Prescrição");
        assertThat(updated.nursingResponsible()).isEqualTo("Novo responsável informado");
    }

    @Test
    void dischargeRequiresCidAndDateAndTime() {
        var created = service.create(request("employee-discharge", "Empregado", "Empresa"));

        assertThatThrownBy(() -> service.updateMedical(created.id(), new AttendanceRequests.MedicalPatch(
                null, null, true, "", LocalDate.now(), LocalTime.now())))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("CID");

        var discharged = service.updateMedical(created.id(), new AttendanceRequests.MedicalPatch(
                null, "Repouso e hidratação", true, "R51", LocalDate.now(), LocalTime.of(11, 15)));

        assertThat(discharged.discharged()).isTrue();
        assertThat(discharged.status()).isEqualTo(AttendanceStatus.DISCHARGED);
        assertThat(discharged.cid()).isEqualTo("R51");
        assertThat(discharged.dischargeTime()).isEqualTo(LocalTime.of(11, 15));
    }

    @Test
    void shouldRejectAnInvertedDateRange() {
        assertThatThrownBy(() -> service.filter(null, null, LocalDate.now(), LocalDate.now().minusDays(1), null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("data inicial");
    }

    private AttendanceRequests.Create request(String employeeId, String employeeName, String companyName) {
        return new AttendanceRequests.Create(
                employeeId, employeeName, "REG-1", "company-1", companyName,
                "Supervisão", "Acabamento", "Ponto 2", "Mal-estar", "Sem histórico relevante",
                "Enfermagem", LocalDate.now(), LocalTime.of(9, 0), "120/80", "78", "18", "98%",
                "36.7", "Sem alterações", "Paciente consciente"
        );
    }
}