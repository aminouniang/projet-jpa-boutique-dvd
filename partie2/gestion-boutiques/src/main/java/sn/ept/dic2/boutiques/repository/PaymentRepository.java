package sn.ept.dic2.boutiques.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.ept.dic2.boutiques.domain.retail.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}
