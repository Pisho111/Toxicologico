package br.com.occupational.exams.examination;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.imageio.ImageIO;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import br.com.occupational.exams.document.DocumentRepository;
import br.com.occupational.exams.document.PdfDocumentService;
import br.com.occupational.exams.examination.common.ExamType;

@SpringBootTest
@ActiveProfiles("test")
class RespiratorFitTestServiceTests {

    @Autowired
    private ExamService examService;

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private PdfDocumentService pdfDocumentService;

    private RespiratorFitTestRequest sampleRequest() {
        return new RespiratorFitTestRequest(
                "emp-1",
                "Empregado Demonstração 01",
                "DEMO-001",
                "000.000.000-01",
                LocalDate.of(1990, 1, 1),
                "aperam-south-america",
                "Aperam South America",
                "GGS",
                "",
                "technician-mara",
                "Mara",
                "1172088",
                "Admissional",
                LocalDate.now(),
                LocalDateTime.now().withNano(0),

                "R3-001",
                null,
                "Setor A",
                "Operador",
                "SACARINA",
                null,
                true,
                "3M 8210",
                "C.A. 12345",
                "MEIA_FACE",
                "M",
                null, null, null,
                null, null, null,
                10,
                "NA",
                "SATISFACTORIO",
                "SATISFACTORIO",
                "SATISFACTORIO",
                true, true, true, true, true, true, true,
                null,
                "Poeira, vapores orgânicos",
                8,
                5,
                false,
                "APROVADO",
                "Marcelo",
                "OP-777",
                "Empregado Demonstração 01",
                null, null, null,
                false, false, false, false, false, false,
                null,
                false, null, null, null,
                1,
                null,
                LocalDate.now().plusMonths(6),
                null,
                "Timóteo",
                LocalDate.now(),
                "Dra. Exemplo"
        );
    }

    @Test
    void shouldPersistFitTestAndGenerateNexoResult() throws Exception {
        ExamResponse created = examService.createExam(sampleRequest());

        assertThat(created.id()).isNotNull();
        assertThat(created.examType()).isEqualTo(ExamType.RESPIRATOR_FIT_TEST);
        assertThat(created.finalResult()).isEqualTo("APTO");

        var saved = examRepository.findById(created.id()).orElseThrow();
        assertThat(saved.getRespiratorFitTest()).isNotNull();
        assertThat(saved.getRespiratorFitTest().getRespiratorModel()).isEqualTo("3M 8210");

        String nexo = ExamService.buildNexoResult(saved.getRespiratorFitTest());
        assertThat(nexo)
                .contains("Satisfatório")
                .contains("Respirador avaliado sem válvula")
                .contains("MEIA_FACE / 3M 8210")
                .contains("C.A. 12345");

        pdfDocumentService.generateForExam(saved);
        var document = documentRepository.findByExamId(created.id()).orElseThrow();
        assertThat(document.getContentType()).isEqualTo("application/pdf");

        Path pdfPath = Path.of("target", "pdf-validation", "respirator-fit-test-pd-4503-v4.pdf");
        Files.createDirectories(pdfPath.getParent());
        Files.write(pdfPath, document.getContent());

        try (PDDocument pdf = PDDocument.load(document.getContent())) {
            assertThat(pdf.getNumberOfPages()).isEqualTo(1);
            assertThat(pdf.getPage(0).getMediaBox().getWidth()).isCloseTo(595, org.assertj.core.data.Offset.offset(2f));
            assertThat(pdf.getPage(0).getMediaBox().getHeight()).isCloseTo(842, org.assertj.core.data.Offset.offset(2f));

            String text = new PDFTextStripper().getText(pdf);
            assertThat(text.replaceAll("\\s+", " "))
                    .contains("Ensaio de Vedação Qualitativo de EPR")
                    .contains("NÚMERO DE BOMBEADAS")
                    .contains("EXERCÍCIOS")
                    .contains("AVALIAÇÃO MÉDICA USO DE RESPIRADORES")
                    .contains("ASS./CARIMBO – MÉDICO");

            assertThat(ImageIO.write(new PDFRenderer(pdf).renderImageWithDPI(0, 144), "png",
                    Path.of("target", "pdf-validation", "respirator-fit-test-pd-4503-v4.png").toFile())).isTrue();
        }

        examRepository.deleteById(created.id());
    }

    @Test
    void shouldRejectFitTestWithoutRespiratorModel() {
        var request = sampleRequest();
        var invalid = new RespiratorFitTestRequest(
                request.employeeId(), request.employeeName(), request.employeeRegistration(),
                request.employeeCpf(), request.employeeBirthDate(), request.companyId(), request.companyName(),
                request.area(), request.contact(), request.technicianId(), request.technicianName(),
                request.technicianCoren(), request.reason(), request.testDate(), request.testDateTime(),
                request.employeeR3(), request.extension(), request.sectorSignal(), request.jobFunction(),
                request.sensitiveTestType(), request.sensitiveTestOther(),
                request.respiratorEvaluatedWithoutValve(),
                "  ",
                request.respiratorCa(), request.respiratorType(), request.respiratorSize(),
                request.filter1Model(), request.filter1Ca(), request.filter1IndicatedDate(),
                request.filter2Model(), request.filter2Ca(), request.filter2IndicatedDate(),
                request.pumpCount(), request.visionCorrection(),
                request.positivePressureTest(), request.negativePressureTest(), request.fitTestResult(),
                request.exercise1NormalBreathing(), request.exercise2DeepBreathing(), request.exercise3HeadSideToSide(),
                request.exercise4HeadUpDown(), request.exercise5ReadText(), request.exercise6WalkInPlace(),
                request.exercise7NormalBreathingAgain(),
                request.comments(), request.riskAgents(), request.usageHoursPerDay(), request.usageDaysPerWeek(),
                request.physicalEffortOver17kg(), request.respiratorAcceptance(),
                request.testOperatorName(), request.testOperatorRegistration(), request.employeeSignature(),
                request.adaptationApproved(), request.adaptationDate(), request.adaptationSignature(),
                request.medicalFacialDeformities(), request.medicalPulmonaryDiseases(),
                request.medicalCardiovascularDiseases(), request.medicalNeurologicalDiseases(),
                request.medicalPsychiatricConditions(), request.medicalOtherConditions(),
                request.medicalOtherDescription(),
                request.spirometryPerformed(), request.spirometryDate(), request.spirometryResult(),
                request.spirometryDescription(),
                request.medicalEvaluationResult(), request.medicalRestrictionType(),
                request.nextTestDate(), request.nextSpirometryDate(),
                request.medicalEvaluationCity(), request.medicalEvaluationDate(), request.medicalSignature()
        );

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> examService.createExam(invalid))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Modelo do respirador");
    }
}
