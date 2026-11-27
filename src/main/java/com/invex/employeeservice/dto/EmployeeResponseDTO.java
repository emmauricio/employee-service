package com.invex.employeeservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.employeeservice.constant.AppConstants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeResponseDTO {

    private Long id;
    private String firstName;
    private String middleName;
    private String paternalLastName;
    private String maternalLastName;
    private Integer age;
    private String gender;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = AppConstants.DATE_FORMAT)
    private LocalDate birthDate;

    private String position;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = AppConstants.TIMESTAMP_FORMAT)
    private LocalDateTime createdAt;

    private Boolean active;
}
