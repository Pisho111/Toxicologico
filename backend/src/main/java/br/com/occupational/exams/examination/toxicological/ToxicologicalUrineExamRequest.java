package br.com.occupational.exams.examination.toxicological;

import br.com.occupational.exams.examination.common.UrineResult;

import java.time.LocalDate;
import java.time.LocalTime;

public record ToxicologicalUrineExamRequest(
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
        LocalDate collectionDate,
        LocalTime collectionTime,
        Double temperatureCelsius,
        String medications,
        UrineResult urineResult,
        String positiveFor,
        String observation,
        String finalResult,
        String examinerSignatureName
) {
}
