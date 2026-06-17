#steps performed to create the project
1. Created a spring boot application using Spring Initializr with dependencies: Spring Web, Spring Data JPA, H2 Database,Lombok, Spring Boot DevTools
2. Created a package named Models and created an Employee class with fields id, name, email, department and salary. Annotated the class with @Entity and @Table(name = "employee")
3. Created a package named Repository and created an interface EmployeeRepository that extends JpaRepository<Employee, Long>
4. Created a package named Services and created a class EmployeeService with methods to save and fetch employees. Annotated the class with @Service and autowired the EmployeeRepository
5. Created a package named Controller and created a class EmployeeController with REST endpoints to add and get employees. Annotated the class with @RestController and @RequestMapping("/employee"). Added POST endpoint "/add" to save an employee and GET endpoint "/{id}" to fetch an employee by id.
6. Configured the application.properties file with database connection details and JPA settings for H2 database.
7. Built the project using Maven and ran the application to test the endpoints using Postman or curl.~~~~