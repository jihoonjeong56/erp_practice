package com.example.erp.domain.employee.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class EmployeeCreateRequest {

    @NotBlank(message = "사원번호는 필수입니다.")
    private String empNo;

    @NotBlank(message = "직원명은 필수입니다.")
    private String empName;

    @NotBlank(message = "이메일 형식이 올바르지 않습니다.")
    @Email(message = "이메일 형식이 올바르지 않습니다.")
    private String email;

    private String phone;

    @NotNull(message = "부서는 필수 입니다.")
    private Long deptId;

    @NotNull(message = "직급은 필수 입니다.")
    private Long positionId;

    @NotNull(message = "입사일은 필수입니다.")
    private LocalDateTime hireDate;
}
