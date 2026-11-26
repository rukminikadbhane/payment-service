package com.service.payment_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.service.payment_service.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long>{
	boolean existsByOrderId(Long orderId);
	
	Optional<Payment>findByOrderId(Long orderId);

}
