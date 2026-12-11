package org.gfg.JBDL98_JPA.repository;

import org.gfg.JBDL98_JPA.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee,Integer> {
}
