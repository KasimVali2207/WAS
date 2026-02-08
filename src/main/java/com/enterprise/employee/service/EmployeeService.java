package com.enterprise.employee.service;

import com.enterprise.employee.dao.EmployeeDAO;
import com.enterprise.employee.model.Employee;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.NotFoundException;
import java.util.List;

public class EmployeeService {

    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    public Employee createEmployee(Employee employee) {
        if (employeeDAO.existsByEmail(employee.getEmail())) {
            throw new BadRequestException("Employee with email " + employee.getEmail() + " already exists");
        }
        return employeeDAO.create(employee);
    }

    public Employee getEmployeeById(Long id) {
        return employeeDAO.findById(id)
                .orElseThrow(() -> new NotFoundException("Employee not found with ID: " + id));
    }

    public List<Employee> getAllEmployees(int page, int size) {
        int offset = page * size;
        return employeeDAO.findAll(offset, size);
    }

    public List<Employee> getAllEmployees() {
        return employeeDAO.findAll();
    }

    public List<Employee> getEmployeesByDepartment(String department) {
        return employeeDAO.findByDepartment(department);
    }

    public Employee updateEmployee(Long id, Employee employee) {
        Employee existing = getEmployeeById(id);
        if (!existing.getEmail().equals(employee.getEmail()) && 
            employeeDAO.existsByEmail(employee.getEmail())) {
            throw new BadRequestException("Employee with email " + employee.getEmail() + " already exists");
        }
        employee.setId(id);
        employee.setCreatedAt(existing.getCreatedAt());
        return employeeDAO.update(employee);
    }

    public void deleteEmployee(Long id) {
        getEmployeeById(id);
        boolean deleted = employeeDAO.delete(id);
        if (!deleted) {
            throw new RuntimeException("Failed to delete employee");
        }
    }

    public long getEmployeeCount() {
        return employeeDAO.count();
    }
}
