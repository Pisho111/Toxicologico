package br.com.occupational.exams.comfortsurvey;

import br.com.occupational.exams.auth.AuthAuditEventType;
import br.com.occupational.exams.auth.AuthAuditService;
import br.com.occupational.exams.auth.AuthenticatedUser;
import br.com.occupational.exams.auth.UserEntity;
import br.com.occupational.exams.auth.UserRepository;
import br.com.occupational.exams.employee.EmployeeEntity;
import br.com.occupational.exams.employee.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Service
public class ComfortSurveyService {

    private final ComfortSurveyRepository surveys;
    private final EmployeeRepository employees;
    private final UserRepository users;
    private final AuthAuditService audit;

    public ComfortSurveyService(ComfortSurveyRepository surveys, EmployeeRepository employees,
                                UserRepository users, AuthAuditService audit) {
        this.surveys = surveys;
        this.employees = employees;
        this.users = users;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public Page<ComfortSurveyView> list(Long employeeId, LocalDate fromDate, LocalDate toDate, int page, int size) {
        validatePeriod(fromDate, toDate);
        return surveys.search(employeeId, fromDate, toDate, pageRequest(page, size)).map(ComfortSurveyView::from);
    }

    @Transactional(readOnly = true)
    public Page<ComfortSurveyView> history(Long employeeId, int page, int size) {
        return surveys.search(employeeId, null, null, pageRequest(page, size)).map(ComfortSurveyView::from);
    }

    @Transactional
    public ComfortSurveyView create(AuthenticatedUser actor, ComfortSurveyRequest request) {
        EmployeeEntity employee = employees.findById(request.employeeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Empregado não encontrado."));
        if (!employee.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível registrar pesquisa para empregado inativo.");
        }
        validateOther(request);
        UserEntity professional = findUser(actor.id());

        HearingProtectorComfortSurveyEntity survey = new HearingProtectorComfortSurveyEntity();
        survey.setEmployee(employee);
        survey.setEmployeeNameSnapshot(employee.getFullName());
        survey.setEmployeeRegistrationSnapshot(employee.getRegistration());
        apply(survey, request);
        survey.setCreatedBy(professional);
        survey.setCreatedByNameSnapshot(professional.getFullName());
        survey.setUpdatedBy(professional);
        survey.setUpdatedByNameSnapshot(professional.getFullName());
        survey = surveys.saveAndFlush(survey);
        audit.recordDetails(AuthAuditEventType.COMFORT_SURVEY_CREATED, professional, "Pesquisa de conforto #" + survey.getId());
        return ComfortSurveyView.from(survey);
    }

    @Transactional
    public ComfortSurveyView update(AuthenticatedUser actor, Long id, ComfortSurveyRequest request) {
        HearingProtectorComfortSurveyEntity survey = find(id);
        EmployeeEntity employee = employees.findById(request.employeeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Empregado não encontrado."));
        validateOther(request);
        UserEntity professional = findUser(actor.id());

        survey.setEmployee(employee);
        survey.setEmployeeNameSnapshot(employee.getFullName());
        survey.setEmployeeRegistrationSnapshot(employee.getRegistration());
        apply(survey, request);
        survey.setUpdatedBy(professional);
        survey.setUpdatedByNameSnapshot(professional.getFullName());
        surveys.saveAndFlush(survey);
        audit.recordDetails(AuthAuditEventType.COMFORT_SURVEY_UPDATED, professional, "Pesquisa de conforto #" + id);
        return ComfortSurveyView.from(survey);
    }

    @Transactional(readOnly = true)
    public HearingProtectorComfortSurveyEntity findEntity(Long id) {
        return find(id);
    }

    @Transactional(readOnly = true)
    public ComfortSurveyView get(Long id) {
        return ComfortSurveyView.from(find(id));
    }

    @Transactional
    public void recordPdfGenerated(AuthenticatedUser actor, Long id) {
        UserEntity professional = findUser(actor.id());
        find(id);
        audit.recordDetails(AuthAuditEventType.COMFORT_SURVEY_PDF_GENERATED, professional,
                "PDF da pesquisa de conforto #" + id);
    }

    @Transactional(readOnly = true)
    public ComfortSurveyEmployeePage searchEmployees(String rawQuery, int page, int size) {
        String query = rawQuery == null ? "" : rawQuery.trim();
        if (query.length() < 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe pelo menos 3 caracteres para pesquisar.");
        }
        var pageable = pageRequest(page, Math.min(size, 20));
        var result = employees.search(query, true, pageable);
        return new ComfortSurveyEmployeePage(result.getTotalElements(), result.getTotalPages(), result.getNumber(),
                result.getSize(), result.getContent().stream()
                .map(employee -> new ComfortSurveyEmployeeOption(employee.getId(), employee.getFullName(), employee.getRegistration()))
                .toList());
    }

    private void apply(HearingProtectorComfortSurveyEntity survey, ComfortSurveyRequest request) {
        survey.setSurveyDate(request.surveyDate());
        survey.setProtectorModel(request.protectorModel());
        survey.setComfortAnswer(request.comfortAnswer());
        survey.setFitAnswer(request.fitAnswer());
        survey.setAllDayAnswer(request.allDayAnswer());
        survey.setHearingAnswer(request.hearingAnswer());
        survey.setDiscomfortAnswer(request.discomfortAnswer());
        survey.setDiscomfortOther(request.discomfortAnswer() == ComfortSurveyOptions.DiscomfortAnswer.OTHER
                ? request.discomfortOther().trim() : null);
        survey.setComments(request.comments() == null || request.comments().isBlank() ? null : request.comments().trim());
    }

    private void validateOther(ComfortSurveyRequest request) {
        if (request.discomfortAnswer() == ComfortSurveyOptions.DiscomfortAnswer.OTHER
                && (request.discomfortOther() == null || request.discomfortOther().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Especifique o incômodo selecionado como Outro.");
        }
    }

    private void validatePeriod(LocalDate fromDate, LocalDate toDate) {
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data inicial deve ser anterior à data final.");
        }
    }

    private PageRequest pageRequest(int page, int size) {
        return PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50));
    }

    private HearingProtectorComfortSurveyEntity find(Long id) {
        return surveys.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private UserEntity findUser(Long id) {
        return users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}