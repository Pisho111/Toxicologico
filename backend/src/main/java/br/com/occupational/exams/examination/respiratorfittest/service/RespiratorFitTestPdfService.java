package br.com.occupational.exams.examination.respiratorfittest.service;

import br.com.occupational.exams.examination.common.service.PdfGenerationService;
import br.com.occupational.exams.examination.respiratorfittest.RespiratorFitTest;
import br.com.occupational.exams.examination.respiratorfittest.RespiratorTestResult;
import br.com.occupational.exams.examination.respiratorfittest.dto.RespiratorFitTestDataDTO;
import br.com.occupational.exams.examination.common.dto.ExaminationDetailDTO;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
public class RespiratorFitTestPdfService {

    private final PdfGenerationService pdfGenerationService;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy", new Locale("pt", "BR"));

    public RespiratorFitTestPdfService(PdfGenerationService pdfGenerationService) {
        this.pdfGenerationService = pdfGenerationService;
    }

    public byte[] generateExamPdf(RespiratorFitTest exam, ExaminationDetailDTO detail, RespiratorFitTestDataDTO data) {
        String html = buildExamHtml(exam, detail, data);
        return pdfGenerationService.generatePdf(html);
    }

    private String buildExamHtml(RespiratorFitTest exam, ExaminationDetailDTO detail, RespiratorFitTestDataDTO data) {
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
        html.append("<h1>ENSAIO DE VEDAÇÃO QUALITATIVO DE EPR</h1>");
        html.append("</div>");
        
        // Warning note
        html.append("<div class='warning-note'>");
        html.append("<strong>Observação:</strong> Não realizar o ensaio se o usuário estiver com pelos faciais (barba/cavanhaque).");
        html.append("</div>");
        
        // Identification
        html.append("<div class='section'>");
        html.append("<h2>Identificação</h2>");
        html.append("<table class='data-table'>");
        html.append("<tr><th>Nome</th><td>").append(escapeHtml(data.employeeName())).append("</td></tr>");
        html.append("<tr><th>R3</th><td>").append(escapeHtml(data.employeeR3())).append("</td></tr>");
        html.append("<tr><th>Data</th><td>").append(data.testDate() != null ? data.testDate().format(DATE_FORMATTER) : "").append("</td></tr>");
        html.append("<tr><th>Ramal</th><td>").append(escapeHtml(data.extension())).append("</td></tr>");
        html.append("<tr><th>Sinal/Setor</th><td>").append(escapeHtml(data.sectorSignal())).append("</td></tr>");
        html.append("<tr><th>Função</th><td>").append(escapeHtml(data.function())).append("</td></tr>");
        html.append("</table>");
        html.append("</div>");
        
        // Sensitive test type
        html.append("<div class='section'>");
        html.append("<h2>Tipo de Teste Sensitivo</h2>");
        html.append("<table class='data-table'>");
        html.append("<tr><th>Tipo</th><td>").append(escapeHtml(data.sensitiveTestType().name())).append("</td></tr>");
        if (data.sensitiveTestType().name().equals("OUTRO") && data.sensitiveTestOtherDescription() != null) {
            html.append("<tr><th>Outro(s) - Descrição</th><td>").append(escapeHtml(data.sensitiveTestOtherDescription())).append("</td></tr>");
        }
        html.append("</table>");
        html.append("</div>");
        
        // Respirator info
        html.append("<div class='section'>");
        html.append("<h2>Respirador</h2>");
        html.append("<table class='data-table'>");
        html.append("<tr><th>Avaliado / Sem válvula de exalação</th><td>").append(data.respiratorEvaluatedWithoutValve() ? "Sim" : "Não").append("</td></tr>");
        html.append("<tr><th>Modelo</th><td>").append(escapeHtml(data.respiratorModel())).append("</td></tr>");
        html.append("<tr><th>C.A.</th><td>").append(escapeHtml(data.respiratorCa())).append("</td></tr>");
        html.append("</table>");
        html.append("</div>");
        
        // Type and Size
        html.append("<div class='section'>");
        html.append("<h2>Tipo e Tamanho</h2>");
        html.append("<table class='data-table'>");
        html.append("<tr><th>Tipo</th><td>").append(escapeHtml(data.respiratorType().name())).append("</td></tr>");
        html.append("<tr><th>Tamanho</th><td>").append(escapeHtml(data.respiratorSize().name())).append("</td></tr>");
        html.append("</table>");
        html.append("</div>");
        
        // Filters
        html.append("<div class='section'>");
        html.append("<h2>Filtros Utilizados</h2>");
        html.append("<table class='data-table'>");
        html.append("<tr><th></th><th>Modelo</th><th>C.A.</th><th>Data Indicada</th></tr>");
        html.append("<tr><th>Filtro 1</th><td>").append(escapeHtml(data.filter1Model())).append("</td><td>").append(escapeHtml(data.filter1Ca())).append("</td><td>").append(data.filter1IndicatedDate() != null ? data.filter1IndicatedDate().format(DATE_FORMATTER) : "").append("</td></tr>");
        html.append("<tr><th>Filtro 2</th><td>").append(escapeHtml(data.filter2Model())).append("</td><td>").append(escapeHtml(data.filter2Ca())).append("</td><td>").append(data.filter2IndicatedDate() != null ? data.filter2IndicatedDate().format(DATE_FORMATTER) : "").append("</td></tr>");
        html.append("</table>");
        html.append("</div>");
        
        // Pump count
        html.append("<div class='section'>");
        html.append("<h2>Número de Bombeadas</h2>");
        html.append("<p>").append(data.pumpCount() != null ? data.pumpCount().toString() : "").append("</p>");
        html.append("</div>");
        
        // Vision correction
        html.append("<div class='section'>");
        html.append("<h2>Correção de Visão</h2>");
        html.append("<p>").append(escapeHtml(data.visionCorrection().name())).append("</p>");
        html.append("</div>");
        
        // Seal tests
        html.append("<div class='section'>");
        html.append("<h2>Teste Qualitativo de Vedação da Máscara</h2>");
        html.append("<table class='data-table'>");
        html.append("<tr><th>Teste de pressão positiva</th><td class='result-").append(data.positivePressureTest().name().toLowerCase()).append("'>").append(escapeHtml(data.positivePressureTest().name())).append("</td></tr>");
        html.append("<tr><th>Teste de pressão negativa</th><td class='result-").append(data.negativePressureTest().name().toLowerCase()).append("'>").append(escapeHtml(data.negativePressureTest().name())).append("</td></tr>");
        html.append("</table>");
        html.append("</div>");
        
        // Test result
        html.append("<div class='section'>");
        html.append("<h2>Resultado do Teste</h2>");
        html.append("<table class='data-table'>");
        html.append("<tr><th>Resultado</th><td class='result-").append(data.testResult().name().toLowerCase()).append("'>").append(escapeHtml(data.testResult().name())).append("</td></tr>");
        html.append("</table>");
        html.append("</div>");
        
        // Exercises
        html.append("<div class='section'>");
        html.append("<h2>Exercícios do Ensaio</h2>");
        html.append("<table class='data-table exercises-table'>");
        html.append("<tr><th>Exercício</th><th>Realizado</th></tr>");
        html.append("<tr><td>1. Respirar normalmente</td><td class='center'>").append(data.exercise1NormalBreathing() ? "SIM" : "NÃO").append("</td></tr>");
        html.append("<tr><td>2. Respirar profundamente</td><td class='center'>").append(data.exercise2DeepBreathing() ? "SIM" : "NÃO").append("</td></tr>");
        html.append("<tr><td>3. Mover a cabeça de um lado para outro</td><td class='center'>").append(data.exercise3HeadSideToSide() ? "SIM" : "NÃO").append("</td></tr>");
        html.append("<tr><td>4. Mover a cabeça para cima e para baixo</td><td class='center'>").append(data.exercise4HeadUpDown() ? "SIM" : "NÃO").append("</td></tr>");
        html.append("<tr><td>5. Ler um texto</td><td class='center'>").append(data.exercise5ReadText() ? "SIM" : "NÃO").append("</td></tr>");
        html.append("<tr><td>6. Circular lentamente no mesmo lugar</td><td class='center'>").append(data.exercise6WalkInPlace() ? "SIM" : "NÃO").append("</td></tr>");
        html.append("<tr><td>7. Respirar normalmente</td><td class='center'>").append(data.exercise7NormalBreathingAgain() ? "SIM" : "NÃO").append("</td></tr>");
        html.append("</table>");
        html.append("</div>");
        
        // Comments and risk agents
        html.append("<div class='section'>");
        html.append("<h2>Comentários</h2>");
        html.append("<p>").append(escapeHtml(data.comments())).append("</p>");
        html.append("</div>");
        
        html.append("<div class='section'>");
        html.append("<h2>Agentes de Risco que o Empregado Mencionou Estar Exposto</h2>");
        html.append("<p>").append(escapeHtml(data.riskAgents())).append("</p>");
        html.append("</div>");
        
        // Respirator usage
        html.append("<div class='section'>");
        html.append("<h2>Uso do Respirador</h2>");
        html.append("<table class='data-table'>");
        html.append("<tr><th>Horas por dia</th><td>").append(data.usageHoursPerDay() != null ? data.usageHoursPerDay().toString() : "").append("</td></tr>");
        html.append("<tr><th>Dias por semana</th><td>").append(data.usageDaysPerWeek() != null ? data.usageDaysPerWeek().toString() : "").append("</td></tr>");
        html.append("</table>");
        html.append("</div>");
        
        // Physical effort
        html.append("<div class='section'>");
        html.append("<h2>Esforço Físico</h2>");
        html.append("<p>O empregado realizará esforços físicos de levantamento de pesos maiores que 17 kg durante o uso da máscara?</p>");
        html.append("<p><strong>").append(data.physicalEffortOver17kg() ? "SIM" : "NÃO").append("</strong></p>");
        html.append("</div>");
        
        // Respirator acceptance
        html.append("<div class='section'>");
        html.append("<h2>Aceitação do Respirador pelo Empregado</h2>");
        html.append("<table class='data-table'>");
        html.append("<tr><th>Resultado</th><td class='result-").append(data.respiratorAcceptance().name().toLowerCase()).append("'>").append(escapeHtml(data.respiratorAcceptance().name())).append("</td></tr>");
        html.append("<tr><th>Nome do operador do ensaio</th><td>").append(escapeHtml(data.testOperatorName())).append("</td></tr>");
        html.append("<tr><th>Matrícula</th><td>").append(escapeHtml(data.testOperatorRegistration())).append("</td></tr>");
        html.append("</table>");
        html.append("<div class='signature-section'>");
        html.append("<table class='signature-table'>");
        html.append("<tr><td class='signature-line'></td></tr>");
        html.append("<tr><td>Assinatura do empregado</td></tr>");
        html.append("</table>");
        html.append("</div>");
        html.append("</div>");
        
        // Adaptation after 7 days
        if (data.adaptationApproved() != null) {
            html.append("<div class='section adaptation-section'>");
            html.append("<h2>ADAPTAÇÃO DO EMPREGADO AO RESPIRADOR (AVALIAÇÃO APÓS 7 DIAS DE USO)</h2>");
            html.append("<table class='data-table'>");
            html.append("<tr><th>Resultado</th><td class='result-").append(data.adaptationApproved() ? "aprovado" : "reprovado").append("'>").append(data.adaptationApproved() ? "Aprovado" : "Reprovado").append("</td></tr>");
            html.append("<tr><th>Data</th><td>").append(data.adaptationDate() != null ? data.adaptationDate().format(DATE_FORMATTER) : "").append("</td></tr>");
            html.append("</table>");
            html.append("<div class='signature-section'>");
            html.append("<table class='signature-table'>");
            html.append("<tr><td class='signature-line'></td></tr>");
            html.append("<tr><td>Assinatura</td></tr>");
            html.append("</table>");
            html.append("</div>");
            html.append("</div>");
        }
        
        // Medical evaluation
        html.append("<div class='section medical-section'>");
        html.append("<h2>AVALIAÇÃO MÉDICA — USO DE RESPIRADORES</h2>");
        
        html.append("<h3>Condições de Saúde</h3>");
        html.append("<table class='data-table'>");
        html.append("<tr><th>Deformidades faciais</th><td class='center'>").append(data.medicalFacialDeformities() ? "SIM" : "NÃO").append("</td></tr>");
        html.append("<tr><th>Doenças pulmonares</th><td class='center'>").append(data.medicalPulmonaryDiseases() ? "SIM" : "NÃO").append("</td></tr>");
        html.append("<tr><th>Doenças cardiovasculares</th><td class='center'>").append(data.medicalCardiovascularDiseases() ? "SIM" : "NÃO").append("</td></tr>");
        html.append("<tr><th>Doenças neurológicas</th><td class='center'>").append(data.medicalNeurologicalDiseases() ? "SIM" : "NÃO").append("</td></tr>");
        html.append("<tr><th>Alterações psiquiátricas</th><td class='center'>").append(data.medicalPsychiatricConditions() ? "SIM" : "NÃO").append("</td></tr>");
        html.append("<tr><th>Outro(s)</th><td class='center'>").append(data.medicalOtherConditions() ? "SIM" : "NÃO").append("</td></tr>");
        if (data.medicalOtherConditions() && data.medicalOtherDescription() != null) {
            html.append("<tr><th>Descrição</th><td>").append(escapeHtml(data.medicalOtherDescription())).append("</td></tr>");
        }
        html.append("</table>");
        
        // Spirometry
        html.append("<h3>Espirometria</h3>");
        html.append("<table class='data-table'>");
        html.append("<tr><th>Realizou espirometria?</th><td class='center'>").append(data.spirometryPerformed() ? "SIM" : "NÃO").append("</td></tr>");
        if (data.spirometryPerformed()) {
            html.append("<tr><th>Data</th><td>").append(data.spirometryDate() != null ? data.spirometryDate().format(DATE_FORMATTER) : "").append("</td></tr>");
            html.append("<tr><th>Resultado</th><td class='result-").append(data.spirometryResult() != null ? data.spirometryResult().name().toLowerCase() : "").append("'>").append(data.spirometryResult() != null ? escapeHtml(data.spirometryResult().name()) : "").append("</td></tr>");
            html.append("<tr><th>Descrição</th><td>").append(escapeHtml(data.spirometryDescription())).append("</td></tr>");
        }
        html.append("</table>");
        
        // Medical evaluation result
        html.append("<h3>Resultado da Avaliação Médica</h3>");
        html.append("<table class='data-table'>");
        String[] medicalResults = {
            "Empregado está liberado sem restrições ao uso de máscara.",
            "Empregado está liberado para o uso da máscara com restrições à realização de esforços físicos.",
            "O empregado apresenta no momento restrições ao uso da máscara. Tipo de restrição: " + escapeHtml(data.medicalRestrictionType()),
            "O empregado possui contraindicações definitivas para o uso da máscara."
        };
        int resultIndex = data.medicalEvaluationResult() != null ? data.medicalEvaluationResult() - 1 : -1;
        if (resultIndex >= 0 && resultIndex < medicalResults.length) {
            html.append("<tr><th>Resultado</th><td>").append(medicalResults[resultIndex]).append("</td></tr>");
        } else {
            html.append("<tr><th>Resultado</th><td>Não informado</td></tr>");
        }
        html.append("<tr><th>Data do próximo teste</th><td>").append(data.nextTestDate() != null ? data.nextTestDate().format(DATE_FORMATTER) : "").append("</td></tr>");
        html.append("<tr><th>Data da próxima espirometria</th><td>").append(data.nextSpirometryDate() != null ? data.nextSpirometryDate().format(DATE_FORMATTER) : "").append("</td></tr>");
        html.append("<tr><th>Cidade</th><td>").append(escapeHtml(data.medicalEvaluationCity())).append("</td></tr>");
        html.append("<tr><th>Data</th><td>").append(data.medicalEvaluationDate() != null ? data.medicalEvaluationDate().format(DATE_FORMATTER) : "").append("</td></tr>");
        html.append("</table>");
        
        html.append("<div class='signature-section'>");
        html.append("<table class='signature-table'>");
        html.append("<tr><td class='signature-line'></td></tr>");
        html.append("<tr><td>Assinatura/carimbo do médico</td></tr>");
        html.append("</table>");
        html.append("</div>");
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

    private String commonStyles() {
        return """
            * { font-family: Arial, Helvetica, sans-serif; margin: 0; padding: 0; box-sizing: border-box; }
            body { font-size: 10px; line-height: 1.3; color: #000; padding: 15px; }
            .header { text-align: center; margin-bottom: 15px; border-bottom: 2px solid #000; padding-bottom: 8px; }
            .header h1 { font-size: 16px; font-weight: bold; margin: 0; }
            .warning-note { background: #fff3cd; border: 1px solid #ffc107; padding: 8px; margin-bottom: 15px; font-size: 10px; }
            .section { margin-bottom: 12px; page-break-inside: avoid; }
            .section h2 { font-size: 11px; font-weight: bold; border-bottom: 1px solid #000; padding-bottom: 2px; margin-bottom: 6px; }
            .section h3 { font-size: 10px; font-weight: bold; margin: 8px 0 4px; }
            .data-table { width: 100%; border-collapse: collapse; margin-top: 4px; font-size: 10px; }
            .data-table th { width: 35%; font-weight: bold; text-align: left; padding: 3px 6px; border: 1px solid #ccc; background: #f5f5f5; }
            .data-table td { padding: 3px 6px; border: 1px solid #ccc; }
            .exercises-table th { width: 80%; }
            .center { text-align: center; }
            .result-satisfactorio, .result-aprovado, .result-normal { color: green; font-weight: bold; }
            .result-deficiente, .result-reprovado, .result-anormal { color: red; font-weight: bold; }
            .result-na { color: #666; }
            .consent-text { text-align: justify; }
            .consent-text p { margin-bottom: 8px; }
            .signature-section { margin-top: 20px; }
            .signature-table { width: 100%; }
            .signature-line { border-top: 1px solid #000; height: 30px; }
            .footer-redundancy { margin-top: 20px; padding-top: 10px; border-top: 1px dashed #999; font-size: 9px; }
            .footer-redundancy h3 { font-size: 10px; margin-bottom: 6px; }
            .adaptation-section { border: 2px solid #000; padding: 10px; margin-top: 15px; }
            .medical-section { border: 2px solid #000; padding: 10px; margin-top: 15px; }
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
