package br.com.occupational.exams.employee;

import br.com.occupational.exams.company.CompanyEntity;
import br.com.occupational.exams.company.CompanyRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employees;
    private final CompanyRepository companies;

    public EmployeeService(EmployeeRepository employees, CompanyRepository companies) {
        this.employees = employees;
        this.companies = companies;
    }

    @Transactional(readOnly = true)
    public EmployeePage search(String rawQuery, Boolean active, int page, int size) {
        String query = normalizeQuery(rawQuery);
        Pageable pageable = PageRequest.of(Math.max(page, 0), clampSize(size));
        Page<EmployeeEntity> result = employees.search(query, active, pageable);

        List<EmployeeSearchItem> content = result.getContent().stream()
                .map(this::toSearchItem)
                .toList();

        return new EmployeePage(
                result.getTotalElements(),
                result.getTotalPages(),
                result.getNumber(),
                result.getSize(),
                employees.countByActive(true),
                employees.countByActive(false),
                content
        );
    }

    @Transactional(readOnly = true)
    public EmployeeView get(Long id) {
        return toView(find(id));
    }

    @Transactional
    public EmployeeView create(EmployeeUpsertRequest request) {
        validate(request, null);
        EmployeeEntity employee = new EmployeeEntity();
        apply(employee, request);
        return toView(employees.save(employee));
    }

    @Transactional
    public EmployeeView update(Long id, EmployeeUpsertRequest request) {
        validate(request, id);
        EmployeeEntity employee = find(id);
        apply(employee, request);
        return toView(employees.save(employee));
    }

    @Transactional
    public EmployeeView setActive(Long id, boolean active) {
        EmployeeEntity employee = find(id);
        employee.setActive(active);
        return toView(employees.save(employee));
    }

    private EmployeeEntity find(Long id) {
        return employees.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Empregado não encontrado: " + id));
    }

    private void apply(EmployeeEntity employee, EmployeeUpsertRequest request) {
        employee.setFullName(request.fullName().trim());
        employee.setCpf(request.cpf().trim());
        employee.setCpfDigits(digitsOnly(request.cpf()));
        employee.setRegistration(request.registration().trim());
        employee.setCompanyId(request.companyId().trim());
        employee.setArea(blankToNull(request.area()));
        employee.setPhone(blankToNull(request.phone()));
        employee.setEmail(blankToNull(request.email()));
        employee.setBirthDate(request.birthDate());
        employee.setPosition(blankToNull(request.position()));
        employee.setSector(blankToNull(request.sector()));
        if (request.active() != null) {
            employee.setActive(request.active());
        }
    }

    private void validate(EmployeeUpsertRequest request, Long selfId) {
        requireText(request.fullName(), "Nome completo");
        requireText(request.cpf(), "CPF");
        requireText(request.registration(), "Matrícula");
        requireText(request.companyId(), "Empresa");

        companies.findById(request.companyId().trim())
                .orElseThrow(() -> new IllegalArgumentException("Empresa não encontrada."));

        String registration = request.registration().trim();
        boolean duplicated = selfId == null
                ? employees.existsByRegistrationIgnoreCase(registration)
                : employees.existsByRegistrationIgnoreCaseAndIdNot(registration, selfId);
        if (duplicated) {
            throw new IllegalArgumentException("Já existe um empregado com a matrícula " + registration + ".");
        }
    }

    private EmployeeView toView(EmployeeEntity employee) {
        String companyName = companies.findById(employee.getCompanyId())
                .map(CompanyEntity::getName)
                .orElse("Empresa não encontrada");
        return new EmployeeView(
                employee.getId(),
                employee.getFullName(),
                employee.getCpf(),
                employee.getRegistration(),
                employee.getCompanyId(),
                companyName,
                employee.getArea(),
                employee.getPhone(),
                employee.getEmail(),
                employee.getBirthDate(),
                employee.getPosition(),
                employee.getSector(),
                employee.isActive()
        );
    }

    private EmployeeSearchItem toSearchItem(EmployeeEntity employee) {
        String companyName = companies.findById(employee.getCompanyId())
                .map(CompanyEntity::getName)
                .orElse("Empresa não encontrada");
        return new EmployeeSearchItem(
                employee.getId(),
                employee.getFullName(),
                employee.getRegistration(),
                employee.getCpf(),
                employee.getCompanyId(),
                companyName,
                employee.getArea(),
                employee.getPhone(),
                employee.getBirthDate()
        );
    }

    private static String normalizeQuery(String raw) {
        if (raw == null) return null;
        String trimmed = raw.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static int clampSize(int size) {
        return Math.min(Math.max(size, 1), 50);
    }

    private static String digitsOnly(String value) {
        return value == null ? "" : value.replaceAll("\\D", "");
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " é obrigatório.");
        }
    }
}
