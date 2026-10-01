package br.com.occupational.exams.examination;

import br.com.occupational.exams.examination.toxicological.ToxicologicalUrineExamRequest;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/examinations", produces = MediaType.APPLICATION_JSON_VALUE)
public class ToxicologicalExamAliasController {

    private final ExamService examService;

    public ToxicologicalExamAliasController(ExamService examService) {
        this.examService = examService;
    }

    @PostMapping(path = "/toxicological", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ExamResponse createToxicologicalExam(@RequestBody ToxicologicalUrineExamRequest request) {
        return examService.createExam(request);
    }
}