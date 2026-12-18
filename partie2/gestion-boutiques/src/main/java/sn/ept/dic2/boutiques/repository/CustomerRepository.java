package sn.ept.dic2.boutiques.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.ept.dic2.boutiques.domain.crm.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
