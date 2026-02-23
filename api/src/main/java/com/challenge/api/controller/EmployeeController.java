package com.challenge.api.controller;

import com.challenge.api.model.Employee;
import com.challenge.api.model.StandardEmployee;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.util.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpServerErrorException;

/**
 * Fill in the missing aspects of this Spring Web REST Controller. Don't forget to add a Service layer.
 */
@RestController
@RequestMapping("/api/v1/employee")
public class EmployeeController {

    public List<Employee> employees;

    @PostConstruct
    public void init() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        try {
            ClassPathResource cpr = new ClassPathResource("data.json");
            Employee[] employeesFromJson = objectMapper.readValue(cpr.getFile(), StandardEmployee[].class);
            employees = new ArrayList<>(Arrays.asList(employeesFromJson));
            employees.sort(Comparator.comparing(Employee::getUuid));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    /*
     *  This was a function that I added. I needed a way to get my "mock" Employees in the first place
     *  For a real implementation you would connect this to the persistence layer and make sure you are saving
     *  The employees when you create them
     */

    /**
     * @implNote Need not be concerned with an actual persistence layer. Generate mock Employee models as necessary.
     * @return One or more Employees.
     */
    @GetMapping("/allEmployees")
    public List<Employee> getAllEmployees() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentPrincipalName = authentication.getName();

        return employees;
    }
    /*
     * Simple function to write originally but probably the function that will need the most amount of security
     * as any breaks would allow the attackers to gain information about all employees
     */

    /**
     * @implNote Need not be concerned with an actual persistence layer. Generate mock Employee model as necessary.
     * @param uuid Employee UUID
     * @return Requested Employee if exists
     */
    @GetMapping("/findEmployeeByUUID/{uuid}")
    public Employee getEmployeeByUuid(@PathVariable UUID uuid) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentPrincipalName = authentication.getName();

        int index = Collections.binarySearch(
                employees.stream().map(Employee::getUuid).toList(), uuid);

        if (index < 0) {
            return null;
        }
        return employees.get(index);
    }
    /*
     * This is the function where I utilized the sorted list to get Employees in O(log n) time instead
     * of having to search through the whole list in O(n) time. This is also a place where I would add
     * some rate limiting as this is the place where attackers would most likely spam attacks to try and
     * get some employees by guessing UUIDs
     */

    /**
     * @implNote Need not be concerned with an actual persistence layer.
     * @param requestBody hint!
     * @return Newly created Employee
     */
    @PostMapping("/createEmployee")
    public Employee createEmployee(@RequestBody Object requestBody) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentPrincipalName = authentication.getName();

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        Employee employee = objectMapper.convertValue(requestBody, StandardEmployee.class);

        int index = Collections.binarySearch(employees, employee, Comparator.comparing(Employee::getUuid));

        if (index < 0) {
            index = -(index + 1);
        } else {
            throw new HttpServerErrorException(HttpStatus.BAD_REQUEST);
        }

        employees.add(index, employee);
        return employee;
    }
    /*
     *  This is the function that I probably had the hardest time testing as I couldn't just use a web browser
     *  I actually had to use the terminal to use the curl method to send a request body and properly check
     *  if it added the employee to the list
     */
}
