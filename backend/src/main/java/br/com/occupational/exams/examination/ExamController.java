package br.com.occupational.exams.examination;

import br.com.occupational.exams.examination.breathalyzer.BreathalyzerExamRequest;
import br.com.occupational.exams.examination.toxicological.ToxicologicalUrineExamRequest;
import org.springframework.http.MediaType;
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

    public ExamController(ExamService examService) {
        this.examService = examService;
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
}
