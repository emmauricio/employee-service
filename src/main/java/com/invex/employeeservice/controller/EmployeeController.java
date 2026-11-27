package com.invex.employeeservice.controller;

import com.invex.employeeservice.constant.AppConstants;
import com.invex.employeeservice.dto.EmployeeRequestDTO;
import com.invex.employeeservice.dto.EmployeeResponseDTO;
import com.invex.employeeservice.dto.EmployeeUpdateDTO;
import com.invex.employeeservice.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(AppConstants.API_V1_EMPLOYEES)
@RequiredArgsConstructor
@Validated
@Tag(name = "Employees", description = "Employee management REST API")
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    @Operation(summary = "Get all registered employees")
    public ResponseEntity<List<EmployeeResponseDTO>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get employee details by ID")
    public ResponseEntity<EmployeeResponseDTO> getEmployeeById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    @PostMapping
    @Operation(summary = "Insert one or multiple employees in a single request")
    public ResponseEntity<List<EmployeeResponseDTO>> createEmployees(
            @RequestBody @Valid List<EmployeeRequestDTO> employeeRequests,
            @Parameter(description = "Unique key to make the request safe to retry. Same key with the same body returns the original response.")
            @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey) {
        List<EmployeeResponseDTO> created = employeeService.createEmployees(employeeRequests, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update all or partial fields of an employee")
    public ResponseEntity<EmployeeResponseDTO> updateEmployee(
            @PathVariable Long id,
            @RequestBody @Valid EmployeeUpdateDTO employeeUpdateDTO) {
        return ResponseEntity.ok(employeeService.updateEmployee(id, employeeUpdateDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an employee by ID")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Search employees by partial name match")
    public ResponseEntity<List<EmployeeResponseDTO>> searchEmployees(@RequestParam(name = "name") String name) {
        return ResponseEntity.ok(employeeService.searchEmployeesByName(name));
    }
}
