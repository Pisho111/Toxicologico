package br.com.occupational.exams.document;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class PdfRendererSmokeTests {

    @Test
    void shouldRenderMinimalHtmlIntoVisiblePdfTextAndPixels() throws Exception {
        String html = """
                <html>
                <head>
                  <style>
                    @page { size: A4; margin: 15mm; }
                    body { font-family: sans-serif; font-size: 12pt; color: #000000; }
                    h1 { color: #000000; }
                  </style>
                </head>
                <body>
                  <h1>TESTE PDF</h1>
                  <p>Documento de teste funcionando.</p>
                  <p>Nome: Joao Teste</p>
                  <p>Empresa: Empresa Teste</p>
                  <p>Resultado: APTO</p>
                </body>
                </html>
                """;

        byte[] pdfBytes;
        try (var output = new ByteArrayOutputStream()) {
            var builder = new PdfRendererBuilder();
            builder.withHtmlContent(html, "");
            builder.toStream(output);
            builder.run();
            pdfBytes = output.toByteArray();
        }

        assertThat(pdfBytes).isNotEmpty();
        assertThat(new String(pdfBytes, 0, 4, java.nio.charset.StandardCharsets.US_ASCII)).isEqualTo("%PDF");

        Path pngPath = Path.of("target", "pdf-validation", "minimal-smoke-test.png");
        Files.createDirectories(pngPath.getParent());
        try (var pdf = PDDocument.load(pdfBytes)) {
            assertThat(pdf.getNumberOfPages()).isGreaterThan(0);
            String text = new PDFTextStripper().getText(pdf);
            assertThat(text).contains("TESTE PDF", "Joao Teste", "Empresa Teste", "APTO");
            ImageIO.write(new PDFRenderer(pdf).renderImageWithDPI(0, 144), "png", pngPath.toFile());
        }

        var image = ImageIO.read(pngPath.toFile());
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