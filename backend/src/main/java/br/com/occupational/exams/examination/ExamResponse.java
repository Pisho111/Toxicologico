package br.com.occupational.exams.examination;

import br.com.occupational.exams.examination.common.ExamStatus;
import br.com.occupational.exams.examination.common.ExamType;

import java.time.LocalDateTime;
import java.util.Map;

public record ExamResponse(
        Long id,
        ExamType examType,
        String employeeId,
        String employeeName,
        String companyName,
        String technicianName,
        String reason,
        ExamStatus status,
        String finalResult,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime performedAt,
        Map<String, Object> details
) {
}
