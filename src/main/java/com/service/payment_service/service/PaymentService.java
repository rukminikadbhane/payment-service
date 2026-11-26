package com.service.payment_service.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.service.payment_service.entity.Payment;
import com.service.payment_service.entity.PaymentStatus;
import com.service.payment_service.event.OrderCreatedEvent;
import com.service.payment_service.repository.PaymentRepository;

import jakarta.transaction.Transactional;

@Service
public class PaymentService {

	private static final Logger log=LoggerFactory.getLogger(PaymentService.class);
	private static final BigDecimal LIMIT=new BigDecimal("100000");
	
	private final PaymentRepository repository;

	public PaymentService(PaymentRepository repository) {
		super();
		this.repository = repository;
	}

	/** Returns the saved payment, or null if this order was already processed */
	@Transactional
	public Payment process(OrderCreatedEvent event) {
		Optional<Payment>existing=repository.findByOrderId(event.orderId());
		if(existing.isPresent()) {
			log.warn("Order {} was already processed, returning the stored result", event.orderId());
			return existing.get();
		}
		Payment payment=new Payment();
		payment.setOrderId(event.orderId());
		payment.setUserEmail(event.userEmail());
		payment.setAmount(event.totalAmount());
		payment.setCreatedAt(Instant.now());
		
		if(event.totalAmount().compareTo(LIMIT)>0) {
			payment.setStatus(PaymentStatus.FAILED);
			payment.setReason("Amount exceeds the payment limit of " + LIMIT);
			
		}else {
			payment.setStatus(PaymentStatus.COMPLETED);
		}
		return repository.save(payment);
	}
	
	
	

}
