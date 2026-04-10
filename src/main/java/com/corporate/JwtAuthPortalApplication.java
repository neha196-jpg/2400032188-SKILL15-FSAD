package com.corporate;

import com.corporate.entity.User;
import com.corporate.entity.Employee;
import com.corporate.entity.Role;
import com.corporate.repository.EmployeeRepository;
import com.corporate.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class JwtAuthPortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(JwtAuthPortalApplication.class, args);
    }

    /**
     * Initialize database with default users for testing
     */
    @Bean
    public CommandLineRunner initializeData(
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (userRepository.findByUsername("admin").isEmpty()) {
                User adminUser = User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin123"))
                        .role(Role.ADMIN)
                        .enabled(true)
                        .build();
                userRepository.save(adminUser);
                System.out.println("Admin user created: admin / admin123");
            }

            if (userRepository.findByUsername("employee").isEmpty()) {
                User employeeUser = User.builder()
                        .username("employee")
                        .password(passwordEncoder.encode("emp123"))
                        .role(Role.EMPLOYEE)
                        .enabled(true)
                        .build();
                userRepository.save(employeeUser);
                System.out.println("Employee user created: employee / emp123");
            }

            if (employeeRepository.count() == 0) {
                employeeRepository.save(Employee.builder()
                        .name("Alice Johnson")
                        .email("alice.johnson@company.com")
                        .department("IT")
                        .position("Software Engineer")
                        .build());

                employeeRepository.save(Employee.builder()
                        .name("Bob Smith")
                        .email("bob.smith@company.com")
                        .department("HR")
                        .position("HR Executive")
                        .build());
            }

            System.out.println();
            System.out.println("========================================");
            System.out.println(" JWT Auth Portal Started Successfully");
            System.out.println("========================================");
            System.out.println("Test credentials:");
            System.out.println("Admin    : admin / admin123");
            System.out.println("Employee : employee / emp123");
            System.out.println("Base URL : http://localhost:8080/api");
            System.out.println("Database : MySQL schema skill15");
            System.out.println("========================================");
            System.out.println();
        };
    }
}
