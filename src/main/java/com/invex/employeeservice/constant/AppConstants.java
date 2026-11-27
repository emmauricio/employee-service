package com.invex.employeeservice.constant;

public final class AppConstants {

    private AppConstants() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static final String API_V1_EMPLOYEES = "/api/v1/employees";
    public static final String DATE_FORMAT = "dd-MM-yyyy";
    public static final String TIMESTAMP_FORMAT = "dd-MM-yyyy HH:mm:ss";
    public static final String EMPLOYEE_NOT_FOUND = "Employee not found with id: ";
    public static final String EMPTY_EMPLOYEE_LIST = "Employee list cannot be empty";
}
