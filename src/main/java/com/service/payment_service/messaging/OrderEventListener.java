package com.service.payment_service.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.service.payment_service.entity.Payment;
import com.service.payment_service.event.OrderCreatedEvent;
import com.service.payment_service.service.PaymentService;

@Component
public class OrderEventListener {

    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);

    private final PaymentService paymentService;
    private final PaymentEventPublisher publisher;

    public OrderEventListener(PaymentService paymentService, PaymentEventPublisher publisher) {
        this.paymentService = paymentService;
        this.publisher = publisher;
    }

    @KafkaListener(topics = "order-events", groupId = "payment-service")
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("Received OrderCreated for order {}", event.orderId());
        Payment payment = paymentService.process(event);
        publisher.publish(payment);
    }
}