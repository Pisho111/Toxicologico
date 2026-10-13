package br.com.occupational.exams.examination;

import br.com.occupational.exams.document.DocumentEntity;
import br.com.occupational.exams.document.DocumentRepository;
import br.com.occupational.exams.document.DocumentType;
import br.com.occupational.exams.examination.breathalyzer.BreathalyzerExamRequest;
import br.com.occupational.exams.examination.toxicological.ToxicologicalUrineExamRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(path = "/api/exams", produces = MediaType.APPLICATION_JSON_VALUE)
public class ExamController {

    private final ExamService examService;
    private final DocumentRepository documentRepository;

    public ExamController(ExamService examService, DocumentRepository documentRepository) {
        this.examService = examService;
        this.documentRepository = documentRepository;
    }

    @GetMapping
    public List<ExamResponse> listExams() {
        return examService.listExams();
    }

    @GetMapping("/{id}")
    public ExamResponse getExam(@PathVariable Long id) {
        return examService.getExam(id);
    }

    @PostMapping("/toxicological-urine")
    public ExamResponse createToxicologicalExam(@RequestBody ToxicologicalUrineExamRequest request) {
        return examService.createExam(request);
    }

    @PostMapping("/breathalyzer")
    public ExamResponse createBreathalyzerExam(@RequestBody BreathalyzerExamRequest request) {
        return examService.createExam(request);
    }

    @PostMapping("/respirator-fit-test")
    public ExamResponse createRespiratorFitTestExam(@RequestBody RespiratorFitTestRequest request) {
        return examService.createExam(request);
    }

    @PutMapping("/{id}")
    public ExamResponse updateExam(@PathVariable Long id, @RequestBody Object request) {
        return examService.updateExam(id, request);
    }

    @PostMapping("/{id}/finalize")
    public ExamResponse finalizeExam(@PathVariable Long id) {
        return examService.finalizeExam(id);
    }

    @PostMapping("/{id}/cancel")
    public ExamResponse cancelExam(@PathVariable Long id) {
        return examService.cancelExam(id);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        DocumentEntity document = documentRepository.findByExamIdAndDocumentType(id, DocumentType.EXAM_REPORT)
                .orElseThrow(() -> new IllegalArgumentException("Documento não encontrado para o exame: " + id));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + document.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(document.getContentType()))
                .body(document.getContent());
    }
}
