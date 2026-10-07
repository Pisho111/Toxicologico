package br.com.occupational.exams.employee;

import java.time.LocalDate;

public record EmployeeView(
        Long id,
        String fullName,
        String cpf,
        String registration,
        String companyId,
        String companyName,
        String area,
        String phone,
        String email,
        LocalDate birthDate,
        String position,
        String sector,
        boolean active
) {
}
