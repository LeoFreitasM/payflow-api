package com.payflow.repository;

import com.payflow.entity.Payment;
import com.payflow.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByStatusOrderByCreatedAtDesc(PaymentStatus status);
    List<Payment> findAllByOrderByCreatedAtDesc();
}
