package br.com.occupational.exams.examination.breathalyzer;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record BreathalyzerExamRequest(
        String employeeId,
        String employeeName,
        String employeeRegistration,
        String employeeCpf,
        LocalDate employeeBirthDate,
        String companyId,
        String companyName,
        String area,
        String contact,
        String technicianId,
        String technicianName,
        String technicianCoren,
        String reason,
        LocalDateTime examDateTime,
        String deviceNumber,
        String detectedValue,
        String testNumber,
        String occurrences,
        String finalResult,
        String examinerSignatureName
) {
}
