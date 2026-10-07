package br.com.occupational.exams.employee;

import java.time.LocalDate;

public record EmployeeUpsertRequest(
        String fullName,
        String cpf,
        String registration,
        String companyId,
        String area,
        String phone,
        String email,
        LocalDate birthDate,
        String position,
        String sector,
        Boolean active
) {
}
