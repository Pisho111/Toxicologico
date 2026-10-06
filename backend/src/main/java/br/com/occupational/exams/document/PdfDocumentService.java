package br.com.occupational.exams.document;

import br.com.occupational.exams.examination.ExamEntity;
import br.com.occupational.exams.examination.common.ExamType;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.core.io.ClassPathResource;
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
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, "");
            builder.toStream(outputStream);
            builder.run();
            return outputStream.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("Não foi possível gerar o PDF do exame " + exam.getId(), ex);
        }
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

        return template;
    }

    private String buildDetailsRows(ExamEntity exam) {
        StringBuilder rows = new StringBuilder();

        rows.append("<tr><th>Campo</th><th>Valor</th></tr>");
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
            rows.append("<tr><td>Resultado da urina</td><td>")
                    .append(escape(urine.getUrineResult() == null ? "—" : urine.getUrineResult().name()))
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
        }

        return rows.toString();
    }

    private String loadTemplate() {
        try {
            var resource = new ClassPathResource(TEMPLATE_PATH);
            if (!resource.exists()) {
                throw new IllegalStateException("Template do PDF não encontrado: " + TEMPLATE_PATH);
            }
            return new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível carregar o template do PDF.", ex);
        }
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
