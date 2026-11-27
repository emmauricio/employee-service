package com.invex.employeeservice.service;

import com.invex.employeeservice.dto.EmployeeRequestDTO;
import com.invex.employeeservice.dto.EmployeeResponseDTO;
import com.invex.employeeservice.dto.EmployeeUpdateDTO;

import java.util.List;

public interface EmployeeService {

    List<EmployeeResponseDTO> getAllEmployees();

    EmployeeResponseDTO getEmployeeById(Long id);

    List<EmployeeResponseDTO> createEmployees(List<EmployeeRequestDTO> employeeRequests, String idempotencyKey);

    EmployeeResponseDTO updateEmployee(Long id, EmployeeUpdateDTO employeeUpdateDTO);

    void deleteEmployee(Long id);

    List<EmployeeResponseDTO> searchEmployeesByName(String name);
}
