package br.com.occupational.exams.dashboard;

import br.com.occupational.exams.attendance.AttendanceRepository;
import br.com.occupational.exams.employee.EmployeeRepository;
import br.com.occupational.exams.examination.ExamRepository;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/dashboard", produces = MediaType.APPLICATION_JSON_VALUE)
public class DashboardController {

    private final ExamRepository exams;
    private final AttendanceRepository attendances;
    private final EmployeeRepository employees;

    public DashboardController(ExamRepository exams, AttendanceRepository attendances, EmployeeRepository employees) {
        this.exams = exams;
        this.attendances = attendances;
        this.employees = employees;
    }

    @GetMapping("/stats")
    public DashboardStats stats() {
        return new DashboardStats(
                exams.count(),
                exams.countByStatus("DRAFT"),
                exams.countByStatus("FINALIZED"),
                exams.countByStatus("CANCELLED"),
                exams.countByExamType("TOXICOLOGICO_URINA"),
                exams.countByExamType("ETILOMETRO"),
                attendances.countByStatus("OPEN"),
                attendances.countByStatus("DISCHARGED"),
                employees.countByActive(true),
                employees.countByActive(false)
        );
    }
}
