package br.com.occupational.exams.comfortsurvey;

import br.com.occupational.exams.auth.AuthenticatedUser;
import br.com.occupational.exams.document.PdfDocumentService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping(path = "/api/comfort-surveys", produces = MediaType.APPLICATION_JSON_VALUE)
public class ComfortSurveyController {

    private final ComfortSurveyService service;
    private final PdfDocumentService pdfs;

    public ComfortSurveyController(ComfortSurveyService service, PdfDocumentService pdfs) {
        this.service = service;
        this.pdfs = pdfs;
    }

    @GetMapping("/employees")
    public ComfortSurveyEmployeePage searchEmployees(@RequestParam String query,
                                                     @RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "20") int size) {
        return service.searchEmployees(query, page, size);
    }

    @GetMapping
    public org.springframework.data.domain.Page<ComfortSurveyView> list(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return service.list(employeeId, fromDate, toDate, page, size);
    }

    @GetMapping("/employee/{employeeId}")
    public org.springframework.data.domain.Page<ComfortSurveyView> history(
            @PathVariable Long employeeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return service.history(employeeId, page, size);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ComfortSurveyView create(@AuthenticationPrincipal AuthenticatedUser actor,
                                    @Valid @RequestBody ComfortSurveyRequest request) {
        return service.create(actor, request);
    }

    @GetMapping("/{id}")
    public ComfortSurveyView get(@PathVariable Long id) {
        return service.get(id);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ComfortSurveyView update(@AuthenticationPrincipal AuthenticatedUser actor, @PathVariable Long id,
                                    @Valid @RequestBody ComfortSurveyRequest request) {
        return service.update(actor, id, request);
    }

    @GetMapping(path = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> pdf(@AuthenticationPrincipal AuthenticatedUser actor, @PathVariable Long id) {
        var survey = service.findEntity(id);
        byte[] pdf = pdfs.renderComfortSurveyPdf(survey);
        service.recordPdfGenerated(actor, id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"pesquisa-conforto-" + id + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}