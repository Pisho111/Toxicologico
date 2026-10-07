package br.com.occupational.exams.employee;

import java.time.LocalDate;

public record EmployeeSearchItem(
        Long id,
        String fullName,
        String registration,
        String cpf,
        String companyId,
        String companyName,
        String area,
        String phone,
        LocalDate birthDate
) {
}
