package br.com.occupational.exams.employee;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/employees", produces = MediaType.APPLICATION_JSON_VALUE)
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public EmployeePage search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return employeeService.search(query, active, page, size);
    }

    @GetMapping("/{id}")
    public EmployeeView get(@PathVariable Long id) {
        return employeeService.get(id);
    }

    @PostMapping
    public EmployeeView create(@RequestBody EmployeeUpsertRequest request) {
        return employeeService.create(request);
    }

    @PutMapping("/{id}")
    public EmployeeView update(@PathVariable Long id, @RequestBody EmployeeUpsertRequest request) {
        return employeeService.update(id, request);
    }

    @PostMapping("/{id}/activate")
    public EmployeeView activate(@PathVariable Long id) {
        return employeeService.setActive(id, true);
    }

    @PostMapping("/{id}/deactivate")
    public EmployeeView deactivate(@PathVariable Long id) {
        return employeeService.setActive(id, false);
    }
}
