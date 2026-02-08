package com.enterprise.employee.rest;

import com.enterprise.employee.model.Employee;
import com.enterprise.employee.service.EmployeeService;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/employees")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EmployeeResource {
    
    private final EmployeeService employeeService;
    
    public EmployeeResource() {
        this.employeeService = new EmployeeService();
    }

    @GET
    public Response getAllEmployees(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {
        try {
            List<Employee> employees;
            if (page == 0 && size == 20) {
                employees = employeeService.getAllEmployees();
            } else {
                employees = employeeService.getAllEmployees(page, size);
            }
            long total = employeeService.getEmployeeCount();
            return Response.ok()
                    .entity(employees)
                    .header("X-Total-Count", total)
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Error retrieving employees: " + e.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("/{id}")
    public Response getEmployeeById(@PathParam("id") Long id) {
        try {
            Employee employee = employeeService.getEmployeeById(id);
            return Response.ok(employee).build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Error retrieving employee: " + e.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("/search")
    public Response searchByDepartment(@QueryParam("department") String department) {
        if (department == null || department.trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Department parameter is required"))
                    .build();
        }
        try {
            List<Employee> employees = employeeService.getEmployeesByDepartment(department);
            return Response.ok(employees).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Error searching employees: " + e.getMessage()))
                    .build();
        }
    }

    @POST
    public Response createEmployee(Employee employee) {
        try {
            Employee created = employeeService.createEmployee(employee);
            return Response.status(Response.Status.CREATED)
                    .entity(created)
                    .build();
        } catch (BadRequestException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Error creating employee: " + e.getMessage()))
                    .build();
        }
    }

    @PUT
    @Path("/{id}")
    public Response updateEmployee(@PathParam("id") Long id, Employee employee) {
        try {
            Employee updated = employeeService.updateEmployee(id, employee);
            return Response.ok(updated).build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        } catch (BadRequestException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Error updating employee: " + e.getMessage()))
                    .build();
        }
    }

    @DELETE
    @Path("/{id}")
    public Response deleteEmployee(@PathParam("id") Long id) {
        try {
            employeeService.deleteEmployee(id);
            return Response.noContent().build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Error deleting employee: " + e.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("/health")
    public Response healthCheck() {
        return Response.ok()
                .entity(new HealthResponse("Employee Management API is running"))
                .build();
    }

    public static class ErrorResponse {
        private String error;
        public ErrorResponse() {}
        public ErrorResponse(String error) { this.error = error; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }

    public static class HealthResponse {
        private String status;
        public HealthResponse() {}
        public HealthResponse(String status) { this.status = status; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
}
