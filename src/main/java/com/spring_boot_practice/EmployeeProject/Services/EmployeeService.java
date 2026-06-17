package com.spring_boot_practice.EmployeeProject.Services;

import com.spring_boot_practice.EmployeeProject.Models.Employee;
import com.spring_boot_practice.EmployeeProject.Repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    @Autowired
    public EmployeeService(EmployeeRepository employeeRepository)
    {
        this.employeeRepository=employeeRepository;
    }

    public Employee getEmployee(Employee emp)
    {
        //saves the employee to the database
        return this.employeeRepository.save(emp);
    }

    public Employee getEmployeeById(long id)
    {
        //retrieves the employee from the database by id
        //optional is used to handle the case where an employee with the given id may not exist in the database. It allows us to avoid null pointer exceptions and provides methods to check if a value is present before accessing it.
        //optional is a container object which may or may not contain a non-null value. If a value is present, isPresent() will return true and get() will return the value.
        Optional<Employee> employeeOptional=employeeRepository.findById(id);
        //return employeeOptional.isPresent() ? employeeOptional.get() : null;
        return employeeOptional.orElse(null);
    }

    public void deleteEmployee(long id)
    {
        //deletes the employee from the database by id
        employeeRepository.deleteById(id);
    }

    public List<Employee> salaryInBetween(double salaryStart, double salaryEnd)
    {
        //retrieves the employee from the database by id
        List<Employee> employeeList=employeeRepository.findBySalaryBetween(salaryStart, salaryEnd);
        return employeeList;
    }
}
