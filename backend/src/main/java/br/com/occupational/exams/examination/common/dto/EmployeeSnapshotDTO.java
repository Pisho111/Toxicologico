package br.com.occupational.exams.examination.common.dto;

import java.time.LocalDate;

public record EmployeeSnapshotDTO(
    String fullName,
    String cpf,
    String registration,
    String companyName,
    String area,
    String sector,
    String position,
    LocalDate birthDate,
    String phone,
    String email
) {}
