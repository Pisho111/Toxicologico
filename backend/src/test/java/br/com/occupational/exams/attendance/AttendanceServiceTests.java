package br.com.occupational.exams.attendance;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalTime;

import javax.imageio.ImageIO;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;

import br.com.occupational.exams.document.PdfDocumentService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class AttendanceServiceTests {

    @Autowired
    private AttendanceService service;

    @Autowired
    private AttendanceRepository repository;

    @Autowired
    private PdfDocumentService pdfDocumentService;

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

    @Test
    void shouldGenerateSinglePageA4AttendancePdfWithLongNarratives() throws Exception {
        var created = service.create(request("employee-pdf", "Nome Histórico Muito Extenso do Colaborador", "Empresa Histórica"));
        String chiefComplaint = "Dor persistente no ombro direito após movimentação repetitiva durante a atividade operacional, sem perda de consciência.";
        String medicalHistory = "Relata episódio semelhante há aproximadamente dois meses, sem alergias medicamentosas conhecidas.";
        String observations = "Paciente consciente, orientado e acompanhado pela enfermagem durante toda a avaliação inicial.";
        String anamnesis = "Avaliação clínica sem sinais de gravidade imediata. Recomendada reavaliação caso haja agravamento dos sintomas.";
        String prescription = "Repouso relativo, hidratação e orientação para retorno ao ambulatório caso os sintomas persistam ou se intensifiquem.";

        service.updateNursing(created.id(), new AttendanceRequests.NursingPatch(
                "Supervisão de Produção", "Acabamento", "Ponto de emergência 2", chiefComplaint, medicalHistory,
                "Responsável pela enfermagem", LocalDate.now(), LocalTime.of(10, 29), "129/83", "88", "18", "98%",
                "36,7", "Sem alterações", observations));
        service.updateMedical(created.id(), new AttendanceRequests.MedicalPatch(
                anamnesis, prescription, true, "R51", LocalDate.now(), LocalTime.of(11, 15)));

        var attendance = repository.findById(created.id()).orElseThrow();
        byte[] pdfContent = pdfDocumentService.renderAttendancePdf(attendance);
        Path pdfPath = Path.of("target", "pdf-validation", "attendance-pd-5216-v3.pdf");
        Files.createDirectories(pdfPath.getParent());
        Files.write(pdfPath, pdfContent);

        try (PDDocument pdf = PDDocument.load(pdfContent)) {
            assertThat(pdf.getNumberOfPages()).isEqualTo(1);
            assertThat(pdf.getPage(0).getMediaBox().getWidth()).isCloseTo(595, org.assertj.core.data.Offset.offset(2f));
            assertThat(pdf.getPage(0).getMediaBox().getHeight()).isCloseTo(842, org.assertj.core.data.Offset.offset(2f));

            String text = new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ");
            assertThat(text)
                    .contains("ATENDIMENTO AMBULATORIAL")
                    .contains("Nome Histórico Muito Extenso do Colaborador")
                    .contains("PA:")
                    .contains("ANAMNESE CLÍNICA MÉDICA:")
                    .contains("PRESCRIÇÃO MÉDICA:")
                    .contains("PD-5216 V.3")
                    .contains("Dor persistente no ombro direito");

            assertThat(ImageIO.write(new PDFRenderer(pdf).renderImageWithDPI(0, 144), "png",
                    Path.of("target", "pdf-validation", "attendance-pd-5216-v3.png").toFile())).isTrue();
        }

        repository.deleteById(created.id());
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
