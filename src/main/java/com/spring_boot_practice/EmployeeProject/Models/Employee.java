package com.spring_boot_practice.EmployeeProject.Models;

// ...existing code...
import lombok.Builder;
import lombok.Data;
import lombok.With;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;

@Entity
@Table(name = "employee") //specifies the exact table name in DB. Without this, JPA would use the class name (Employee) by default
@Data
@Builder
@With
@NoArgsConstructor
@AllArgsConstructor
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name="firstName",nullable=false)
    private String firstName;

    @Column(name="lastName",nullable=false)
    private String lastName;

    @Column(name="salary",nullable=false)
    private double salary;

    @Column(name="dateOfJoining",nullable=true)
    private Instant dateOfJoining;

    @Column(name="email",nullable=false)
    private String email;

    @Column(name="designation",nullable=false)
    private String designation;

    @Column(name="dateOfBirth",nullable=false)
    private Instant dateOfBirth;

    // ...existing code...

}
