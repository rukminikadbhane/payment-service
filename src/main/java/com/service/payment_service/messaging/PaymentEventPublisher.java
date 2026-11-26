package com.service.payment_service.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.service.payment_service.entity.Payment;
import com.service.payment_service.event.PaymentResultEvent;

@Component
public class PaymentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventPublisher.class);
    public static final String TOPIC = "payment-events";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public PaymentEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(Payment payment) {
        try {
            PaymentResultEvent event = new PaymentResultEvent(payment.getOrderId(),
                    payment.getStatus().name(), payment.getReason(), payment.getAmount());
            kafkaTemplate.send(TOPIC, String.valueOf(payment.getOrderId()), event)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Failed to publish payment result for order {}", payment.getOrderId(), ex);
                        } else {
                            log.info("Published payment {} for order {}", payment.getStatus(), payment.getOrderId());
                        }
                    });
        } catch (Exception e) {
            log.error("Could not publish payment result for order {}", payment.getOrderId(), e);
        }
    }
}