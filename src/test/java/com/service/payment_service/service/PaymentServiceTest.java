package com.service.payment_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.service.payment_service.entity.Payment;
import com.service.payment_service.entity.PaymentStatus;
import com.service.payment_service.event.OrderCreatedEvent;
import com.service.payment_service.repository.PaymentRepository;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {
	@Mock
	private PaymentRepository repository;
	@InjectMocks
	private PaymentService paymentService;
	
	private OrderCreatedEvent event(long orderId, String amount) {
		OrderCreatedEvent event=mock(OrderCreatedEvent.class);
		when(event.orderId()).thenReturn(orderId);
		when(event.userEmail()).thenReturn("user@test.com");
		when(event.totalAmount()).thenReturn(new BigDecimal(amount));
		return event;
	}
	//1. Normal amount->COMPLETED
	@Test
	void process_amountUnderLimit_isCompleted() {
		OrderCreatedEvent event=event(1L, "5000.00");
		when(repository.findByOrderId(1L)).thenReturn(Optional.empty());
		when(repository.save(any(Payment.class))).thenAnswer(inv->inv.getArgument(0));
		
		Payment result=paymentService.process(event);
		
		assertEquals(PaymentStatus.COMPLETED, result.getStatus());
		assertNull(result.getReason());
		verify(repository).save(any(Payment.class));
				
				
	}
	//2. amount above the limit->Failed with a reason
	@Test
	void process_amountOverLimit_isFailedWithReason() {
		OrderCreatedEvent event=event(2L,"100000.01");
		when(repository.findByOrderId(2L)).thenReturn(Optional.empty());
		when(repository.save(any(Payment.class))).thenAnswer(inv->inv.getArgument(0));
		
		Payment result=paymentService.process(event);
		
		assertEquals(PaymentStatus.FAILED, result.getStatus());
		assertEquals("Amount exceeds the payment limit of 100000", result.getReason());
		verify(repository).save(any(Payment.class));
		
		
	}
	//3. exactly the limit is still allowed(the rule is "greater than", not "greater or equal")
	@Test
	void process_amountEqualToLimit_isCompleted() {
		OrderCreatedEvent event=event(3L, "100000");
		when(repository.findByOrderId(3L)).thenReturn(Optional.empty());
		when(repository.save(any(Payment.class))).thenAnswer(inv->inv.getArgument(0));
		
		Payment result=paymentService.process(event);
		assertEquals(PaymentStatus.COMPLETED, result.getStatus());
		
		
	}
	//4. dublicate event for the same order->the stored payment is returned, nothing new is saved
	@Test
	void process_dublicateOrder_returnsStoredPaymentAndSavesNothing() {
		Payment stored=new Payment();
		stored.setOrderId(4L);
		stored.setStatus(PaymentStatus.COMPLETED);
		
		OrderCreatedEvent event=mock(OrderCreatedEvent.class);
		when(event.orderId()).thenReturn(4L);
		when(repository.findByOrderId(4L)).thenReturn(Optional.of(stored));
		
		Payment result=paymentService.process(event);
		
		assertSame(stored, result);
		verify(repository, never()).save(any(Payment.class));
	}
	
}
