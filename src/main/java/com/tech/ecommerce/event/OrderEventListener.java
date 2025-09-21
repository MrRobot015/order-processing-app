package com.tech.ecommerce.event;


import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {

    @Async
    @EventListener
    public void handleOrderCreatedEvent(OrderCreatedEvent event) {
        // Simulate sending a confirmation email
        System.out.printf("Async operation: Sending confirmation email for order ID %d to customer ID %d%n",
                event.getOrderId(), event.getCustomerId());

        // Simulate async logging
        System.out.printf("Async operation: Logging order ID %d%n", event.getOrderId());
    }
}
