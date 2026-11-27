package com.invex.employeeservice.mapper;

import com.invex.employeeservice.dto.EmployeeRequestDTO;
import com.invex.employeeservice.dto.EmployeeResponseDTO;
import com.invex.employeeservice.dto.EmployeeUpdateDTO;
import com.invex.employeeservice.model.Employee;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class EmployeeMapper {

    public Employee toEntity(EmployeeRequestDTO dto) {
        return Employee.builder()
                .firstName(dto.getFirstName())
                .middleName(dto.getMiddleName())
                .paternalLastName(dto.getPaternalLastName())
                .maternalLastName(dto.getMaternalLastName())
                .age(dto.getAge())
                .gender(dto.getGender())
                .birthDate(dto.getBirthDate())
                .position(dto.getPosition())
                .active(dto.getActive() != null ? dto.getActive() : Boolean.TRUE)
                .build();
    }

    public EmployeeResponseDTO toResponseDTO(Employee entity) {
        return EmployeeResponseDTO.builder()
                .id(entity.getId())
                .firstName(entity.getFirstName())
                .middleName(entity.getMiddleName())
                .paternalLastName(entity.getPaternalLastName())
                .maternalLastName(entity.getMaternalLastName())
                .age(entity.getAge())
                .gender(entity.getGender())
                .birthDate(entity.getBirthDate())
                .position(entity.getPosition())
                .createdAt(entity.getCreatedAt())
                .active(entity.getActive())
                .build();
    }

    public void updateEntityFromDTO(EmployeeUpdateDTO dto, Employee entity) {
        Optional.ofNullable(dto.getFirstName()).filter(s -> !s.isBlank()).ifPresent(entity::setFirstName);
        Optional.ofNullable(dto.getMiddleName()).ifPresent(entity::setMiddleName);
        Optional.ofNullable(dto.getPaternalLastName()).filter(s -> !s.isBlank()).ifPresent(entity::setPaternalLastName);
        Optional.ofNullable(dto.getMaternalLastName()).ifPresent(entity::setMaternalLastName);
        Optional.ofNullable(dto.getAge()).ifPresent(entity::setAge);
        Optional.ofNullable(dto.getGender()).filter(s -> !s.isBlank()).ifPresent(entity::setGender);
        Optional.ofNullable(dto.getBirthDate()).ifPresent(entity::setBirthDate);
        Optional.ofNullable(dto.getPosition()).filter(s -> !s.isBlank()).ifPresent(entity::setPosition);
        Optional.ofNullable(dto.getActive()).ifPresent(entity::setActive);
    }
}
