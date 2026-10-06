package br.com.occupational.exams.document;

import br.com.occupational.exams.examination.ExamEntity;
import br.com.occupational.exams.examination.common.ExamType;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.core.io.ClassPathResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
public class PdfDocumentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PdfDocumentService.class);
    private static final String TEMPLATE_PATH = "templates/pdf/exam-report.html";
    private final DocumentRepository documentRepository;

    public PdfDocumentService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    @Transactional
    public DocumentEntity generateForExam(ExamEntity exam) {
        if (exam == null || exam.getId() == null) {
            throw new IllegalArgumentException("Exame obrigatório para gerar documento PDF.");
        }

        var document = documentRepository.findByExamIdAndDocumentType(exam.getId(), DocumentType.EXAM_REPORT)
                .orElseGet(DocumentEntity::new);

        document.setExam(exam);
        document.setDocumentType(DocumentType.EXAM_REPORT);
        document.setFileName("exame-" + exam.getId() + ".pdf");
        document.setContentType("application/pdf");
        document.setContent(renderPdf(exam));

        return documentRepository.save(document);
    }

    private byte[] renderPdf(ExamEntity exam) {
        String html = renderHtml(exam);
        validateHtml(html, exam);

        byte[] pdfBytes;
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, "");
            builder.toStream(outputStream);
            builder.run();
            pdfBytes = outputStream.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("Não foi possível gerar o PDF do exame " + exam.getId(), ex);
        }

        validatePdf(pdfBytes, exam);
        return pdfBytes;
    }

    private String renderHtml(ExamEntity exam) {
        String template = loadTemplate();

        String detailsRows = buildDetailsRows(exam);
        String createdAt = exam.getCreatedAt() == null ? "—" : formatDateTime(exam.getCreatedAt());
        String performedAt = exam.getPerformedAt() == null ? "—" : formatDateTime(exam.getPerformedAt());

        template = template.replace("${documentTitle}", "Laudo de Exame Ocupacional");
        template = template.replace("${examType}", escape(exam.getExamType() == null ? "—" : exam.getExamType().name()));
        template = template.replace("${employeeName}", escape(exam.getEmployeeName()));
        template = template.replace("${employeeRegistration}", escape(exam.getEmployeeRegistration()));
        template = template.replace("${companyName}", escape(exam.getCompanyName()));
        template = template.replace("${technicianName}", escape(exam.getTechnicianName()));
        template = template.replace("${reason}", escape(exam.getReason()));
        template = template.replace("${finalResult}", escape(exam.getFinalResult() == null ? "—" : exam.getFinalResult()));
        template = template.replace("${createdAt}", createdAt);
        template = template.replace("${performedAt}", performedAt);
        template = template.replace("${detailsRows}", detailsRows);
        template = template.replace("${employeeSignatureName}", escape(exam.getEmployeeName()));
        template = template.replace("${employeeSignatureDate}", performedAt);
        template = template.replace("${examinerSignatureName}", escape(examinerSignatureName(exam)));
        template = template.replace("${examinerCoren}", escape(exam.getTechnicianCoren()));
        template = template.replace("${examinerSignatureDate}", performedAt);

        return template;
    }

    private String buildDetailsRows(ExamEntity exam) {
        StringBuilder rows = new StringBuilder();

        rows.append("<tr><td>CPF</td><td>").append(escape(exam.getEmployeeCpf())).append("</td></tr>");
        rows.append("<tr><td>Data de nascimento</td><td>")
                .append(exam.getEmployeeBirthDate() == null ? "—" : exam.getEmployeeBirthDate().toString())
                .append("</td></tr>");
        rows.append("<tr><td>Área</td><td>").append(escape(exam.getArea())).append("</td></tr>");
        rows.append("<tr><td>Contato</td><td>").append(escape(exam.getContact())).append("</td></tr>");
        rows.append("<tr><td>Coren</td><td>").append(escape(exam.getTechnicianCoren())).append("</td></tr>");

        if (exam.getExamType() == ExamType.TOXICOLOGICO_URINA && exam.getToxicologicalUrineExam() != null) {
            var urine = exam.getToxicologicalUrineExam();
            rows.append("<tr><td>Data da coleta</td><td>")
                    .append(urine.getCollectionDate() == null ? "—" : urine.getCollectionDate().toString())
                    .append("</td></tr>");
            rows.append("<tr><td>Hora da coleta</td><td>")
                    .append(urine.getCollectionTime() == null ? "—" : urine.getCollectionTime().toString())
                    .append("</td></tr>");
                rows.append("<tr><td>Temperatura</td><td>")
                    .append(urine.getTemperatureCelsius() == null ? "—" : urine.getTemperatureCelsius())
                    .append(" °C</td></tr>");
                rows.append("<tr><td>Medicamentos</td><td>")
                    .append(escape(urine.getMedications()))
                    .append("</td></tr>");
            rows.append("<tr><td>Resultado da urina</td><td>")
                    .append(escape(urine.getUrineResult() == null ? "—" : urine.getUrineResult().name()))
                    .append("</td></tr>");
                rows.append("<tr><td>Positivo para</td><td>")
                    .append(escape(urine.getPositiveFor()))
                    .append("</td></tr>");
            rows.append("<tr><td>Observação</td><td>")
                    .append(escape(urine.getObservation()))
                    .append("</td></tr>");
        }

        if (exam.getExamType() == ExamType.ETILOMETRO && exam.getBreathalyzerExam() != null) {
            var breathalyzer = exam.getBreathalyzerExam();
            rows.append("<tr><td>Data e hora do teste</td><td>")
                    .append(breathalyzerDateTime(breathalyzer.getPerformedAt()))
                    .append("</td></tr>");
            rows.append("<tr><td>Valor detectado</td><td>")
                    .append(escape(breathalyzerValue(breathalyzer.getDetectedValue())))
                    .append("</td></tr>");
            rows.append("<tr><td>Dispositivo</td><td>")
                    .append(escape(breathalyzerDevice(breathalyzer.getDeviceNumber())))
                    .append("</td></tr>");
                rows.append("<tr><td>Número do teste</td><td>")
                    .append(escape(breathalyzer.getTestNumber()))
                    .append("</td></tr>");
                rows.append("<tr><td>Ocorrências</td><td>")
                    .append(escape(breathalyzer.getOccurrences()))
                    .append("</td></tr>");
        }

        return rows.toString();
    }

    private String loadTemplate() {
        try (var inputStream = new ClassPathResource(TEMPLATE_PATH).getInputStream()) {
            String template = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            if (template.isBlank()) {
                throw new IllegalStateException("Template do PDF está vazio: " + TEMPLATE_PATH);
            }
            return template;
        } catch (IOException ex) {
            throw new IllegalStateException("Template do PDF não encontrado ou ilegível: " + TEMPLATE_PATH, ex);
        }
    }

    private void validateHtml(String html, ExamEntity exam) {
        boolean containsEmployeeName = containsEscaped(html, exam.getEmployeeName());
        boolean containsCompany = containsEscaped(html, exam.getCompanyName());
        boolean containsRegistration = html.contains("Registro")
            && (exam.getEmployeeRegistration() == null || exam.getEmployeeRegistration().isBlank()
            || containsEscaped(html, exam.getEmployeeRegistration()));
        boolean containsExaminer = containsEscaped(html, examinerSignatureName(exam));
        boolean containsResult = containsEscaped(html, exam.getFinalResult());

        LOGGER.info("PDF HTML length: {}", html.length());
        LOGGER.info("PDF HTML contains employee name: {}", containsEmployeeName);
        LOGGER.info("PDF HTML contains company: {}", containsCompany);
        LOGGER.info("PDF HTML contains registration: {}", containsRegistration);
        LOGGER.info("PDF HTML contains examiner: {}", containsExaminer);
        LOGGER.info("PDF HTML contains result: {}", containsResult);

        if (html.isBlank() || html.contains("${") || !containsEmployeeName || !containsCompany
                || !containsRegistration || !containsExaminer || !containsResult) {
            throw new IllegalStateException("HTML do PDF vazio, incompleto ou com placeholders não resolvidos para o exame "
                    + exam.getId());
        }
    }

    private void validatePdf(byte[] pdfBytes, ExamEntity exam) {
        if (pdfBytes.length < 5
                || !new String(pdfBytes, 0, 4, StandardCharsets.US_ASCII).equals("%PDF")) {
            throw new IllegalStateException("OpenHTMLToPDF não produziu um arquivo PDF válido para o exame "
                    + exam.getId());
        }

        try (var pdf = PDDocument.load(pdfBytes)) {
            if (pdf.getNumberOfPages() < 1) {
                throw new IllegalStateException("PDF do exame " + exam.getId() + " não contém páginas.");
            }
            String text = new PDFTextStripper().getText(pdf);
            requirePdfText(text, exam.getEmployeeName(), "nome do empregado", exam);
            requirePdfText(text, exam.getCompanyName(), "empresa", exam);
            requirePdfText(text, "Registro", "campo de registro", exam);
            if (exam.getEmployeeRegistration() != null && !exam.getEmployeeRegistration().isBlank()) {
                requirePdfText(text, exam.getEmployeeRegistration(), "registro", exam);
            }
            requirePdfText(text, examinerSignatureName(exam), "examinador", exam);
            requirePdfText(text, exam.getFinalResult(), "resultado", exam);
            requirePdfText(text, "ASSINATURA DO EMPREGADO", "assinatura do empregado", exam);
            requirePdfText(text, "ASSINATURA DO EXAMINADOR", "assinatura do examinador", exam);
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível validar o PDF do exame " + exam.getId(), ex);
        }
    }

    private void requirePdfText(String text, String expected, String field, ExamEntity exam) {
        if (expected == null || expected.isBlank() || !text.contains(expected)) {
            throw new IllegalStateException("PDF do exame " + exam.getId()
                    + " não contém texto válido para " + field + ".");
        }
    }

    private boolean containsEscaped(String html, String value) {
        return value != null && !value.isBlank() && html.contains(escape(value));
    }

    private String examinerSignatureName(ExamEntity exam) {
        if (exam.getToxicologicalUrineExam() != null
                && exam.getToxicologicalUrineExam().getExaminerSignatureName() != null
                && !exam.getToxicologicalUrineExam().getExaminerSignatureName().isBlank()) {
            return exam.getToxicologicalUrineExam().getExaminerSignatureName();
        }
        if (exam.getBreathalyzerExam() != null
                && exam.getBreathalyzerExam().getExaminerSignatureName() != null
                && !exam.getBreathalyzerExam().getExaminerSignatureName().isBlank()) {
            return exam.getBreathalyzerExam().getExaminerSignatureName();
        }
        return exam.getTechnicianName();
    }

    private String escape(String value) {
        if (value == null || value.isBlank()) {
            return "—";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private String formatDateTime(LocalDateTime value) {
        return value.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.forLanguageTag("pt-BR")));
    }

    private String breathalyzerDateTime(LocalDateTime value) {
        return value == null ? "—" : formatDateTime(value);
    }

    private String breathalyzerValue(Object value) {
        return value == null ? "—" : value.toString();
    }

    private String breathalyzerDevice(String value) {
        return value == null ? "—" : value;
    }
}
