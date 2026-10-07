package br.com.occupational.exams.attendance;

import br.com.occupational.exams.document.PdfDocumentService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(path = "/api/attendances", produces = MediaType.APPLICATION_JSON_VALUE)
public class AttendanceController {

    private final AttendanceService service;
    private final PdfDocumentService pdfDocumentService;

    public AttendanceController(AttendanceService service, PdfDocumentService pdfDocumentService) {
        this.service = service;
        this.pdfDocumentService = pdfDocumentService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public AttendanceResponse create(@Valid @RequestBody AttendanceRequests.Create request) {
        return service.create(request);
    }

    @GetMapping
    public List<AttendanceResponse> list() {
        return service.list();
    }

    @GetMapping("/filter")
    public List<AttendanceResponse> filter(
            @RequestParam(required = false) String employeeId,
            @RequestParam(required = false) String companyId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) AttendanceStatus status
    ) {
        return service.filter(employeeId, companyId, fromDate, toDate, status);
    }

    @GetMapping("/employee/{employeeId}")
    public List<AttendanceResponse> findByEmployee(@PathVariable String employeeId) {
        return service.findByEmployee(employeeId);
    }

    @GetMapping("/{id}")
    public AttendanceResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PatchMapping(path = "/{id}/nursing", consumes = MediaType.APPLICATION_JSON_VALUE)
    public AttendanceResponse updateNursing(@PathVariable Long id,
                                             @RequestBody AttendanceRequests.NursingPatch request) {
        return service.updateNursing(id, request);
    }

    @PatchMapping(path = "/{id}/medical", consumes = MediaType.APPLICATION_JSON_VALUE)
    public AttendanceResponse updateMedical(@PathVariable Long id,
                                             @RequestBody AttendanceRequests.MedicalPatch request) {
        return service.updateMedical(id, request);
    }

    @GetMapping(path = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        var attendance = service.findEntity(id);
        byte[] pdf = pdfDocumentService.renderAttendancePdf(attendance);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"atendimento-" + id + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
