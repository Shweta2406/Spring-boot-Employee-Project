package com.spring_boot_practice.EmployeeProject.Repository;

import com.spring_boot_practice.EmployeeProject.Models.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
//.......................................................enitiy class name, primary key type
public interface EmployeeRepository extends JpaRepository<Employee,Long> {
    //spring will automatically provide implementation for basic CRUD operations (save, findById, findAll, deleteById, etc.) based on the JpaRepository interface
    //spring will automatically create classes that implement this interface at runtime, so we don't need to write any code for basic database operations

    List<Employee> findBySalaryBetween(double salaryStart, double salaryEnd);
}
