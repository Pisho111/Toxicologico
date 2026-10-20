package br.com.occupational.exams.examination;

import br.com.occupational.exams.document.PdfDocumentService;
import br.com.occupational.exams.examination.breathalyzer.BreathalyzerExamRequest;
import br.com.occupational.exams.examination.common.ExamStatus;
import br.com.occupational.exams.examination.common.ExamType;
import br.com.occupational.exams.examination.common.UrineResult;
import br.com.occupational.exams.examination.toxicological.ToxicologicalUrineExamRequest;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ExamService {

    private final ExamRepository examRepository;
    private final PdfDocumentService pdfDocumentService;

    public ExamService(ExamRepository examRepository, PdfDocumentService pdfDocumentService) {
        this.examRepository = examRepository;
        this.pdfDocumentService = pdfDocumentService;
    }

    @Transactional
    public ExamResponse createExam(Object request) {
        if (request instanceof ToxicologicalUrineExamRequest urineRequest) {
            return persistUrineExam(urineRequest);
        }
        if (request instanceof BreathalyzerExamRequest breathalyzerRequest) {
            return persistBreathalyzerExam(breathalyzerRequest);
        }
        if (request instanceof RespiratorFitTestRequest fitTestRequest) {
            return persistRespiratorFitTest(fitTestRequest);
        }
        throw new IllegalArgumentException("Tipo de exame não suportado.");
    }

    @Transactional
    public ExamResponse updateExam(Long id, Object request) {
        ExamEntity exam = examRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exame não encontrado: " + id));

        if (exam.getStatus() != ExamStatus.DRAFT) {
            throw new IllegalStateException("Exames finalizados ou cancelados não podem ser alterados.");
        }

        if (request instanceof ToxicologicalUrineExamRequest urineRequest) {
            applyUrineData(exam, urineRequest);
        } else if (request instanceof BreathalyzerExamRequest breathalyzerRequest) {
            applyBreathalyzerData(exam, breathalyzerRequest);
        } else if (request instanceof RespiratorFitTestRequest fitTestRequest) {
            applyRespiratorFitTestData(exam, fitTestRequest);
        } else {
            throw new IllegalArgumentException("Tipo de exame não suportado.");
        }

        var saved = examRepository.save(exam);
        pdfDocumentService.generateForExam(saved);
        return map(saved);
    }

    public List<ExamResponse> listExams() {
        return examRepository.findAll().stream().map(this::map).toList();
    }

    public ExamResponse getExam(Long id) {
        return map(findExam(id));
    }

    @Transactional
    public ExamResponse finalizeExam(Long id) {
        ExamEntity exam = findExam(id);

        if (exam.getStatus() == ExamStatus.CANCELLED) {
            throw new IllegalStateException("Exame cancelado não pode ser finalizado.");
        }
        if (exam.getStatus() == ExamStatus.FINALIZED) {
            return map(exam);
        }

        validateExam(exam);
        exam.setStatus(ExamStatus.FINALIZED);
        exam.setUpdatedAt(LocalDateTime.now());
        var saved = examRepository.save(exam);
        pdfDocumentService.generateForExam(saved);
        return map(saved);
    }

    @Transactional
    public ExamResponse cancelExam(Long id) {
        ExamEntity exam = findExam(id);

        if (exam.getStatus() == ExamStatus.FINALIZED) {
            throw new IllegalStateException("Exame finalizado não pode ser cancelado.");
        }
        if (exam.getStatus() == ExamStatus.CANCELLED) {
            return map(exam);
        }

        exam.setStatus(ExamStatus.CANCELLED);
        exam.setUpdatedAt(LocalDateTime.now());
        var saved = examRepository.save(exam);
        pdfDocumentService.generateForExam(saved);
        return map(saved);
    }

    private ExamResponse persistUrineExam(ToxicologicalUrineExamRequest request) {
        validateUrineRequest(request);

        ExamEntity exam = new ExamEntity();
        exam.setExamType(ExamType.TOXICOLOGICO_URINA);
        exam.setEmployeeId(request.employeeId());
        exam.setEmployeeName(request.employeeName());
        exam.setEmployeeRegistration(request.employeeRegistration());
        exam.setEmployeeCpf(request.employeeCpf());
        exam.setEmployeeBirthDate(request.employeeBirthDate());
        exam.setCompanyId(request.companyId());
        exam.setCompanyName(request.companyName());
        exam.setArea(request.area());
        exam.setContact(request.contact());
        exam.setTechnicianId(request.technicianId());
        exam.setTechnicianName(request.technicianName());
        exam.setTechnicianCoren(request.technicianCoren());
        exam.setReason(request.reason());
        exam.setPerformedAt(LocalDateTime.of(request.collectionDate(), request.collectionTime()));
        exam.setFinalResult(request.finalResult());
        exam.setStatus(ExamStatus.DRAFT);

        ToxicologicalUrineExamEntity toxicologicalUrine = new ToxicologicalUrineExamEntity();
        toxicologicalUrine.setCollectionDate(request.collectionDate());
        toxicologicalUrine.setCollectionTime(request.collectionTime());
        toxicologicalUrine.setTemperatureCelsius(request.temperatureCelsius());
        toxicologicalUrine.setMedications(request.medications());
        toxicologicalUrine.setUrineResult(request.urineResult());
        toxicologicalUrine.setPositiveFor(request.positiveFor());
        toxicologicalUrine.setObservation(request.observation());
        toxicologicalUrine.setExaminerSignatureName(request.examinerSignatureName());
        exam.setToxicologicalUrineExam(toxicologicalUrine);

        var saved = examRepository.save(exam);
        pdfDocumentService.generateForExam(saved);
        return map(saved);
    }

    private ExamResponse persistBreathalyzerExam(BreathalyzerExamRequest request) {
        validateBreathalyzerRequest(request);

        ExamEntity exam = new ExamEntity();
        exam.setExamType(ExamType.ETILOMETRO);
        exam.setEmployeeId(request.employeeId());
        exam.setEmployeeName(request.employeeName());
        exam.setEmployeeRegistration(request.employeeRegistration());
        exam.setEmployeeCpf(request.employeeCpf());
        exam.setEmployeeBirthDate(request.employeeBirthDate());
        exam.setCompanyId(request.companyId());
        exam.setCompanyName(request.companyName());
        exam.setArea(request.area());
        exam.setContact(request.contact());
        exam.setTechnicianId(request.technicianId());
        exam.setTechnicianName(request.technicianName());
        exam.setTechnicianCoren(request.technicianCoren());
        exam.setReason(request.reason());
        exam.setPerformedAt(request.examDateTime());
        exam.setFinalResult(request.finalResult());
        exam.setStatus(ExamStatus.DRAFT);

        BreathalyzerExamEntity breathalyzer = new BreathalyzerExamEntity();
        breathalyzer.setPerformedAt(request.examDateTime());
        breathalyzer.setDeviceNumber(request.deviceNumber());
        breathalyzer.setDetectedValue(new BigDecimal(request.detectedValue()));
        breathalyzer.setTestNumber(request.testNumber());
        breathalyzer.setOccurrences(request.occurrences());
        breathalyzer.setExaminerSignatureName(request.examinerSignatureName());
        exam.setBreathalyzerExam(breathalyzer);

        var saved = examRepository.save(exam);
        pdfDocumentService.generateForExam(saved);
        return map(saved);
    }


    private ExamResponse persistRespiratorFitTest(RespiratorFitTestRequest request) {
        validateRespiratorFitTestRequest(request);

        ExamEntity exam = new ExamEntity();
        applyCommonExamData(exam, request);
        exam.setExamType(ExamType.RESPIRATOR_FIT_TEST);
        exam.setReason(request.reason());
        exam.setPerformedAt(request.testDateTime());
        exam.setFinalResult(resolveFitTestFinalResult(request));
        exam.setStatus(ExamStatus.DRAFT);

        RespiratorFitTestEntity fitTest = new RespiratorFitTestEntity();
        applyRespiratorFitTestFields(fitTest, request);
        fitTest.setExam(exam);
        exam.setRespiratorFitTest(fitTest);

        var saved = examRepository.save(exam);
        pdfDocumentService.generateForExam(saved);
        return map(saved);
    }

    private void applyRespiratorFitTestData(ExamEntity exam, RespiratorFitTestRequest request) {
        validateRespiratorFitTestRequest(request);
        applyCommonExamData(exam, request);
        exam.setReason(request.reason());
        exam.setPerformedAt(request.testDateTime());
        exam.setFinalResult(resolveFitTestFinalResult(request));

        var fitTest = exam.getRespiratorFitTest();
        if (fitTest == null) {
            fitTest = new RespiratorFitTestEntity();
            fitTest.setExam(exam);
            exam.setRespiratorFitTest(fitTest);
        }
        applyRespiratorFitTestFields(fitTest, request);
    }

    private void applyCommonExamData(ExamEntity exam, RespiratorFitTestRequest request) {
        exam.setEmployeeId(request.employeeId());
        exam.setEmployeeName(request.employeeName());
        exam.setEmployeeRegistration(request.employeeRegistration());
        exam.setEmployeeCpf(request.employeeCpf());
        exam.setEmployeeBirthDate(request.employeeBirthDate());
        exam.setCompanyId(request.companyId());
        exam.setCompanyName(request.companyName());
        exam.setArea(request.area());
        exam.setContact(request.contact());
        exam.setTechnicianId(request.technicianId());
        exam.setTechnicianName(request.technicianName());
        exam.setTechnicianCoren(request.technicianCoren());
    }

    private void applyRespiratorFitTestFields(RespiratorFitTestEntity fitTest, RespiratorFitTestRequest request) {
        fitTest.setEmployeeR3(request.employeeR3());
        fitTest.setExtension(request.extension());
        fitTest.setSectorSignal(request.sectorSignal());
        fitTest.setJobFunction(request.jobFunction());
        fitTest.setSensitiveTestType(request.sensitiveTestType());
        fitTest.setSensitiveTestOther(request.sensitiveTestOther());
        fitTest.setRespiratorEvaluatedWithoutValve(request.respiratorEvaluatedWithoutValve());
        fitTest.setRespiratorModel(request.respiratorModel());
        fitTest.setRespiratorCa(request.respiratorCa());
        fitTest.setRespiratorType(request.respiratorType());
        fitTest.setRespiratorSize(request.respiratorSize());
        fitTest.setFilter1Model(request.filter1Model());
        fitTest.setFilter1Ca(request.filter1Ca());
        fitTest.setFilter1IndicatedDate(request.filter1IndicatedDate());
        fitTest.setFilter2Model(request.filter2Model());
        fitTest.setFilter2Ca(request.filter2Ca());
        fitTest.setFilter2IndicatedDate(request.filter2IndicatedDate());
        fitTest.setPumpCount(request.pumpCount());
        fitTest.setVisionCorrection(request.visionCorrection());
        fitTest.setPositivePressureTest(request.positivePressureTest());
        fitTest.setNegativePressureTest(request.negativePressureTest());
        fitTest.setFitTestResult(request.fitTestResult());
        fitTest.setExercise1NormalBreathing(request.exercise1NormalBreathing());
        fitTest.setExercise2DeepBreathing(request.exercise2DeepBreathing());
        fitTest.setExercise3HeadSideToSide(request.exercise3HeadSideToSide());
        fitTest.setExercise4HeadUpDown(request.exercise4HeadUpDown());
        fitTest.setExercise5ReadText(request.exercise5ReadText());
        fitTest.setExercise6WalkInPlace(request.exercise6WalkInPlace());
        fitTest.setExercise7NormalBreathingAgain(request.exercise7NormalBreathingAgain());
        fitTest.setComments(request.comments());
        fitTest.setRiskAgents(request.riskAgents());
        fitTest.setUsageHoursPerDay(request.usageHoursPerDay());
        fitTest.setUsageDaysPerWeek(request.usageDaysPerWeek());
        fitTest.setPhysicalEffortOver17kg(request.physicalEffortOver17kg());
        fitTest.setRespiratorAcceptance(request.respiratorAcceptance());
        fitTest.setTestOperatorName(request.testOperatorName());
        fitTest.setTestOperatorRegistration(request.testOperatorRegistration());
        fitTest.setEmployeeSignature(request.employeeSignature());
        fitTest.setAdaptationApproved(request.adaptationApproved());
        fitTest.setAdaptationDate(request.adaptationDate());
        fitTest.setAdaptationSignature(request.adaptationSignature());
        fitTest.setMedicalFacialDeformities(request.medicalFacialDeformities());
        fitTest.setMedicalPulmonaryDiseases(request.medicalPulmonaryDiseases());
        fitTest.setMedicalCardiovascularDiseases(request.medicalCardiovascularDiseases());
        fitTest.setMedicalNeurologicalDiseases(request.medicalNeurologicalDiseases());
        fitTest.setMedicalPsychiatricConditions(request.medicalPsychiatricConditions());
        fitTest.setMedicalOtherConditions(request.medicalOtherConditions());
        fitTest.setMedicalOtherDescription(request.medicalOtherDescription());
        fitTest.setSpirometryPerformed(request.spirometryPerformed());
        fitTest.setSpirometryDate(request.spirometryDate());
        fitTest.setSpirometryResult(request.spirometryResult());
        fitTest.setSpirometryDescription(request.spirometryDescription());
        fitTest.setMedicalEvaluationResult(request.medicalEvaluationResult());
        fitTest.setMedicalRestrictionType(request.medicalRestrictionType());
        fitTest.setNextTestDate(request.nextTestDate());
        fitTest.setNextSpirometryDate(request.nextSpirometryDate());
        fitTest.setMedicalEvaluationCity(request.medicalEvaluationCity());
        fitTest.setMedicalEvaluationDate(request.medicalEvaluationDate());
        fitTest.setMedicalSignature(request.medicalSignature());
    }

    private void validateRespiratorFitTestRequest(RespiratorFitTestRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dados do ensaio de vedação são obrigatórios.");
        }
        requireText(request.employeeId(), "Empregado");
        requireText(request.technicianId(), "Examinador");
        requireText(request.reason(), "Motivo do teste");
        requireText(request.respiratorModel(), "Modelo do respirador");
        requireText(request.respiratorCa(), "C.A. do respirador");
        requireText(request.respiratorType(), "Tipo de respirador");
        requireText(request.respiratorSize(), "Tamanho do respirador");
        requireNotNull(request.pumpCount(), "Número de bombeadas");
        requireText(request.sensitiveTestType(), "Tipo de teste sensitivo");
        requireText(request.fitTestResult(), "Resultado do ensaio");
    }

    private String resolveFitTestFinalResult(RespiratorFitTestRequest request) {
        return "SATISFACTORIO".equalsIgnoreCase(request.fitTestResult()) ? "APTO" : "INAPTO";
    }

    public static String buildNexoResult(RespiratorFitTestEntity fitTest) {
        if (fitTest == null) {
            return "";
        }
        String result = "SATISFACTORIO".equalsIgnoreCase(fitTest.getFitTestResult())
                ? "Satisfatório"
                : "INSATISFACTORIO".equalsIgnoreCase(fitTest.getFitTestResult())
                        ? "Insatisfatório"
                        : "Resultado do ensaio não informado";
        String respiratorLabel = Boolean.TRUE.equals(fitTest.getRespiratorEvaluatedWithoutValve())
                ? "Respirador avaliado sem válvula"
                : Boolean.FALSE.equals(fitTest.getRespiratorEvaluatedWithoutValve())
                        ? "Respirador avaliado com válvula"
                        : "Respirador não informado";
        String typeModel = (fitTest.getRespiratorType() == null || fitTest.getRespiratorType().isBlank() ? "Não informado" : fitTest.getRespiratorType())
                + " / " + (fitTest.getRespiratorModel() == null || fitTest.getRespiratorModel().isBlank() ? "Não informado" : fitTest.getRespiratorModel());
        return result
                + "\nRespirador: " + respiratorLabel
                + "\nTipo / Modelo: " + typeModel.trim()
                + "\nCA: " + (fitTest.getRespiratorCa() == null || fitTest.getRespiratorCa().isBlank() ? "Não informado" : fitTest.getRespiratorCa());
    }

    private void applyUrineData(ExamEntity exam, ToxicologicalUrineExamRequest request) {
        validateUrineRequest(request);
        exam.setEmployeeName(request.employeeName());
        exam.setEmployeeRegistration(request.employeeRegistration());
        exam.setEmployeeCpf(request.employeeCpf());
        exam.setEmployeeBirthDate(request.employeeBirthDate());
        exam.setCompanyId(request.companyId());
        exam.setCompanyName(request.companyName());
        exam.setArea(request.area());
        exam.setContact(request.contact());
        exam.setTechnicianId(request.technicianId());
        exam.setTechnicianName(request.technicianName());
        exam.setTechnicianCoren(request.technicianCoren());
        exam.setReason(request.reason());
        exam.setPerformedAt(LocalDateTime.of(request.collectionDate(), request.collectionTime()));
        exam.setFinalResult(request.finalResult());

        var urine = exam.getToxicologicalUrineExam();
        if (urine == null) {
            urine = new ToxicologicalUrineExamEntity();
            exam.setToxicologicalUrineExam(urine);
        }

        urine.setCollectionDate(request.collectionDate());
        urine.setCollectionTime(request.collectionTime());
        urine.setTemperatureCelsius(request.temperatureCelsius());
        urine.setMedications(request.medications());
        urine.setUrineResult(request.urineResult());
        urine.setPositiveFor(request.positiveFor());
        urine.setObservation(request.observation());
        urine.setExaminerSignatureName(request.examinerSignatureName());
    }

    private void applyBreathalyzerData(ExamEntity exam, BreathalyzerExamRequest request) {
        validateBreathalyzerRequest(request);
        exam.setEmployeeName(request.employeeName());
        exam.setEmployeeRegistration(request.employeeRegistration());
        exam.setEmployeeCpf(request.employeeCpf());
        exam.setEmployeeBirthDate(request.employeeBirthDate());
        exam.setCompanyId(request.companyId());
        exam.setCompanyName(request.companyName());
        exam.setArea(request.area());
        exam.setContact(request.contact());
        exam.setTechnicianId(request.technicianId());
        exam.setTechnicianName(request.technicianName());
        exam.setTechnicianCoren(request.technicianCoren());
        exam.setReason(request.reason());
        exam.setPerformedAt(request.examDateTime());
        exam.setFinalResult(request.finalResult());

        var breathalyzer = exam.getBreathalyzerExam();
        if (breathalyzer == null) {
            breathalyzer = new BreathalyzerExamEntity();
            exam.setBreathalyzerExam(breathalyzer);
        }

        breathalyzer.setPerformedAt(request.examDateTime());
        breathalyzer.setDeviceNumber(request.deviceNumber());
        breathalyzer.setDetectedValue(new BigDecimal(request.detectedValue()));
        breathalyzer.setTestNumber(request.testNumber());
        breathalyzer.setOccurrences(request.occurrences());
        breathalyzer.setExaminerSignatureName(request.examinerSignatureName());
    }

    private void validateExam(ExamEntity exam) {
        if (exam.getExamType() == ExamType.TOXICOLOGICO_URINA) {
            var urine = exam.getToxicologicalUrineExam();
            if (urine == null) {
                throw new IllegalArgumentException("Dados do exame toxicológico não informados.");
            }
            validateUrineRequest(
                    new ToxicologicalUrineExamRequest(
                            exam.getEmployeeId(),
                            exam.getEmployeeName(),
                            exam.getEmployeeRegistration(),
                            exam.getEmployeeCpf(),
                            exam.getEmployeeBirthDate(),
                            exam.getCompanyId(),
                            exam.getCompanyName(),
                            exam.getArea(),
                            exam.getContact(),
                            exam.getTechnicianId(),
                            exam.getTechnicianName(),
                            exam.getTechnicianCoren(),
                            exam.getReason(),
                            urine.getCollectionDate(),
                            urine.getCollectionTime(),
                            urine.getTemperatureCelsius(),
                            urine.getMedications(),
                            urine.getUrineResult(),
                            urine.getPositiveFor(),
                            urine.getObservation(),
                            exam.getFinalResult(),
                            urine.getExaminerSignatureName()
                    )
            );
        }
        if (exam.getExamType() == ExamType.ETILOMETRO) {
            var breathalyzer = exam.getBreathalyzerExam();
            if (breathalyzer == null) {
                throw new IllegalArgumentException("Dados do etilômetro não informados.");
            }
            validateBreathalyzerRequest(
                    new BreathalyzerExamRequest(
                            exam.getEmployeeId(),
                            exam.getEmployeeName(),
                            exam.getEmployeeRegistration(),
                            exam.getEmployeeCpf(),
                            exam.getEmployeeBirthDate(),
                            exam.getCompanyId(),
                            exam.getCompanyName(),
                            exam.getArea(),
                            exam.getContact(),
                            exam.getTechnicianId(),
                            exam.getTechnicianName(),
                            exam.getTechnicianCoren(),
                            exam.getReason(),
                            breathalyzer.getPerformedAt(),
                            breathalyzer.getDeviceNumber(),
                            breathalyzer.getDetectedValue().toString(),
                            breathalyzer.getTestNumber(),
                            breathalyzer.getOccurrences(),
                            exam.getFinalResult(),
                            breathalyzer.getExaminerSignatureName()
                    )
            );
        }
        if (exam.getExamType() == ExamType.RESPIRATOR_FIT_TEST) {
            var fitTest = exam.getRespiratorFitTest();
            if (fitTest == null) {
                throw new IllegalArgumentException("Dados do ensaio de vedação não informados.");
            }
            requireText(exam.getEmployeeId(), "Empregado");
            requireText(exam.getTechnicianId(), "Examinador");
            requireText(exam.getReason(), "Motivo do teste");
            requireNotNull(exam.getPerformedAt(), "Data e hora do ensaio");
            requireText(fitTest.getSensitiveTestType(), "Tipo de teste sensitivo");
            requireText(fitTest.getRespiratorModel(), "Modelo do respirador");
            requireText(fitTest.getRespiratorCa(), "C.A. do respirador");
            requireText(fitTest.getRespiratorType(), "Tipo do respirador");
            requireText(fitTest.getRespiratorSize(), "Tamanho do respirador");
            requireNotNull(fitTest.getPumpCount(), "Número de bombeadas");
            requireText(fitTest.getFitTestResult(), "Resultado do ensaio");
        }
    }

    private void validateUrineRequest(ToxicologicalUrineExamRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dados do exame toxicológico são obrigatórios.");
        }
        requireText(request.employeeId(), "Empregado");
        requireText(request.technicianId(), "Examinador");
        requireText(request.reason(), "Motivo do teste");
        requireText(request.companyName(), "Empresa");
        requireNotNull(request.collectionDate(), "Data da coleta");
        requireNotNull(request.collectionTime(), "Hora da coleta");
        requireNotNull(request.temperatureCelsius(), "Temperatura da urina");
        requireNotNull(request.urineResult(), "Resultado do teste de urina");
        requireText(request.finalResult(), "Resultado final");

        if (request.urineResult() == UrineResult.POSITIVE && isBlank(request.positiveFor())) {
            throw new IllegalArgumentException("Positivo, para deve ser informado quando o resultado da urina for positivo.");
        }
    }

    private void validateBreathalyzerRequest(BreathalyzerExamRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dados do exame de etilômetro são obrigatórios.");
        }
        requireText(request.employeeId(), "Empregado");
        requireText(request.technicianId(), "Examinador");
        requireText(request.reason(), "Motivo do teste");
        requireNotNull(request.examDateTime(), "Data e hora do etilômetro");
        requireText(request.deviceNumber(), "Número do etilômetro");
        requireText(request.detectedValue(), "Valor detectado");
        requireText(request.testNumber(), "Número do teste");
        requireText(request.finalResult(), "Resultado final");
    }

    private ExamEntity findExam(Long id) {
        return examRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exame não encontrado: " + id));
    }

    private ExamResponse map(ExamEntity exam) {
        var details = new java.util.LinkedHashMap<String, Object>();
        details.put("employeeRegistration", exam.getEmployeeRegistration());
        details.put("employeeCpf", exam.getEmployeeCpf());
        details.put("employeeBirthDate", exam.getEmployeeBirthDate());
        details.put("area", exam.getArea());
        details.put("contact", exam.getContact());
        details.put("technicianCoren", exam.getTechnicianCoren());

        if (exam.getExamType() == ExamType.TOXICOLOGICO_URINA && exam.getToxicologicalUrineExam() != null) {
            var urine = exam.getToxicologicalUrineExam();
            details.put("collectionDate", urine.getCollectionDate());
            details.put("collectionTime", urine.getCollectionTime());
            details.put("temperatureCelsius", urine.getTemperatureCelsius());
            details.put("medications", urine.getMedications());
            details.put("urineResult", urine.getUrineResult());
            details.put("positiveFor", urine.getPositiveFor());
            details.put("observation", urine.getObservation());
            details.put("examinerSignatureName", urine.getExaminerSignatureName());
        }

        if (exam.getExamType() == ExamType.RESPIRATOR_FIT_TEST && exam.getRespiratorFitTest() != null) {
            var fitTest = exam.getRespiratorFitTest();
            details.put("employeeR3", fitTest.getEmployeeR3());
            details.put("extension", fitTest.getExtension());
            details.put("sectorSignal", fitTest.getSectorSignal());
            details.put("jobFunction", fitTest.getJobFunction());
            details.put("sensitiveTestType", fitTest.getSensitiveTestType());
            details.put("sensitiveTestOther", fitTest.getSensitiveTestOther());
            details.put("respiratorEvaluatedWithoutValve", fitTest.getRespiratorEvaluatedWithoutValve());
            details.put("respiratorModel", fitTest.getRespiratorModel());
            details.put("respiratorCa", fitTest.getRespiratorCa());
            details.put("respiratorType", fitTest.getRespiratorType());
            details.put("respiratorSize", fitTest.getRespiratorSize());
            details.put("filter1Model", fitTest.getFilter1Model());
            details.put("filter1Ca", fitTest.getFilter1Ca());
            details.put("filter1IndicatedDate", fitTest.getFilter1IndicatedDate());
            details.put("filter2Model", fitTest.getFilter2Model());
            details.put("filter2Ca", fitTest.getFilter2Ca());
            details.put("filter2IndicatedDate", fitTest.getFilter2IndicatedDate());
            details.put("pumpCount", fitTest.getPumpCount());
            details.put("visionCorrection", fitTest.getVisionCorrection());
            details.put("positivePressureTest", fitTest.getPositivePressureTest());
            details.put("negativePressureTest", fitTest.getNegativePressureTest());
            details.put("fitTestResult", fitTest.getFitTestResult());
            details.put("exercise1NormalBreathing", fitTest.getExercise1NormalBreathing());
            details.put("exercise2DeepBreathing", fitTest.getExercise2DeepBreathing());
            details.put("exercise3HeadSideToSide", fitTest.getExercise3HeadSideToSide());
            details.put("exercise4HeadUpDown", fitTest.getExercise4HeadUpDown());
            details.put("exercise5ReadText", fitTest.getExercise5ReadText());
            details.put("exercise6WalkInPlace", fitTest.getExercise6WalkInPlace());
            details.put("exercise7NormalBreathingAgain", fitTest.getExercise7NormalBreathingAgain());
            details.put("comments", fitTest.getComments());
            details.put("riskAgents", fitTest.getRiskAgents());
            details.put("usageHoursPerDay", fitTest.getUsageHoursPerDay());
            details.put("usageDaysPerWeek", fitTest.getUsageDaysPerWeek());
            details.put("physicalEffortOver17kg", fitTest.getPhysicalEffortOver17kg());
            details.put("respiratorAcceptance", fitTest.getRespiratorAcceptance());
            details.put("testOperatorName", fitTest.getTestOperatorName());
            details.put("testOperatorRegistration", fitTest.getTestOperatorRegistration());
            details.put("employeeSignature", fitTest.getEmployeeSignature());
            details.put("adaptationApproved", fitTest.getAdaptationApproved());
            details.put("adaptationDate", fitTest.getAdaptationDate());
            details.put("adaptationSignature", fitTest.getAdaptationSignature());
            details.put("medicalFacialDeformities", fitTest.getMedicalFacialDeformities());
            details.put("medicalPulmonaryDiseases", fitTest.getMedicalPulmonaryDiseases());
            details.put("medicalCardiovascularDiseases", fitTest.getMedicalCardiovascularDiseases());
            details.put("medicalNeurologicalDiseases", fitTest.getMedicalNeurologicalDiseases());
            details.put("medicalPsychiatricConditions", fitTest.getMedicalPsychiatricConditions());
            details.put("medicalOtherConditions", fitTest.getMedicalOtherConditions());
            details.put("medicalOtherDescription", fitTest.getMedicalOtherDescription());
            details.put("spirometryPerformed", fitTest.getSpirometryPerformed());
            details.put("spirometryDate", fitTest.getSpirometryDate());
            details.put("spirometryResult", fitTest.getSpirometryResult());
            details.put("spirometryDescription", fitTest.getSpirometryDescription());
            details.put("medicalEvaluationResult", fitTest.getMedicalEvaluationResult());
            details.put("medicalRestrictionType", fitTest.getMedicalRestrictionType());
            details.put("nextTestDate", fitTest.getNextTestDate());
            details.put("nextSpirometryDate", fitTest.getNextSpirometryDate());
            details.put("medicalEvaluationCity", fitTest.getMedicalEvaluationCity());
            details.put("medicalEvaluationDate", fitTest.getMedicalEvaluationDate());
            details.put("medicalSignature", fitTest.getMedicalSignature());
            details.put("nexoResult", buildNexoResult(fitTest));
        }

        if (exam.getExamType() == ExamType.ETILOMETRO && exam.getBreathalyzerExam() != null) {
            var breathalyzer = exam.getBreathalyzerExam();
            details.put("examDateTime", breathalyzer.getPerformedAt());
            details.put("deviceNumber", breathalyzer.getDeviceNumber());
            details.put("detectedValue", breathalyzer.getDetectedValue());
            details.put("testNumber", breathalyzer.getTestNumber());
            details.put("occurrences", breathalyzer.getOccurrences());
            details.put("examinerSignatureName", breathalyzer.getExaminerSignatureName());
        }

        return new ExamResponse(
                exam.getId(),
                exam.getExamType(),
                exam.getEmployeeId(),
                exam.getEmployeeName(),
                exam.getCompanyName(),
                exam.getTechnicianName(),
                exam.getReason(),
                exam.getStatus(),
                exam.getFinalResult(),
                exam.getCreatedAt(),
                exam.getUpdatedAt(),
                exam.getPerformedAt(),
                details
        );
    }

    private void requireText(String value, String fieldName) {
        if (isBlank(value)) {
            throw new IllegalArgumentException(fieldName + " é obrigatório.");
        }
    }

    private void requireNotNull(Object value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " é obrigatório.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
