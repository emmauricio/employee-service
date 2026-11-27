package com.invex.employeeservice.service.impl;

import com.invex.employeeservice.constant.AppConstants;
import com.invex.employeeservice.dto.EmployeeRequestDTO;
import com.invex.employeeservice.dto.EmployeeResponseDTO;
import com.invex.employeeservice.dto.EmployeeUpdateDTO;
import com.invex.employeeservice.exception.BadRequestException;
import com.invex.employeeservice.exception.IdempotencyConflictException;
import com.invex.employeeservice.exception.ResourceNotFoundException;
import com.invex.employeeservice.mapper.EmployeeMapper;
import com.invex.employeeservice.model.Employee;
import com.invex.employeeservice.repository.EmployeeRepository;
import com.invex.employeeservice.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {

    private static final Duration IDEMPOTENCY_TTL = Duration.ofHours(24);

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;
    private final Map<String, IdempotentResult> idempotentResults = new ConcurrentHashMap<>();

    private record IdempotentResult(List<EmployeeRequestDTO> request, List<EmployeeResponseDTO> response, Instant storedAt) {}

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getAllEmployees() {
        log.debug("Fetching all registered employees");
        return employeeRepository.findAll()
                .stream()
                .map(employeeMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponseDTO getEmployeeById(Long id) {
        log.debug("Fetching employee with id: {}", id);
        Employee employee = findEmployeeOrThrow(id);
        return employeeMapper.toResponseDTO(employee);
    }

    @Override
    @Transactional
    public List<EmployeeResponseDTO> createEmployees(List<EmployeeRequestDTO> employeeRequests, String idempotencyKey) {
        if (employeeRequests == null || employeeRequests.isEmpty()) {
            throw new BadRequestException(AppConstants.EMPTY_EMPLOYEE_LIST);
        }
        if (idempotencyKey == null) {
            return saveEmployees(employeeRequests);
        }
        idempotentResults.values().removeIf(r -> r.storedAt().isBefore(Instant.now().minus(IDEMPOTENCY_TTL)));
        IdempotentResult previous = idempotentResults.get(idempotencyKey);
        if (previous != null) {
            if (!previous.request().equals(employeeRequests)) {
                throw new IdempotencyConflictException(idempotencyKey);
            }
            log.info("Replaying stored response for Idempotency-Key: {}", idempotencyKey);
            return previous.response();
        }
        List<EmployeeResponseDTO> created = saveEmployees(employeeRequests);
        idempotentResults.put(idempotencyKey, new IdempotentResult(List.copyOf(employeeRequests), created, Instant.now()));
        return created;
    }

    private List<EmployeeResponseDTO> saveEmployees(List<EmployeeRequestDTO> employeeRequests) {
        log.info("Creating {} employee(s)", employeeRequests.size());
        List<Employee> entities = employeeRequests.stream()
                .map(employeeMapper::toEntity)
                .toList();
        return employeeRepository.saveAll(entities)
                .stream()
                .map(employeeMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public EmployeeResponseDTO updateEmployee(Long id, EmployeeUpdateDTO employeeUpdateDTO) {
        log.info("Updating employee with id: {}", id);
        Employee existingEmployee = findEmployeeOrThrow(id);
        employeeMapper.updateEntityFromDTO(employeeUpdateDTO, existingEmployee);
        Employee updatedEmployee = employeeRepository.save(existingEmployee);
        return employeeMapper.toResponseDTO(updatedEmployee);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        log.info("Deleting employee with id: {}", id);
        Employee existingEmployee = findEmployeeOrThrow(id);
        employeeRepository.delete(existingEmployee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> searchEmployeesByName(String name) {
        log.debug("Searching employees by name containing: {}", name);
        if (name == null || name.isBlank()) {
            return getAllEmployees();
        }
        return employeeRepository.searchByName(name.trim())
                .stream()
                .map(employeeMapper::toResponseDTO)
                .toList();
    }

    private Employee findEmployeeOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.EMPLOYEE_NOT_FOUND + id));
    }
}
