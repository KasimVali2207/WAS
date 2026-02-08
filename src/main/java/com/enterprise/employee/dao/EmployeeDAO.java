package com.enterprise.employee.dao;

import com.enterprise.employee.model.Employee;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

public class EmployeeDAO {

    private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("employeePU");
    private final EntityManager entityManager;

    public EmployeeDAO() {
        this.entityManager = emf.createEntityManager();
    }

    public Employee create(Employee employee) {
        try {
            entityManager.getTransaction().begin();
            entityManager.persist(employee);
            entityManager.getTransaction().commit();
            return employee;
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            throw e;
        }
    }

    public Optional<Employee> findById(Long id) {
        Employee employee = entityManager.find(Employee.class, id);
        return Optional.ofNullable(employee);
    }

    public List<Employee> findAll(int offset, int limit) {
        TypedQuery<Employee> query = entityManager.createNamedQuery("Employee.findAll", Employee.class);
        query.setFirstResult(offset);
        query.setMaxResults(limit);
        return query.getResultList();
    }

    public List<Employee> findAll() {
        return entityManager.createNamedQuery("Employee.findAll", Employee.class)
                .getResultList();
    }

    public List<Employee> findByDepartment(String department) {
        TypedQuery<Employee> query = entityManager.createNamedQuery("Employee.findByDepartment", Employee.class);
        query.setParameter("department", department);
        return query.getResultList();
    }

    public Employee update(Employee employee) {
        try {
            entityManager.getTransaction().begin();
            Employee updated = entityManager.merge(employee);
            entityManager.getTransaction().commit();
            return updated;
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            throw e;
        }
    }

    public boolean delete(Long id) {
        try {
            entityManager.getTransaction().begin();
            Optional<Employee> employee = findById(id);
            if (employee.isPresent()) {
                entityManager.remove(employee.get());
                entityManager.getTransaction().commit();
                return true;
            }
            entityManager.getTransaction().rollback();
            return false;
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            throw e;
        }
    }

    public long count() {
        return entityManager.createNamedQuery("Employee.countAll", Long.class)
                .getSingleResult();
    }

    public boolean existsByEmail(String email) {
        Long count = entityManager.createQuery(
            "SELECT COUNT(e) FROM Employee e WHERE e.email = :email", Long.class)
            .setParameter("email", email)
            .getSingleResult();
        return count > 0;
    }
}
