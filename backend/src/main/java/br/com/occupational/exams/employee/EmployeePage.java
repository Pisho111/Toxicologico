package br.com.occupational.exams.employee;

import java.util.List;

public record EmployeePage(
        long totalElements,
        int totalPages,
        int page,
        int size,
        long totalActive,
        long totalInactive,
        List<EmployeeSearchItem> content
) {
}
