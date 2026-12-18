package sn.ept.dic2.boutiques.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.ept.dic2.boutiques.domain.retail.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
}
