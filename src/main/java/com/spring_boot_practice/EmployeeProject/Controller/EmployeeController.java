package com.spring_boot_practice.EmployeeProject.Controller;

import com.spring_boot_practice.EmployeeProject.Models.Employee;
import com.spring_boot_practice.EmployeeProject.Services.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class EmployeeController {

    public final EmployeeService employeeService;
    //dependency injection using constructor injection
    @Autowired
    public EmployeeController(EmployeeService employeeservice)
    {
        this.employeeService=employeeservice;
    }

    //@RequestBody → extracts data from the request body (e.g. JSON object sent with POST)
    @PostMapping("/add")
    public Employee addEmployee(@RequestBody Employee emp)
    {
        return this.employeeService.getEmployee(emp);
    }

    //@PathVariable → extracts data from the URL(e.g. /employee/123 → id=123)
    @GetMapping("/{id}")
    public Employee getEmployeeById(@PathVariable int id)
    {
        return this.employeeService.getEmployeeById(id);
    }

    @GetMapping("/{salaryStart}/{salaryEnd}")
    public List<Employee> getEmployeeBySalaryInBetween(@PathVariable double salaryStart, @PathVariable double salaryEnd)
    {
        return this.employeeService.salaryInBetween(salaryStart, salaryEnd);
    }


    @DeleteMapping("/{id}")
    public String deleteEmployeeById(@PathVariable int id)
    {
        this.employeeService.deleteEmployee(id);
        return "Employee with id "+id+" deleted successfully";

    }
}
