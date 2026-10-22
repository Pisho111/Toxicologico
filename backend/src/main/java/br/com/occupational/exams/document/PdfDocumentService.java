package br.com.occupational.exams.document;

import br.com.occupational.exams.attendance.AttendanceEntity;
import br.com.occupational.exams.comfortsurvey.HearingProtectorComfortSurveyEntity;
import br.com.occupational.exams.comfortsurvey.ComfortSurveyOptions;
import br.com.occupational.exams.examination.ExamEntity;
import br.com.occupational.exams.examination.common.ExamType;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.core.io.ClassPathResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class PdfDocumentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PdfDocumentService.class);
    private static final String TEMPLATES_DIR = "templates/pdf/";
    private static final DateTimeFormatter DATE_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.forLanguageTag("pt-BR"));
    private static final DateTimeFormatter DATE_TIME_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.forLanguageTag("pt-BR"));
    private static final DateTimeFormatter TIME_BR = DateTimeFormatter.ofPattern("HH:mm", Locale.forLanguageTag("pt-BR"));
    private static final String TOXICOLOGICAL_CONSENT_TEXT = "Estou ciente, concordo e autorizo ser submetido na presente data aos procedimentos e medidas descritas no Programa de Conscientização do Uso de Álcool e Drogas, de acordo com a NTA 24-0065, manifestando livremente minha vontade em realizar o procedimento para coleta de urina para análise toxicológica por meio da assinatura do presente termo.";
    private static final String BREATHALYZER_CONSENT_TEXT = "Estou ciente, concordo e autorizo ser submetido na presente data aos procedimentos e medidas descritas no Programa de Conscientização do Uso de Álcool e Drogas, de acordo com a NTA 24-0065, manifestando livremente minha vontade em realizar o teste do etilômetro por meio da assinatura do presente termo.";

    private final DocumentRepository documentRepository;

    public PdfDocumentService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    // ==================== EXAMES ====================

    @Transactional
    public DocumentEntity generateForExam(ExamEntity exam) {
        if (exam == null || exam.getId() == null) {
            throw new IllegalArgumentException("Exame obrigatório para gerar documento PDF.");
        }

        byte[] merged = renderExamPdf(exam);

        var document = documentRepository.findByExamIdAndDocumentType(exam.getId(), DocumentType.EXAM_REPORT)
                .orElseGet(DocumentEntity::new);
        document.setExam(exam);
        document.setDocumentType(DocumentType.EXAM_REPORT);
        document.setFileName(examFileName(exam));
        document.setContentType("application/pdf");
        document.setContent(merged);
        return documentRepository.save(document);
    }

    byte[] renderExamPdf(ExamEntity exam) {
        List<byte[]> sheets = renderExamSheets(exam);
        byte[] merged = merge(sheets, "exame " + exam.getId());
        validateExamPdf(merged, exam);
        return merged;
    }

    /**
     * PDF de atendimento gerado on-demand (nao persistido — a ficha nao versiona documento).
     */
    public byte[] renderAttendancePdf(AttendanceEntity attendance) {
        String html = buildAttendanceHtml(attendance);
        byte[] pdf = renderSheet(html, "atendimento " + attendance.getId());
        validateAttendancePdf(pdf, attendance);
        return pdf;
    }

    public byte[] renderComfortSurveyPdf(HearingProtectorComfortSurveyEntity survey) {
        byte[] pdf = renderSheet(buildComfortSurveyHtml(survey), "pesquisa de conforto " + survey.getId());
        validateComfortSurveyPdf(pdf, survey);
        return pdf;
    }

    private String buildComfortSurveyHtml(HearingProtectorComfortSurveyEntity survey) {
        Map<String, String> values = newValues();
        values.put("employeeName", text(survey.getEmployeeNameSnapshot()));
        values.put("employeeRegistration", text(survey.getEmployeeRegistrationSnapshot()));
        values.put("surveyDate", text(DATE_BR.format(survey.getSurveyDate())));
        values.put("responsibleName", text(survey.getUpdatedByNameSnapshot()));
        values.put("imageThreeMPlug", protectorImage("3M_Plug.png"));
        values.put("imageThreeMHelmet", protectorImage("3M_CAP.png"));
        values.put("imageMsaMuff", protectorImage("MSA_ABAFADOR.png"));
        values.put("imageThreeMHeadset", protectorImage("3M_ABAFADOR.png"));
        values.put("imageMsaHeadset", protectorImage("MSA_CAP.png"));
        values.put("protectorThreeMPlug", checkbox(survey.getProtectorModel() == ComfortSurveyOptions.ProtectorModel.THREE_M_PLUG));
        values.put("protectorThreeMHelmet", checkbox(survey.getProtectorModel() == ComfortSurveyOptions.ProtectorModel.THREE_M_HELMET_MUFF));
        values.put("protectorMsaMuff", checkbox(survey.getProtectorModel() == ComfortSurveyOptions.ProtectorModel.MSA_MUFF));
        values.put("protectorThreeMHeadset", checkbox(survey.getProtectorModel() == ComfortSurveyOptions.ProtectorModel.THREE_M_HEADSET));
        values.put("protectorMsaHeadset", checkbox(survey.getProtectorModel() == ComfortSurveyOptions.ProtectorModel.MSA_HEADSET));
        values.put("comfortComfortable", checkbox(survey.getComfortAnswer() == ComfortSurveyOptions.ComfortAnswer.COMFORTABLE));
        values.put("comfortRegular", checkbox(survey.getComfortAnswer() == ComfortSurveyOptions.ComfortAnswer.REGULAR));
        values.put("comfortUncomfortable", checkbox(survey.getComfortAnswer() == ComfortSurveyOptions.ComfortAnswer.UNCOMFORTABLE));
        values.put("comfortVeryUncomfortable", checkbox(survey.getComfortAnswer() == ComfortSurveyOptions.ComfortAnswer.VERY_UNCOMFORTABLE));
        values.put("fitFirm", checkbox(survey.getFitAnswer() == ComfortSurveyOptions.FitAnswer.FIRM));
        values.put("fitLoose", checkbox(survey.getFitAnswer() == ComfortSurveyOptions.FitAnswer.LOOSE));
        values.put("fitTight", checkbox(survey.getFitAnswer() == ComfortSurveyOptions.FitAnswer.TOO_TIGHT));
        values.put("fitItchy", checkbox(survey.getFitAnswer() == ComfortSurveyOptions.FitAnswer.ITCHY_HOT_SWEATY));
        values.put("dayYes", checkbox(survey.getAllDayAnswer() == ComfortSurveyOptions.AllDayAnswer.YES));
        values.put("daySometimes", checkbox(survey.getAllDayAnswer() == ComfortSurveyOptions.AllDayAnswer.SOMETIMES));
        values.put("dayNo", checkbox(survey.getAllDayAnswer() == ComfortSurveyOptions.AllDayAnswer.NO));
        values.put("hearingYes", checkbox(survey.getHearingAnswer() == ComfortSurveyOptions.HearingAnswer.YES_PERFECTLY));
        values.put("hearingSome", checkbox(survey.getHearingAnswer() == ComfortSurveyOptions.HearingAnswer.SOME_DIFFICULTY));
        values.put("hearingRemove", checkbox(survey.getHearingAnswer() == ComfortSurveyOptions.HearingAnswer.NEED_TO_REMOVE));
        values.put("discomfortNone", checkbox(survey.getDiscomfortAnswer() == ComfortSurveyOptions.DiscomfortAnswer.NONE));
        values.put("discomfortPressure", checkbox(survey.getDiscomfortAnswer() == ComfortSurveyOptions.DiscomfortAnswer.PRESSURE));
        values.put("discomfortHeat", checkbox(survey.getDiscomfortAnswer() == ComfortSurveyOptions.DiscomfortAnswer.HEAT_OR_SWEAT));
        values.put("discomfortWeight", checkbox(survey.getDiscomfortAnswer() == ComfortSurveyOptions.DiscomfortAnswer.WEIGHT));
        values.put("discomfortSize", checkbox(survey.getDiscomfortAnswer() == ComfortSurveyOptions.DiscomfortAnswer.SIZE_OR_FIT));
        values.put("discomfortMovement", checkbox(survey.getDiscomfortAnswer() == ComfortSurveyOptions.DiscomfortAnswer.MOVEMENT));
        values.put("discomfortOtherPpe", checkbox(survey.getDiscomfortAnswer() == ComfortSurveyOptions.DiscomfortAnswer.OTHER_PPE));
        values.put("discomfortCommunication", checkbox(survey.getDiscomfortAnswer() == ComfortSurveyOptions.DiscomfortAnswer.COMMUNICATION));
        values.put("discomfortOther", checkbox(survey.getDiscomfortAnswer() == ComfortSurveyOptions.DiscomfortAnswer.OTHER));
        values.put("discomfortOtherText", text(survey.getDiscomfortOther()));
        values.put("comments", text(survey.getComments()).replace("\n", "<br/>"));
        return applyTemplate("hearing-protector-comfort-survey.html", values);
    }

    private List<byte[]> renderExamSheets(ExamEntity exam) {
        List<byte[]> sheets = new ArrayList<>();
        switch (exam.getExamType()) {
            case TOXICOLOGICO_URINA -> {
                sheets.add(renderSheet(buildConsentHtml(exam, "Teste Toxicológico (Urina)", TOXICOLOGICAL_CONSENT_TEXT), "anuencia tox " + exam.getId()));
                sheets.add(renderSheet(buildToxicologicalHtml(exam), "toxicologico " + exam.getId()));
            }
            case ETILOMETRO -> {
                sheets.add(renderSheet(buildConsentHtml(exam, "Teste Etilômetro (Bafômetro)", BREATHALYZER_CONSENT_TEXT), "anuencia etilo " + exam.getId()));
                sheets.add(renderSheet(buildBreathalyzerHtml(exam), "etilometro " + exam.getId()));
            }
            case RESPIRATOR_FIT_TEST -> sheets.add(renderSheet(buildFitTestHtml(exam), "epr " + exam.getId()));
        }
        return sheets;
    }

    private String examFileName(ExamEntity exam) {
        String examName = switch (exam.getExamType()) {
            case TOXICOLOGICO_URINA -> "Teste-Toxicologico-Urina";
            case ETILOMETRO -> "Teste-Etilometro-Bafometro";
            case RESPIRATOR_FIT_TEST -> "Ensaio-Vedacao-EPR";
        };
        return fileNameComponent(examName) + "-" + fileNameComponent(exam.getEmployeeName()) + "-" + UUID.randomUUID() + ".pdf";
    }

    // ==================== TOXICOLOGICO ====================

    private String buildToxicologicalHtml(ExamEntity exam) {
        var urine = exam.getToxicologicalUrineExam();
        Map<String, String> v = baseValues(exam);

        v.put("examinerName", text(exam.getTechnicianName()));
        v.put("examinerCoren", text(exam.getTechnicianCoren()));

        // Motivo
        String reason = orEmpty(exam.getReason());
        v.put("cbAdmissional", checkbox(reason.equalsIgnoreCase("Admissional")));
        v.put("cbSorteio", checkbox(reason.equalsIgnoreCase("Sorteio")));
        v.put("cbRotina", checkbox(reason.equalsIgnoreCase("Rotina")));
        v.put("cbSpot", checkbox(reason.equalsIgnoreCase("Spot/Parada")));
        v.put("cbAtividades", checkbox(reason.equalsIgnoreCase("Atividades especiais")));
        v.put("cbVeiculos", checkbox(reason.equalsIgnoreCase("Veículos leves/Carretas")));

        v.put("collectionDate", text(urine == null ? null : formatDate(urine.getCollectionDate())));
        v.put("collectionTime", text(urine == null ? null : formatTime(urine.getCollectionTime())));
        v.put("temperatureCelsius", text(urine == null || urine.getTemperatureCelsius() == null ? null : String.valueOf(urine.getTemperatureCelsius())));
        v.put("medications", text(urine == null ? null : urine.getMedications()));
        boolean negative = urine != null && "NEGATIVE".equalsIgnoreCase(String.valueOf(urine.getUrineResult()));
        boolean positive = urine != null && "POSITIVE".equalsIgnoreCase(String.valueOf(urine.getUrineResult()));
        v.put("cbNegative", checkbox(negative));
        v.put("cbPositive", checkbox(positive));
        v.put("positiveFor", text(urine == null ? null : urine.getPositiveFor()));
        v.put("observation", text(urine == null ? null : urine.getObservation()));

        v.put("cbApto", checkbox("APTO".equalsIgnoreCase(orEmpty(exam.getFinalResult()))));
        v.put("cbInapto", checkbox("INAPTO".equalsIgnoreCase(orEmpty(exam.getFinalResult()))));

        return applyTemplate("toxicological-urine.html", v);
    }

    // ==================== ETILOMETRO ====================

    private String buildBreathalyzerHtml(ExamEntity exam) {
        var breath = exam.getBreathalyzerExam();
        Map<String, String> v = baseValues(exam);

        v.put("examinerName", text(exam.getTechnicianName()));
        v.put("examinerCoren", text(exam.getTechnicianCoren()));

        String reason = orEmpty(exam.getReason());
        v.put("cbAdmissional", checkbox(reason.equalsIgnoreCase("Admissional")));
        v.put("cbSorteio", checkbox(reason.equalsIgnoreCase("Sorteio")));
        v.put("cbRotina", checkbox(reason.equalsIgnoreCase("Rotina")));
        v.put("cbSpot", checkbox(reason.equalsIgnoreCase("Spot/Parada")));
        v.put("cbAtividades", checkbox(reason.equalsIgnoreCase("Atividades especiais")));
        v.put("cbVeiculos", checkbox(reason.equalsIgnoreCase("Veículos leves/Carretas")));

        LocalDateTime performed = breath == null ? exam.getPerformedAt() : breath.getPerformedAt();
        v.put("examDate", text(performed == null ? null : DATE_BR.format(performed)));
        v.put("examTime", text(performed == null ? null : TIME_BR.format(performed)));
        v.put("deviceNumber", text(breath == null ? null : breath.getDeviceNumber()));
        v.put("detectedValue", text(breath == null || breath.getDetectedValue() == null ? null : breath.getDetectedValue().toPlainString()));
        v.put("testNumber", text(breath == null ? null : breath.getTestNumber()));
        v.put("occurrences", text(breath == null ? null : breath.getOccurrences()));

        v.put("cbApto", checkbox("APTO".equalsIgnoreCase(orEmpty(exam.getFinalResult()))));
        v.put("cbInapto", checkbox("INAPTO".equalsIgnoreCase(orEmpty(exam.getFinalResult()))));

        return applyTemplate("breathalyzer.html", v);
    }

    // ==================== TERMO DE ANUENCIA ====================

    private String buildConsentHtml(ExamEntity exam, String docTitle, String consentText) {
        Map<String, String> v = baseValues(exam);
        v.put("docTitle", text(docTitle));
        v.put("employeeName", text(exam.getEmployeeName()));
        v.put("employeeBirthDate", text(exam.getEmployeeBirthDate() == null ? null : DATE_BR.format(exam.getEmployeeBirthDate())));
        v.put("companyName", text(exam.getCompanyName()));
        v.put("employeeRegistration", text(exam.getEmployeeRegistration()));
        v.put("contact", text(exam.getContact()));
        v.put("consentText", text(consentText));
        return applyTemplate("consent.html", v);
    }

    // ==================== EPR ====================

    private String buildFitTestHtml(ExamEntity exam) {
        var f = exam.getRespiratorFitTest();
        Map<String, String> v = baseValues(exam);
        v.put("aperamLogo", aperamLogo());

        v.put("employeeName", text(exam.getEmployeeName()));
        v.put("employeeR3", text(f == null ? null : f.getEmployeeR3()));
        v.put("testDate", text(f == null || f.getExam() == null ? null : formatDate(exam.getPerformedAt() == null ? null : exam.getPerformedAt().toLocalDate())));
        v.put("extension", text(f == null ? null : f.getExtension()));
        v.put("sectorSignal", text(f == null ? null : f.getSectorSignal()));
        v.put("jobFunction", text(f == null ? null : f.getJobFunction()));
        v.put("companyName", text(exam.getCompanyName()));

        // 2. teste sensitivo
        String sensitive = orEmpty(f == null ? null : f.getSensitiveTestType());
        v.put("cbFumos", checkbox(sensitive.contains("IRRITANTE") || sensitive.contains("FUMACA") || sensitive.contains("FUMOS")));
        v.put("cbSacarina", checkbox(sensitive.contains("SACARINA")));
        v.put("cbBitrex", checkbox(sensitive.contains("BITREX")));
        v.put("cbOutro", checkbox(sensitive.contains("OUTRO")));
        v.put("sensitiveTestOther", text(f == null ? null : f.getSensitiveTestOther()));

        // 3. respirador
        boolean valvulado = f != null && Boolean.FALSE.equals(f.getRespiratorEvaluatedWithoutValve());
        boolean semValvula = f != null && Boolean.TRUE.equals(f.getRespiratorEvaluatedWithoutValve());
        v.put("cbValvulado", checkbox(valvulado));
        v.put("cbSemValvula", checkbox(semValvula));
        v.put("respiratorModel", text(f == null ? null : f.getRespiratorModel()));
        v.put("respiratorCa", text(f == null ? null : f.getRespiratorCa()));

        String type = orEmpty(f == null ? null : f.getRespiratorType()).toUpperCase(Locale.ROOT);
        v.put("cbTipo14", checkbox(type.contains("1/4") || type.contains("UM_QUARTO")));
        v.put("cbTipoMeia", checkbox(type.contains("MEIA")));
        v.put("cbTipoInteira", checkbox(type.contains("INTEIRA")));
        v.put("cbTipoSemManut", checkbox(type.contains("SEM_MANUTENCAO") || type.contains("SEMIFILTRANTE")));
        v.put("cbTipoPff1", checkbox(type.contains("PFF1")));
        v.put("cbTipoPff2", checkbox(type.contains("PFF2")));
        v.put("cbTipoPff3", checkbox(type.contains("PFF3")));
        v.put("tipoExtra", knownTypeExtra(type));

        String size = orEmpty(f == null ? null : f.getRespiratorSize()).toUpperCase(Locale.ROOT);
        v.put("cbTamP", checkbox(size.equals("P")));
        v.put("cbTamM", checkbox(size.equals("M")));
        v.put("cbTamG", checkbox(size.equals("G")));
        v.put("cbTamUnico", checkbox(size.contains("UNICO")));
        v.put("tamExtra", knownSizeExtra(size));

        v.put("filter1Model", text(f == null ? null : f.getFilter1Model()));
        v.put("filter1Ca", text(f == null ? null : f.getFilter1Ca()));
        v.put("filter1IndicatedDate", text(f == null || f.getFilter1IndicatedDate() == null ? null : DATE_BR.format(f.getFilter1IndicatedDate())));
        v.put("filter2Model", text(f == null ? null : f.getFilter2Model()));
        v.put("filter2Ca", text(f == null ? null : f.getFilter2Ca()));
        v.put("filter2IndicatedDate", text(f == null || f.getFilter2IndicatedDate() == null ? null : DATE_BR.format(f.getFilter2IndicatedDate())));

        // 4. bombeadas
        int pumps = f == null || f.getPumpCount() == null ? -1 : f.getPumpCount();
        v.put("cbBomb10", checkbox(pumps == 10));
        v.put("cbBomb20", checkbox(pumps == 20));
        v.put("cbBomb30", checkbox(pumps == 30));
        v.put("bombeadasExtra", pumps == 10 || pumps == 20 || pumps == 30 ? "" : text(f == null ? null : String.valueOf(f.getPumpCount())));

        // 5. correção de visão
        String vision = orEmpty(f == null ? null : f.getVisionCorrection()).toUpperCase(Locale.ROOT);
        v.put("cbVisOculos", checkbox(vision.contains("OCULOS") || vision.contains("SIM")));
        v.put("cbVisLente", checkbox(vision.contains("LENTE")));
        v.put("cbVisNa", checkbox(vision.contains("N/A") || vision.contains("NAO") || vision.contains("NÃO")));
        v.put("visaoExtra", "");

        // 6. vedação
        String pos = orEmpty(f == null ? null : f.getPositivePressureTest()).toUpperCase(Locale.ROOT);
        v.put("cbPosSatisf", checkbox(pos.contains("SATISF")));
        v.put("cbPosDefi", checkbox(pos.contains("DEFI") || pos.contains("INSATISF")));
        v.put("cbPosNa", checkbox(pos.contains("N/A") || pos.contains("NAO_APLICAVEL")));
        String neg = orEmpty(f == null ? null : f.getNegativePressureTest()).toUpperCase(Locale.ROOT);
        v.put("cbNegSatisf", checkbox(neg.contains("SATISF")));
        v.put("cbNegDefi", checkbox(neg.contains("DEFI") || neg.contains("INSATISF")));
        v.put("cbNegNa", checkbox(neg.contains("N/A") || neg.contains("NAO_APLICAVEL")));
        String res = orEmpty(f == null ? null : f.getFitTestResult()).toUpperCase(Locale.ROOT);
        v.put("cbResSatisf", checkbox(res.contains("SATISF")));
        v.put("cbResDefi", checkbox(res.contains("DEFI") || res.contains("INSATISF")));
        v.put("technicianName", text(exam.getTechnicianName()));

        // 7. exercícios
        v.put("ex1S", exMark(f == null ? null : f.getExercise1NormalBreathing(), true));
        v.put("ex1N", exMark(f == null ? null : f.getExercise1NormalBreathing(), false));
        v.put("ex2S", exMark(f == null ? null : f.getExercise2DeepBreathing(), true));
        v.put("ex2N", exMark(f == null ? null : f.getExercise2DeepBreathing(), false));
        v.put("ex3S", exMark(f == null ? null : f.getExercise3HeadSideToSide(), true));
        v.put("ex3N", exMark(f == null ? null : f.getExercise3HeadSideToSide(), false));
        v.put("ex4S", exMark(f == null ? null : f.getExercise4HeadUpDown(), true));
        v.put("ex4N", exMark(f == null ? null : f.getExercise4HeadUpDown(), false));
        v.put("ex5S", exMark(f == null ? null : f.getExercise5ReadText(), true));
        v.put("ex5N", exMark(f == null ? null : f.getExercise5ReadText(), false));
        v.put("ex6S", exMark(f == null ? null : f.getExercise6WalkInPlace(), true));
        v.put("ex6N", exMark(f == null ? null : f.getExercise6WalkInPlace(), false));
        v.put("ex7S", exMark(f == null ? null : f.getExercise7NormalBreathingAgain(), true));
        v.put("ex7N", exMark(f == null ? null : f.getExercise7NormalBreathingAgain(), false));

        v.put("comments", text(f == null ? null : f.getComments()));
        v.put("riskAgents", text(f == null ? null : f.getRiskAgents()));
        v.put("usageHoursPerDay", text(f == null || f.getUsageHoursPerDay() == null ? null : String.valueOf(f.getUsageHoursPerDay())));
        v.put("usageDaysPerWeek", text(f == null || f.getUsageDaysPerWeek() == null ? null : String.valueOf(f.getUsageDaysPerWeek())));
        v.put("cbEsforcoSim", checkbox(f != null && Boolean.TRUE.equals(f.getPhysicalEffortOver17kg())));
        v.put("cbEsforcoNao", checkbox(f != null && Boolean.FALSE.equals(f.getPhysicalEffortOver17kg())));

        String acceptance = orEmpty(f == null ? null : f.getRespiratorAcceptance()).toUpperCase(Locale.ROOT);
        v.put("cbAceiteAprovado", checkbox(acceptance.contains("SATISF") || acceptance.contains("APROV")));
        v.put("cbAceiteReprovado", checkbox(acceptance.contains("INSATISF") || acceptance.contains("REPROV")));
        v.put("testOperatorName", text(f == null ? null : f.getTestOperatorName()));
        v.put("testOperatorRegistration", text(f == null ? null : f.getTestOperatorRegistration()));
        v.put("employeeSignature", text(f == null ? null : f.getEmployeeSignature()));

        Boolean adapt = f == null ? null : f.getAdaptationApproved();
        v.put("cbAdaptAprovado", checkbox(Boolean.TRUE.equals(adapt)));
        v.put("cbAdaptReprovado", checkbox(Boolean.FALSE.equals(adapt)));
        v.put("adaptationDate", text(f == null || f.getAdaptationDate() == null ? null : DATE_BR.format(f.getAdaptationDate())));
        v.put("adaptationSignature", text(f == null ? null : f.getAdaptationSignature()));

        // avaliação médica
        v.put("cbMd1S", checkbox(f != null && Boolean.TRUE.equals(f.getMedicalFacialDeformities())));
        v.put("cbMd1N", checkbox(f != null && Boolean.FALSE.equals(f.getMedicalFacialDeformities())));
        v.put("cbMd2S", checkbox(f != null && Boolean.TRUE.equals(f.getMedicalPulmonaryDiseases())));
        v.put("cbMd2N", checkbox(f != null && Boolean.FALSE.equals(f.getMedicalPulmonaryDiseases())));
        v.put("cbMd3S", checkbox(f != null && Boolean.TRUE.equals(f.getMedicalCardiovascularDiseases())));
        v.put("cbMd3N", checkbox(f != null && Boolean.FALSE.equals(f.getMedicalCardiovascularDiseases())));
        v.put("cbMd4S", checkbox(f != null && Boolean.TRUE.equals(f.getMedicalNeurologicalDiseases())));
        v.put("cbMd4N", checkbox(f != null && Boolean.FALSE.equals(f.getMedicalNeurologicalDiseases())));
        v.put("cbMd5S", checkbox(f != null && Boolean.TRUE.equals(f.getMedicalPsychiatricConditions())));
        v.put("cbMd5N", checkbox(f != null && Boolean.FALSE.equals(f.getMedicalPsychiatricConditions())));
        v.put("cbMd6S", checkbox(f != null && Boolean.TRUE.equals(f.getMedicalOtherConditions())));
        v.put("cbMd6N", checkbox(f != null && Boolean.FALSE.equals(f.getMedicalOtherConditions())));
        v.put("medicalOtherDescription", text(f == null ? null : f.getMedicalOtherDescription()));
        v.put("cbEspSim", checkbox(f != null && Boolean.TRUE.equals(f.getSpirometryPerformed())));
        v.put("cbEspNao", checkbox(f != null && Boolean.FALSE.equals(f.getSpirometryPerformed())));
        v.put("spirometryDate", text(f == null || f.getSpirometryDate() == null ? null : DATE_BR.format(f.getSpirometryDate())));
        String esp = orEmpty(f == null ? null : f.getSpirometryResult()).toUpperCase(Locale.ROOT);
        v.put("cbEspNormal", checkbox(esp.contains("NORMAL") && !esp.contains("ANORMAL")));
        v.put("cbEspAnormal", checkbox(esp.contains("ANORMAL")));
        v.put("spirometryDescription", text(f == null ? null : f.getSpirometryDescription()));

        int medResult = f == null || f.getMedicalEvaluationResult() == null ? -1 : f.getMedicalEvaluationResult();
        v.put("cbMed1", checkbox(medResult == 1));
        v.put("cbMed2", checkbox(medResult == 2));
        v.put("cbMed3", checkbox(medResult == 3));
        v.put("cbMed4", checkbox(medResult == 4));
        v.put("medicalRestrictionType", text(f == null ? null : f.getMedicalRestrictionType()));
        v.put("nextTestDate", text(f == null || f.getNextTestDate() == null ? null : DATE_BR.format(f.getNextTestDate())));
        v.put("nextSpirometryDate", text(f == null || f.getNextSpirometryDate() == null ? null : DATE_BR.format(f.getNextSpirometryDate())));
        v.put("medicalEvaluationDate", text(f == null || f.getMedicalEvaluationDate() == null ? null : DATE_BR.format(f.getMedicalEvaluationDate())));
        v.put("medicalSignature", text(f == null ? null : f.getMedicalSignature()));

        return applyTemplate("respirator-fit-test.html", v);
    }

    // ==================== ATENDIMENTO ====================

    private String buildAttendanceHtml(AttendanceEntity a) {
        Map<String, String> v = newValues();
        v.put("aperamLogo", aperamLogo());
        v.put("employeeName", text(a.getEmployeeName()));
        v.put("employeeRegistration", text(a.getEmployeeRegistration()));
        v.put("companyName", text(a.getCompanyName()));
        v.put("requester", text(a.getRequester()));
        v.put("area", text(a.getArea()));
        v.put("emergencyPoint", text(a.getEmergencyPoint()));
        v.put("chiefComplaint", text(a.getChiefComplaint()).replace("\n", "<br/>"));
        v.put("pastMedicalHistory", text(a.getPastMedicalHistory()).replace("\n", "<br/>"));
        v.put("bloodPressure", text(a.getBloodPressure()));
        v.put("heartRate", text(a.getHeartRate()));
        v.put("respiratoryRate", text(a.getRespiratoryRate()));
        v.put("oxygenSaturation", text(a.getOxygenSaturation()));
        v.put("temperature", text(a.getTemperature()));
        v.put("ecg", text(a.getEcg()));
        v.put("nursingObservations", text(a.getNursingObservations()).replace("\n", "<br/>"));
        v.put("nursingResponsible", text(a.getNursingResponsible()));
        v.put("attendanceDate", text(a.getAttendanceDate() == null ? null : DATE_BR.format(a.getAttendanceDate())));
        v.put("attendanceTime", text(a.getAttendanceTime() == null ? null : TIME_BR.format(a.getAttendanceTime())));
        v.put("clinicalAnamnesis", text(a.getClinicalAnamnesis()).replace("\n", "<br/>"));
        v.put("medicalPrescription", text(a.getMedicalPrescription()).replace("\n", "<br/>"));
        v.put("discharged", a.isDischarged() ? "SIM" : "NÃO");
        v.put("cid", text(a.getCid()));
        v.put("dischargeDate", text(a.getDischargeDate() == null ? null : DATE_BR.format(a.getDischargeDate())));
        v.put("dischargeTime", text(a.getDischargeTime() == null ? null : TIME_BR.format(a.getDischargeTime())));
        return applyTemplate("attendance.html", v);
    }

    // ==================== INFRA ====================

    private Map<String, String> baseValues(ExamEntity exam) {
        Map<String, String> v = newValues();
        v.put("employeeName", text(exam.getEmployeeName()));
        v.put("employeeRegistration", text(exam.getEmployeeRegistration()));
        v.put("companyName", text(exam.getCompanyName()));
        v.put("brandLogo", souMaisLogo());
        return v;
    }

    private Map<String, String> newValues() {
        return new java.util.HashMap<>();
    }

    private String applyTemplate(String templateName, Map<String, String> values) {
        String template = loadTemplate(templateName);
        values.putIfAbsent("commonStyles", loadTemplate("form-common.css"));
        for (var entry : values.entrySet()) {
            template = template.replace("${" + entry.getKey() + "}", entry.getValue() == null ? "" : entry.getValue());
        }
        if (template.contains("${")) {
            int idx = template.indexOf("${");
            String rest = template.substring(idx, Math.min(idx + 40, template.length()));
            throw new IllegalStateException("Placeholders não resolvidos no template " + templateName + ": " + rest);
        }
        return template;
    }

    private String loadTemplate(String templateName) {
        String path = TEMPLATES_DIR + templateName;
        try (var inputStream = new ClassPathResource(path).getInputStream()) {
            String template = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            if (template.isBlank()) {
                throw new IllegalStateException("Template do PDF está vazio: " + path);
            }
            return template;
        } catch (IOException ex) {
            throw new IllegalStateException("Template do PDF não encontrado ou ilegível: " + path, ex);
        }
    }

    private String protectorImage(String fileName) {
        String path = TEMPLATES_DIR + "hearing-protectors/" + fileName;
        ClassPathResource resource = new ClassPathResource(path);
        if (!resource.exists()) {
            return "<div class=\"image-placeholder\">Imagem do modelo pendente</div>";
        }
        try (var inputStream = resource.getInputStream()) {
            String encoded = Base64.getEncoder().encodeToString(inputStream.readAllBytes());
            return "<img class=\"protector-image\" src=\"data:image/png;base64," + encoded + "\"/>";
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível carregar o asset do protetor: " + path, ex);
        }
    }

    private String souMaisLogo() {
        String path = TEMPLATES_DIR + "assets/soumais.png";
        try (var inputStream = new ClassPathResource(path).getInputStream()) {
            String encoded = Base64.getEncoder().encodeToString(inputStream.readAllBytes());
            return "data:image/png;base64," + encoded;
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível carregar a marca Sou Mais: " + path, ex);
        }
    }

    private String aperamLogo() {
        String path = TEMPLATES_DIR + "assets/Logo_Aperam.png";
        try (var inputStream = new ClassPathResource(path).getInputStream()) {
            String encoded = Base64.getEncoder().encodeToString(inputStream.readAllBytes());
            return "data:image/png;base64," + encoded;
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível carregar a marca Aperam: " + path, ex);
        }
    }

    private byte[] renderSheet(String html, String context) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, "");
            builder.toStream(outputStream);
            builder.run();
            byte[] bytes = outputStream.toByteArray();
            if (bytes.length < 5 || !new String(bytes, 0, 4, StandardCharsets.US_ASCII).equals("%PDF")) {
                throw new IllegalStateException("OpenHTMLToPDF não produziu um PDF válido para " + context);
            }
            return bytes;
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível gerar o PDF de " + context, ex);
        }
    }

    private byte[] merge(List<byte[]> sheets, String context) {
        if (sheets.size() == 1) {
            return sheets.get(0);
        }
        try (PDDocument merged = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDFMergerUtility merger = new PDFMergerUtility();
            merged.close();
            try (PDDocument result = new PDDocument()) {
                for (byte[] sheet : sheets) {
                    try (PDDocument part = PDDocument.load(new ByteArrayInputStream(sheet))) {
                        merger.appendDocument(result, part);
                    }
                }
                result.save(out);
            }
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível unir as folhas do PDF de " + context, ex);
        }
    }

    // ==================== VALIDACOES ====================

    private void validateExamPdf(byte[] pdfBytes, ExamEntity exam) {
        try (var pdf = PDDocument.load(new ByteArrayInputStream(pdfBytes))) {
            int expected = exam.getExamType() == ExamType.RESPIRATOR_FIT_TEST ? 1 : 2;
            if (pdf.getNumberOfPages() != expected) {
                throw new IllegalStateException("PDF do exame " + exam.getId() + " deveria ter " + expected
                        + " página(s), mas teve " + pdf.getNumberOfPages() + ".");
            }
            for (int index = 0; index < pdf.getNumberOfPages(); index++) {
                PDRectangle mediaBox = pdf.getPage(index).getMediaBox();
                if (Math.abs(mediaBox.getWidth() - PDRectangle.A4.getWidth()) > 1
                        || Math.abs(mediaBox.getHeight() - PDRectangle.A4.getHeight()) > 1) {
                    throw new IllegalStateException("PDF do exame " + exam.getId() + " não está no formato A4.");
                }
            }

            String text = new PDFTextStripper().getText(pdf);
            requireText(text, exam.getEmployeeName(), "nome do empregado", exam.getId());
            if (exam.getExamType() != ExamType.RESPIRATOR_FIT_TEST) {
                requireText(text, "Registro", "campo de registro", exam.getId());
            } else {
                requireText(text, "R/3:", "campo de registro", exam.getId());
            }
            if (exam.getEmployeeRegistration() != null && !exam.getEmployeeRegistration().isBlank()
                    && exam.getExamType() != ExamType.RESPIRATOR_FIT_TEST) {
                requireText(text, exam.getEmployeeRegistration(), "registro", exam.getId());
            }
            if (exam.getExamType() != ExamType.RESPIRATOR_FIT_TEST) {
                requireText(text, "Termo de Anuência", "termo de anuência", exam.getId());
                PDFTextStripper pageStripper = new PDFTextStripper();
                pageStripper.setStartPage(1);
                pageStripper.setEndPage(1);
                String consentPage = pageStripper.getText(pdf);
                requireText(consentPage, exam.getEmployeeName(), "identificação do termo", exam.getId());
                requireText(normalizePdfText(consentPage),
                        normalizePdfText(exam.getExamType() == ExamType.TOXICOLOGICO_URINA ? TOXICOLOGICAL_CONSENT_TEXT : BREATHALYZER_CONSENT_TEXT),
                        "texto do termo", exam.getId());
            }
            if (exam.getExamType() == ExamType.RESPIRATOR_FIT_TEST) {
                requireText(text, "PD 4503", "código do formulário", exam.getId());
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível validar o PDF do exame " + exam.getId(), ex);
        }
    }

    private void validateAttendancePdf(byte[] pdfBytes, AttendanceEntity attendance) {
        try (var pdf = PDDocument.load(new ByteArrayInputStream(pdfBytes))) {
            if (pdf.getNumberOfPages() != 1) {
                throw new IllegalStateException("PDF do atendimento " + attendance.getId()
                        + " deveria ter 1 página, mas teve " + pdf.getNumberOfPages() + ".");
            }
            PDRectangle mediaBox = pdf.getPage(0).getMediaBox();
            if (Math.abs(mediaBox.getWidth() - PDRectangle.A4.getWidth()) > 2
                    || Math.abs(mediaBox.getHeight() - PDRectangle.A4.getHeight()) > 2) {
                throw new IllegalStateException("PDF do atendimento " + attendance.getId()
                        + " deveria usar o formato A4.");
            }
            String text = new PDFTextStripper().getText(pdf);
            requireText(text, attendance.getEmployeeName(), "nome do empregado", attendance.getId());
            requireText(text, "ATENDIMENTO AMBULATORIAL", "título", attendance.getId());
            requireText(text, "PD-5216", "código do formulário", attendance.getId());
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível validar o PDF do atendimento " + attendance.getId(), ex);
        }
    }

    private void validateComfortSurveyPdf(byte[] pdfBytes, HearingProtectorComfortSurveyEntity survey) {
        try (var pdf = PDDocument.load(new ByteArrayInputStream(pdfBytes))) {
            if (pdf.getNumberOfPages() != 1) {
                throw new IllegalStateException("PDF da pesquisa de conforto deve ter exatamente uma página A4.");
            }
            String content = new PDFTextStripper().getText(pdf);
            requireText(content, "PESQUISA DE CONFORTO DO EPI AUDITIVO", "título", survey.getId());
            requireText(content, survey.getEmployeeNameSnapshot(), "nome do empregado", survey.getId());
            requireText(content, survey.getEmployeeRegistrationSnapshot(), "Registro AC", survey.getId());
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível validar o PDF da pesquisa de conforto " + survey.getId(), ex);
        }
    }

    private void requireText(String text, String expected, String field, Long id) {
        if (expected == null || expected.isBlank()
                || (!text.contains(expected) && !normalizePdfText(text).contains(normalizePdfText(expected)))) {
            throw new IllegalStateException("PDF " + id + " não contém texto válido para " + field + ".");
        }
    }

    // ==================== HELPERS ====================

    private String checkbox(boolean checked) {
        return checked ? "<span class=\"cb\">X</span>" : "<span class=\"cb\">&#160;</span>";
    }

    private String exMark(Boolean response, boolean expected) {
        return checkbox(response != null && response == expected);
    }

    private String text(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return escape(value);
    }

    private String orEmpty(String value) {
        return value == null ? "" : value;
    }

    private String fileNameComponent(String value) {
        String normalized = Normalizer.normalize(orEmpty(value), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^A-Za-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        return normalized.isBlank() ? "documento" : normalized;
    }

    private String normalizePdfText(String value) {
        return orEmpty(value).replaceAll("\\s+", " ").trim();
    }

    private String knownTypeExtra(String type) {
        if (type.isBlank()) return "";
        boolean known = type.contains("1/4") || type.contains("UM_QUARTO") || type.contains("MEIA")
                || type.contains("INTEIRA") || type.contains("SEM_MANUTENCAO") || type.contains("SEMIFILTRANTE")
                || type.contains("PFF1") || type.contains("PFF2") || type.contains("PFF3");
        return known ? "" : type;
    }

    private String knownSizeExtra(String size) {
        boolean known = size.equals("P") || size.equals("M") || size.equals("G") || size.contains("UNICO");
        return known ? "" : size;
    }

    private String formatDate(LocalDate date) {
        return date == null ? "" : DATE_BR.format(date);
    }

    private String formatTime(LocalTime time) {
        return time == null ? "" : TIME_BR.format(time);
    }

    private String formatDateTime(LocalDateTime value) {
        return value == null ? "" : DATE_TIME_BR.format(value);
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
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
