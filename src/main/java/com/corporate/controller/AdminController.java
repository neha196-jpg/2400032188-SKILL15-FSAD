package com.corporate.controller;

import com.corporate.dto.EmployeeDTO;
import com.corporate.entity.Employee;
import com.corporate.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "*", maxAge = 3600)
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private EmployeeRepository employeeRepository;

    @PostMapping("/add")
    public ResponseEntity<?> addEmployee(@RequestBody EmployeeDTO employeeDTO) {
        try {
            Employee employee = Employee.builder()
                    .name(employeeDTO.getName())
                    .email(employeeDTO.getEmail())
                    .department(employeeDTO.getDepartment())
                    .position(employeeDTO.getPosition())
                    .build();

            Employee savedEmployee = employeeRepository.save(employee);
            log.info("Employee added successfully: {}", savedEmployee.getId());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Employee added successfully");
        } catch (Exception ex) {
            log.error("Error adding employee: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Failed to add employee: " + ex.getMessage());
        }
    }
}
