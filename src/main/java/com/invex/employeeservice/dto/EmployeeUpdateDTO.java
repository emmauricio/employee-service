package com.invex.employeeservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.employeeservice.constant.AppConstants;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Past;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeUpdateDTO {

    private String firstName;
    private String middleName;
    private String paternalLastName;
    private String maternalLastName;

    @Min(value = 18, message = "Age must be at least 18")
    @Max(value = 100, message = "Age must not exceed 100")
    private Integer age;

    private String gender;

    @Past(message = "Birth date must be in the past")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = AppConstants.DATE_FORMAT)
    private LocalDate birthDate;

    private String position;
    private Boolean active;
}
