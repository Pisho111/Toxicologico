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
