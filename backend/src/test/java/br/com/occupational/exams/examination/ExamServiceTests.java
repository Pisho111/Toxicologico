package br.com.occupational.exams.examination;

import br.com.occupational.exams.document.DocumentRepository;
import br.com.occupational.exams.examination.common.ExamStatus;
import br.com.occupational.exams.examination.common.ExamType;
import br.com.occupational.exams.examination.common.UrineResult;
import br.com.occupational.exams.examination.toxicological.ToxicologicalUrineExamRequest;
import br.com.occupational.exams.examination.breathalyzer.BreathalyzerExamRequest;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class ExamServiceTests {

    @Autowired
    private ExamService examService;

    @Autowired
    private DocumentRepository documentRepository;

    @Test
    void shouldRejectPositiveUrineExamWithoutPositiveForField() {
        var request = new ToxicologicalUrineExamRequest(
                "emp-1",
                "Empregado Demo",
                "emp-001",
                "00000000000",
                LocalDate.of(1990, 1, 15),
                "Aperam South America",
                "Aperam South America",
                "GGS",
                "11 99999-0000",
                "technician-mara",
                "Mara",
                "1172088",
                "Admissional",
                LocalDate.of(2026, 9, 30),
                LocalTime.of(9, 15),
                36.8,
                "Sem medicamentos",
                UrineResult.POSITIVE,
                null,
                "Observação",
                "INAPTO",
                "Mara"
        );

        assertThatThrownBy(() -> examService.createExam(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Positivo, para");
    }

    @Test
    void shouldFinalizeExamSuccessfully() {
        var request = new ToxicologicalUrineExamRequest(
                "emp-2",
                "Empregado Demo 2",
                "emp-002",
                "00000000001",
                LocalDate.of(1992, 2, 12),
                "Aperam South America",
                "Aperam South America",
                "GSP",
                "11 98888-0001",
                "technician-marcelo",
                "Marcelo",
                "248421",
                "Rotina",
                LocalDate.of(2026, 9, 29),
                LocalTime.of(8, 30),
                36.5,
                "Nenhum",
                UrineResult.NEGATIVE,
                null,
                "Sem observações",
                "APTO",
                "Marcelo"
        );

        var response = examService.createExam(request);
        var finalized = examService.finalizeExam(response.id());

        assertThat(finalized.status()).isEqualTo(ExamStatus.FINALIZED);
        assertThat(finalized.finalResult()).isEqualTo("APTO");
    }

    @Test
    void shouldCancelDraftExamAndRenderBreathalyzerPdf() throws Exception {
        var request = new BreathalyzerExamRequest(
                "emp-3",
                "Empregado Demo 3",
                "emp-003",
                "00000000002",
                LocalDate.of(1995, 5, 5),
                "Souza Lima",
                "Souza Lima",
                "GSPA",
                "11 97777-0002",
                "technician-rodrigo",
                "Rodrigo",
                "13099610",
                "Spot/Parada",
                LocalDateTime.of(2026, 9, 30, 15, 45),
                "ET-100",
                "0.15",
                "7",
                "Sem ocorrências",
                "INAPTO",
                "Rodrigo"
        );

        var response = examService.createExam(request);
        var cancelled = examService.cancelExam(response.id());

        assertThat(cancelled.status()).isEqualTo(ExamStatus.CANCELLED);
        var document = documentRepository.findByExamId(cancelled.id()).orElseThrow();
        assertThat(new String(document.getContent(), 0, 4, StandardCharsets.US_ASCII)).isEqualTo("%PDF");
        try (var pdf = PDDocument.load(document.getContent())) {
            assertThat(pdf.getNumberOfPages()).isEqualTo(2);
            String text = new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ");
            assertThat(text).contains(
                "Teste Etilômetro (Bafômetro)",
                "Empregado Demo 3",
                "emp-003",
                "Souza Lima",
                "Rodrigo",
                "ET-100",
                "Termo de Anuência",
                "Confidencial – Área de Saúde da Aperam"
            );
        }
    }

    @Test
    void shouldPreventFinalizationOfCancelledExam() {
        var request = new ToxicologicalUrineExamRequest(
                "emp-4",
                "Empregado Demo 4",
                "emp-004",
                "00000000003",
                LocalDate.of(1990, 3, 7),
                "Vanservice",
                "Vanservice",
                null,
                "11 96666-0003",
                "technician-mara",
                "Mara",
                "1172088",
                "Sorteio",
                LocalDate.of(2026, 9, 28),
                LocalTime.of(10, 20),
                35.9,
                "",
                UrineResult.NEGATIVE,
                null,
                "Sem observações",
                "APTO",
                "Mara"
        );

        var response = examService.createExam(request);
        examService.cancelExam(response.id());

        assertThatThrownBy(() -> examService.finalizeExam(response.id()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("cancelado");
    }

    @Test
    void shouldPersistPdfForFinalizedExam() throws Exception {
        var request = new ToxicologicalUrineExamRequest(
                "emp-pdf",
                "Empregado PDF",
                "emp-005",
                "00000000004",
                LocalDate.of(1991, 4, 10),
                "Aperam South America",
                "Aperam South America",
                "GGD",
                "11 95555-0004",
                "technician-ana",
                "Ana",
                "223344",
                "Admissional",
                LocalDate.of(2026, 7, 5),
                LocalTime.of(11, 0),
                36.2,
                "Nenhum",
                UrineResult.NEGATIVE,
                null,
                "Sem observações",
                "APTO",
                "Ana"
        );

        var response = examService.createExam(request);
        var finalized = examService.finalizeExam(response.id());

        assertThat(finalized.status()).isEqualTo(ExamStatus.FINALIZED);

        var document = documentRepository.findByExamId(finalized.id()).orElseThrow();
        assertThat(document.getContent()).isNotEmpty();
        assertThat(document.getContentType()).isEqualTo("application/pdf");
        assertThat(new String(document.getContent(), 0, 4, StandardCharsets.US_ASCII)).isEqualTo("%PDF");

        try (var pdf = PDDocument.load(document.getContentInputStream())) {
            assertThat(pdf.getNumberOfPages()).isEqualTo(2);
            String text = new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ");
            assertThat(text).contains(
                    "Teste Toxicológico (Urina)",
                    "Empregado PDF",
                    "emp-005",
                    "Aperam South America",
                    "Ana",
                    "Termo de Anuência",
                    "Assinatura do Examinado",
                    "Confidencial – Área de Saúde da Aperam"
            );

            Path pngPath = Path.of("target", "pdf-validation", "toxicological-exam.png");
            Files.createDirectories(pngPath.getParent());
            ImageIO.write(new PDFRenderer(pdf).renderImageWithDPI(0, 144), "png", pngPath.toFile());
        }

        var image = ImageIO.read(Path.of("target", "pdf-validation", "toxicological-exam.png").toFile());
        assertThat(image).isNotNull();
        long nonWhitePixels = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) & 0x00FFFFFF) != 0x00FFFFFF) {
                    nonWhitePixels++;
                }
            }
        }
        assertThat(nonWhitePixels).isGreaterThan(100);
    }
}
