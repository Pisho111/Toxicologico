package br.com.occupational.exams.examination.toxicological.service;

import br.com.occupational.exams.examination.common.service.PdfGenerationService;
import br.com.occupational.exams.examination.toxicological.ToxicologicalExam;
import br.com.occupational.exams.examination.toxicological.ToxicologicalConsent;
import br.com.occupational.exams.examination.toxicological.dto.ToxicologicalExamDataDTO;
import br.com.occupational.exams.examination.toxicological.dto.ToxicologicalConsentDTO;
import br.com.occupational.exams.examination.common.dto.ExaminationDetailDTO;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
public class ToxicologicalPdfService {

    private final PdfGenerationService pdfGenerationService;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy", new Locale("pt", "BR"));
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public ToxicologicalPdfService(PdfGenerationService pdfGenerationService) {
        this.pdfGenerationService = pdfGenerationService;
    }

    public byte[] generateExamPdf(ToxicologicalExam exam, ExaminationDetailDTO detail, ToxicologicalExamDataDTO data) {
        String html = buildExamHtml(exam, detail, data);
        return pdfGenerationService.generatePdf(html);
    }

    public byte[] generateConsentPdf(ToxicologicalExam exam, ExaminationDetailDTO detail, ToxicologicalConsentDTO consent) {
        String html = buildConsentHtml(exam, detail, consent);
        return pdfGenerationService.generatePdf(html);
    }

    private String buildExamHtml(ToxicologicalExam exam, ExaminationDetailDTO detail, ToxicologicalExamDataDTO data) {
        StringBuilder html = new StringBuilder();
        
        html.append("<!DOCTYPE html>");
        html.append("<html lang='pt-BR'>");
        html.append("<head>");
        html.append("<meta charset='UTF-8'>");
        html.append("<style>");
        html.append(commonStyles());
        html.append("</style>");
        html.append("</head>");
        html.append("<body>");
        
        // Header
        html.append("<div class='header'>");
        html.append("<h1>TESTE TOXICOLÓGICO (URINA)</h1>");
        html.append("</div>");
        
        // Examiner info
        html.append("<div class='section'>");
        html.append("<h2>Dados do Examinador</h2>");
        html.append("<table class='data-table'>");
        html.append("<tr><th>Nome do examinador</th><td>").append(escapeHtml(data.collectorName())).append("</td></tr>");
        html.append("<tr><th>Registro COREN</th><td>").append(escapeHtml(data.collectorCoren())).append("</td></tr>");
        html.append("</table>");
        html.append("</div>");
        
        // Exam info
        html.append("<div class='section'>");
        html.append("<h2>Dados do Exame</h2>");
        html.append("<table class='data-table'>");
        html.append("<tr><th>Motivo do teste</th><td>").append(escapeHtml(detail.motive().name())).append("</td></tr>");
        html.append("<tr><th>Data da coleta</th><td>").append(data.collectionDate() != null ? data.collectionDate().format(DATE_FORMATTER) : "").append("</td></tr>");
        html.append("<tr><th>Hora da coleta</th><td>").append(data.collectionTime() != null ? data.collectionTime().format(TIME_FORMATTER) : "").append("</td></tr>");
        html.append("<tr><th>Temperatura da urina (°C)</th><td>").append(data.urineTemperature() != null ? data.urineTemperature().toString() : "").append("</td></tr>");
        html.append("<tr><th>Medicamentos que faz uso</th><td>").append(escapeHtml(data.medications())).append("</td></tr>");
        html.append("</table>");
        html.append("</div>");
        
        // Results
        html.append("<div class='section'>");
        html.append("<h2>Resultados</h2>");
        html.append("<table class='data-table'>");
        html.append("<tr><th>Resultado do teste de urina</th><td class='result-").append(data.testResult().name().toLowerCase()).append("'>").append(escapeHtml(data.testResult().name())).append("</td></tr>");
        if (data.testResult().name().equals("POSITIVO") && data.positiveSubstances() != null && !data.positiveSubstances().isBlank()) {
            html.append("<tr><th>Positivo para</th><td>").append(escapeHtml(data.positiveSubstances())).append("</td></tr>");
        }
        html.append("<tr><th>Resultado final</th><td class='result-").append(data.finalResult().name().toLowerCase()).append("'>").append(escapeHtml(data.finalResult().name())).append("</td></tr>");
        html.append("</table>");
        html.append("</div>");
        
        // Observations
        if (detail.observations() != null && !detail.observations().isBlank()) {
            html.append("<div class='section'>");
            html.append("<h2>Observações</h2>");
            html.append("<p>").append(escapeHtml(detail.observations())).append("</p>");
            html.append("</div>");
        }
        
        // Signature
        html.append("<div class='section signature-section'>");
        html.append("<h2>Assinatura</h2>");
        html.append("<table class='signature-table'>");
        html.append("<tr><td class='signature-line'></td><td class='signature-line'></td></tr>");
        html.append("<tr><td>Assinatura do examinador</td><td>Data: ").append(data.signatureDate() != null ? data.signatureDate().format(DATE_FORMATTER) : "___/___/______").append("</td></tr>");
        html.append("</table>");
        html.append("</div>");
        
        // Footer with identification redundancy
        html.append("<div class='footer-redundancy'>");
        html.append("<h3>Identificação para Fins de Arquivo (Redundância)</h3>");
        html.append("<table class='data-table'>");
        if (detail.employeeSnapshot() != null) {
            var emp = detail.employeeSnapshot();
            html.append("<tr><th>Nome do Empregado</th><td>").append(escapeHtml(emp.fullName())).append("</td></tr>");
            html.append("<tr><th>CPF</th><td>").append(escapeHtml(emp.cpf())).append("</td></tr>");
            html.append("<tr><th>Matrícula</th><td>").append(escapeHtml(emp.registration())).append("</td></tr>");
            html.append("<tr><th>Empresa</th><td>").append(escapeHtml(emp.companyName())).append("</td></tr>");
            html.append("<tr><th>Área</th><td>").append(escapeHtml(emp.area())).append("</td></tr>");
            html.append("<tr><th>Setor</th><td>").append(escapeHtml(emp.sector())).append("</td></tr>");
            html.append("<tr><th>Função</th><td>").append(escapeHtml(emp.position())).append("</td></tr>");
        }
        if (detail.technicianSnapshot() != null) {
            var tech = detail.technicianSnapshot();
            html.append("<tr><th>Técnico Responsável</th><td>").append(escapeHtml(tech.name())).append("</td></tr>");
            html.append("<tr><th>COREN</th><td>").append(escapeHtml(tech.coren())).append("</td></tr>");
        }
        if (detail.companySnapshot() != null) {
            html.append("<tr><th>Empresa Contratante</th><td>").append(escapeHtml(detail.companySnapshot().name())).append("</td></tr>");
        }
        html.append("</table>");
        html.append("</div>");
        
        html.append("</body>");
        html.append("</html>");
        
        return html.toString();
    }

    private String buildConsentHtml(ToxicologicalExam exam, ExaminationDetailDTO detail, ToxicologicalConsentDTO consent) {
        StringBuilder html = new StringBuilder();
        
        html.append("<!DOCTYPE html>");
        html.append("<html lang='pt-BR'>");
        html.append("<head>");
        html.append("<meta charset='UTF-8'>");
        html.append("<style>");
        html.append(commonStyles());
        html.append("</style>");
        html.append("</head>");
        html.append("<body>");
        
        // Header
        html.append("<div class='header'>");
        html.append("<h1>TESTE TOXICOLÓGICO (URINA)</h1>");
        html.append("<h2>TERMO DE ANUÊNCIA</h2>");
        html.append("</div>");
        
        // Employee identification
        html.append("<div class='section'>");
        html.append("<h2>Identificação do Colaborador/Terceiro</h2>");
        html.append("<table class='data-table'>");
        html.append("<tr><th>Nome completo</th><td>").append(escapeHtml(consent.employeeFullName())).append("</td></tr>");
        html.append("<tr><th>Data de nascimento</th><td>").append(consent.employeeBirthDate() != null ? consent.employeeBirthDate().format(DATE_FORMATTER) : "").append("</td></tr>");
        html.append("<tr><th>Empresa</th><td>").append(escapeHtml(consent.employeeCompany())).append("</td></tr>");
        html.append("<tr><th>Registro AC</th><td>").append(escapeHtml(consent.employeeRegistration())).append("</td></tr>");
        html.append("<tr><th>Contato</th><td>").append(escapeHtml(consent.employeeContact())).append("</td></tr>");
        html.append("</table>");
        html.append("</div>");
        
        // Consent text
        html.append("<div class='section consent-text'>");
        html.append("<h3>Termo de Autorização para Coleta de Urina para Análise Toxicológica</h3>");
        html.append("<p>").append(escapeHtml(consent.consentText())).append("</p>");
        html.append("</div>");
        
        // Signature
        html.append("<div class='section signature-section'>");
        html.append("<table class='signature-table'>");
        html.append("<tr><td class='signature-line'></td></tr>");
        html.append("<tr><td>Assinatura do colaborador ou terceiro</td></tr>");
        html.append("<tr><td>Data: ").append(consent.signatureDate() != null ? consent.signatureDate().format(DATE_FORMATTER) : "___/___/______").append("</td></tr>");
        html.append("</table>");
        html.append("</div>");
        
        // Footer redundancy
        html.append("<div class='footer-redundancy'>");
        html.append("<h3>Identificação para Fins de Arquivo</h3>");
        html.append("<p>Exame ID: ").append(exam.getId()).append("</p>");
        html.append("</div>");
        
        html.append("</body>");
        html.append("</html>");
        
        return html.toString();
    }

    private String commonStyles() {
        return """
            * { font-family: Arial, Helvetica, sans-serif; margin: 0; padding: 0; box-sizing: border-box; }
            body { font-size: 11px; line-height: 1.4; color: #000; padding: 20px; }
            .header { text-align: center; margin-bottom: 20px; border-bottom: 2px solid #000; padding-bottom: 10px; }
            .header h1 { font-size: 18px; font-weight: bold; margin: 0; }
            .header h2 { font-size: 14px; font-weight: normal; margin: 5px 0 0; }
            .section { margin-bottom: 15px; page-break-inside: avoid; }
            .section h2 { font-size: 12px; font-weight: bold; border-bottom: 1px solid #000; padding-bottom: 3px; margin-bottom: 8px; }
            .section h3 { font-size: 11px; font-weight: bold; margin-bottom: 5px; }
            .data-table { width: 100%; border-collapse: collapse; margin-top: 5px; }
            .data-table th { width: 35%; font-weight: bold; text-align: left; padding: 4px 8px; border: 1px solid #ccc; background: #f5f5f5; }
            .data-table td { padding: 4px 8px; border: 1px solid #ccc; }
            .result-negativo { color: green; font-weight: bold; }
            .result-positivo { color: red; font-weight: bold; }
            .result-apto { color: green; font-weight: bold; }
            .result-inapto { color: red; font-weight: bold; }
            .consent-text { text-align: justify; }
            .consent-text p { margin-bottom: 10px; }
            .signature-section { margin-top: 30px; }
            .signature-table { width: 100%; }
            .signature-line { border-top: 1px solid #000; height: 40px; }
            .footer-redundancy { margin-top: 30px; padding-top: 15px; border-top: 1px dashed #999; font-size: 10px; }
            .footer-redundancy h3 { font-size: 11px; margin-bottom: 8px; }
            @media print { body { padding: 0; } }
            """;
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&")
                   .replace("<", "<")
                   .replace(">", ">")
                   .replace("\"", "&quot;")
                   .replace("'", "'");
    }
}
