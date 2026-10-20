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
    void shouldFinalizeBreathalyzerExamAndPersistTwoPagePdf() throws Exception {
        var request = new BreathalyzerExamRequest(
                "emp-3",
                "Empregado de Nome Muito Longo Para Validar o Ajuste de Impressão do Formulário",
                "emp-003",
                "00000000002",
                LocalDate.of(1995, 5, 5),
                "Souza Lima Unidade Operacional de Segurança e Saúde Ocupacional",
                "Souza Lima Unidade Operacional de Segurança e Saúde Ocupacional",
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
        assertThat(documentRepository.findByExamId(response.id())).isEmpty();

        var finalized = examService.finalizeExam(response.id());

        assertThat(finalized.status()).isEqualTo(ExamStatus.FINALIZED);
        var document = documentRepository.findByExamId(finalized.id()).orElseThrow();
        assertThat(new String(document.getContent(), 0, 4, StandardCharsets.US_ASCII)).isEqualTo("%PDF");
        assertThat(document.getFileName()).matches("Teste-Etilometro-Bafometro-Empregado-de-Nome-Muito-Longo-Para-Validar-o-Ajuste-de-Impressao-do-Formulario-[0-9a-f-]{36}\\.pdf");
        Path outputDirectory = Path.of("target", "pdf-validation");
        Files.createDirectories(outputDirectory);
        Files.write(outputDirectory.resolve("etilometro.pdf"), document.getContent());
        try (var pdf = PDDocument.load(document.getContent())) {
            assertThat(pdf.getNumberOfPages()).isEqualTo(2);
            assertThat(pdf.getPage(0).getMediaBox().getWidth()).isCloseTo(595.28f, org.assertj.core.data.Offset.offset(1f));
            assertThat(pdf.getPage(0).getMediaBox().getHeight()).isCloseTo(841.89f, org.assertj.core.data.Offset.offset(1f));
            var consentStripper = new PDFTextStripper();
            consentStripper.setStartPage(1);
            consentStripper.setEndPage(1);
            var reportStripper = new PDFTextStripper();
            reportStripper.setStartPage(2);
            reportStripper.setEndPage(2);
            assertThat(consentStripper.getText(pdf).replaceAll("\\s+", " ")).contains(
                "Teste Etilômetro (Bafômetro)",
                "Empregado de Nome Muito Longo Para Validar o Ajuste de Impressão do Formulário",
                "Souza Lima Unidade Operacional de Segurança e Saúde Ocupacional",
                "Termo de Anuência",
                "Confidencial – Área de Saúde da Aperam"
            );
            assertThat(reportStripper.getText(pdf).replaceAll("\\s+", " ")).contains("Rodrigo", "ET-100", "0.15 mg/l", "Inapto", "Confidencial – Área de Saúde da Aperam");

            PDFRenderer renderer = new PDFRenderer(pdf);
            ImageIO.write(renderer.renderImageWithDPI(0, 144), "png", outputDirectory.resolve("etilometro-termo.png").toFile());
            ImageIO.write(renderer.renderImageWithDPI(1, 144), "png", outputDirectory.resolve("etilometro-ficha.png").toFile());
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

        assertThat(documentRepository.findByExamId(response.id())).isEmpty();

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
        assertThat(documentRepository.findByExamId(response.id())).isEmpty();
        var finalized = examService.finalizeExam(response.id());

        assertThat(finalized.status()).isEqualTo(ExamStatus.FINALIZED);

        var document = documentRepository.findByExamId(finalized.id()).orElseThrow();
        assertThat(document.getContent()).isNotEmpty();
        assertThat(document.getContentType()).isEqualTo("application/pdf");
        assertThat(document.getFileName()).matches("Teste-Toxicologico-Urina-Empregado-PDF-[0-9a-f-]{36}\\.pdf");
        assertThat(new String(document.getContent(), 0, 4, StandardCharsets.US_ASCII)).isEqualTo("%PDF");

        try (var pdf = PDDocument.load(document.getContentInputStream())) {
            assertThat(pdf.getNumberOfPages()).isEqualTo(2);
            var consentStripper = new PDFTextStripper();
            consentStripper.setStartPage(1);
            consentStripper.setEndPage(1);
            var reportStripper = new PDFTextStripper();
            reportStripper.setStartPage(2);
            reportStripper.setEndPage(2);
            assertThat(consentStripper.getText(pdf).replaceAll("\\s+", " ")).contains(
                    "Teste Toxicológico (Urina)",
                    "Empregado PDF",
                    "emp-005",
                    "Aperam South America",
                    "Termo de Anuência",
                    "Confidencial – Área de Saúde da Aperam"
            );
            assertThat(reportStripper.getText(pdf).replaceAll("\\s+", " ")).contains(
                    "Ana", "Resultado do teste Urina", "negativo", "Apto", "Assinatura do Examinador", "Confidencial – Área de Saúde da Aperam"
            );

            Path pngPath = Path.of("target", "pdf-validation", "toxicologico-termo.png");
            Files.createDirectories(pngPath.getParent());
            PDFRenderer renderer = new PDFRenderer(pdf);
            ImageIO.write(renderer.renderImageWithDPI(0, 144), "png", pngPath.toFile());
            ImageIO.write(renderer.renderImageWithDPI(1, 144), "png", pngPath.getParent().resolve("toxicologico-ficha.png").toFile());
        }

        var image = ImageIO.read(Path.of("target", "pdf-validation", "toxicologico-termo.png").toFile());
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
