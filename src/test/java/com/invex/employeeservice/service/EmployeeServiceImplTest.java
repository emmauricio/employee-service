package com.invex.employeeservice.service;

import com.invex.employeeservice.dto.EmployeeRequestDTO;
import com.invex.employeeservice.dto.EmployeeResponseDTO;
import com.invex.employeeservice.dto.EmployeeUpdateDTO;
import com.invex.employeeservice.exception.BadRequestException;
import com.invex.employeeservice.exception.IdempotencyConflictException;
import com.invex.employeeservice.exception.ResourceNotFoundException;
import com.invex.employeeservice.mapper.EmployeeMapper;
import com.invex.employeeservice.model.Employee;
import com.invex.employeeservice.repository.EmployeeRepository;
import com.invex.employeeservice.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Spy
    private EmployeeMapper employeeMapper = new EmployeeMapper();

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee sampleEmployee;

    @BeforeEach
    void setUp() {
        sampleEmployee = Employee.builder()
                .id(1L)
                .firstName("Carlos")
                .middleName("Alberto")
                .paternalLastName("Gomez")
                .maternalLastName("Perez")
                .age(32)
                .gender("Male")
                .birthDate(LocalDate.of(1992, 5, 15))
                .position("Senior Java Developer")
                .createdAt(LocalDateTime.now())
                .active(true)
                .build();
    }

    @Test
    void getAllEmployees_ReturnsList() {
        when(employeeRepository.findAll()).thenReturn(List.of(sampleEmployee));

        List<EmployeeResponseDTO> result = employeeService.getAllEmployees();

        assertEquals(1, result.size());
        assertEquals("Carlos", result.get(0).getFirstName());
        verify(employeeRepository, times(1)).findAll();
    }

    @Test
    void getEmployeeById_WhenExists_ReturnsEmployee() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(sampleEmployee));

        EmployeeResponseDTO result = employeeService.getEmployeeById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Senior Java Developer", result.getPosition());
    }

    @Test
    void getEmployeeById_WhenNotExists_ThrowsException() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeeService.getEmployeeById(99L));
    }

    @Test
    void createEmployees_WhenValid_ReturnsCreatedList() {
        EmployeeRequestDTO request = EmployeeRequestDTO.builder()
                .firstName("Carlos")
                .middleName("Alberto")
                .paternalLastName("Gomez")
                .maternalLastName("Perez")
                .age(32)
                .gender("Male")
                .birthDate(LocalDate.of(1992, 5, 15))
                .position("Senior Java Developer")
                .build();

        when(employeeRepository.saveAll(anyList())).thenReturn(List.of(sampleEmployee));

        List<EmployeeResponseDTO> result = employeeService.createEmployees(List.of(request), null);

        assertEquals(1, result.size());
        assertEquals("Carlos", result.get(0).getFirstName());
        verify(employeeRepository, times(1)).saveAll(anyList());
    }

    @Test
    void createEmployees_WhenEmpty_ThrowsBadRequest() {
        assertThrows(BadRequestException.class, () -> employeeService.createEmployees(Collections.emptyList(), "key-1"));
    }

    @Test
    void createEmployees_WithNewIdempotencyKey_CreatesEmployees() {
        when(employeeRepository.saveAll(anyList())).thenReturn(List.of(sampleEmployee));

        List<EmployeeResponseDTO> result = employeeService.createEmployees(List.of(sampleRequest()), "key-1");

        assertEquals("Carlos", result.get(0).getFirstName());
        verify(employeeRepository, times(1)).saveAll(anyList());
    }

    @Test
    void createEmployees_WithRepeatedKeyAndSameBody_ReturnsStoredResponseWithoutInserting() {
        when(employeeRepository.saveAll(anyList())).thenReturn(List.of(sampleEmployee));
        List<EmployeeResponseDTO> first = employeeService.createEmployees(List.of(sampleRequest()), "key-1");

        List<EmployeeResponseDTO> replayed = employeeService.createEmployees(List.of(sampleRequest()), "key-1");

        assertSame(first, replayed);
        verify(employeeRepository, times(1)).saveAll(anyList());
    }

    @Test
    void createEmployees_WithReusedKeyAndDifferentBody_ThrowsConflict() {
        when(employeeRepository.saveAll(anyList())).thenReturn(List.of(sampleEmployee));
        employeeService.createEmployees(List.of(sampleRequest()), "key-1");
        EmployeeRequestDTO different = sampleRequest();
        different.setPosition("Tech Lead");

        assertThrows(IdempotencyConflictException.class,
                () -> employeeService.createEmployees(List.of(different), "key-1"));
        verify(employeeRepository, times(1)).saveAll(anyList());
    }

    private EmployeeRequestDTO sampleRequest() {
        return EmployeeRequestDTO.builder()
                .firstName("Carlos")
                .middleName("Alberto")
                .paternalLastName("Gomez")
                .maternalLastName("Perez")
                .age(32)
                .gender("Male")
                .birthDate(LocalDate.of(1992, 5, 15))
                .position("Senior Java Developer")
                .build();
    }

    @Test
    void updateEmployee_WhenExists_UpdatesFields() {
        EmployeeUpdateDTO updateDTO = EmployeeUpdateDTO.builder()
                .position("Tech Lead")
                .active(false)
                .build();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(sampleEmployee));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        EmployeeResponseDTO result = employeeService.updateEmployee(1L, updateDTO);

        assertEquals("Tech Lead", result.getPosition());
        assertFalse(result.getActive());
    }

    @Test
    void deleteEmployee_WhenExists_DeletesSuccessfully() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(sampleEmployee));

        employeeService.deleteEmployee(1L);

        verify(employeeRepository, times(1)).delete(sampleEmployee);
    }

    @Test
    void searchEmployeesByName_ReturnsMatchingEmployees() {
        when(employeeRepository.searchByName("Car")).thenReturn(List.of(sampleEmployee));

        List<EmployeeResponseDTO> result = employeeService.searchEmployeesByName("Car");

        assertEquals(1, result.size());
        assertEquals("Carlos", result.get(0).getFirstName());
    }
}
