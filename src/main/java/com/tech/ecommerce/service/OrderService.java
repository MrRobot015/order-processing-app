package com.tech.ecommerce.service;


import com.tech.ecommerce.api.HighValueOrderDTO;
import com.tech.ecommerce.api.OrderItemDTO;
import com.tech.ecommerce.api.OrderRequestDTO;
import com.tech.ecommerce.api.OrderResponseDTO;
import com.tech.ecommerce.core.*;
import com.tech.ecommerce.event.OrderCreatedEvent;
import com.tech.ecommerce.exception.InsufficientStockException;
import com.tech.ecommerce.exception.PaymentFailedException;
import com.tech.ecommerce.repository.OrderItemRepository;
import com.tech.ecommerce.repository.OrderRepository;
import com.tech.ecommerce.repository.PaymentRepository;
import com.tech.ecommerce.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final ApplicationEventPublisher eventPublisher;


    @Transactional
    public OrderResponseDTO createOrder(OrderRequestDTO orderRequest) {

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItemDTO itemDto : orderRequest.getOrderItems()) {
            Product product = productRepository.findByIdWithLock(itemDto.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            if (product.getStockQuantity() < itemDto.getQuantity()) {
                throw new InsufficientStockException("Insufficient stock for product " + product.getName());
            }

            totalAmount = totalAmount.add(product.getPrice().multiply(BigDecimal.valueOf(itemDto.getQuantity())));


            product.setStockQuantity(product.getStockQuantity() - itemDto.getQuantity());
            productRepository.save(product);
        }


        boolean paymentSuccessful = simulatePayment(totalAmount, orderRequest.getPaymentMethod());
        if (!paymentSuccessful) {
            throw new PaymentFailedException("Payment failed for order.");
        }


        Order order = new Order();
        order.setCustomerId(orderRequest.getCustomerId());
        order.setTotalAmount(totalAmount);
        order.setStatus(Status.COMPLETED);
        order.setCreatedAt(LocalDateTime.now());
        order = orderRepository.save(order);


        final Order finalOrder = order;
        List<OrderItem> orderItems = orderRequest.getOrderItems().stream()
                .map(itemDto -> {
                    OrderItem orderItem = new OrderItem();
                    orderItem.setOrder(finalOrder);
                    orderItem.setProductId(itemDto.getProductId());
                    orderItem.setQuantity(itemDto.getQuantity());
                    orderItem.setPrice(itemDto.getPrice());
                    return orderItem;
                }).collect(Collectors.toList());

        orderItemRepository.saveAll(orderItems);
        order.setOrderItems(orderItems);


        Payment payment = new Payment();
        payment.setOrderId(order.getId());
        payment.setAmount(totalAmount);
        payment.setStatus(Status.COMPLETED);
        payment.setPaymentMethod(orderRequest.getPaymentMethod());
        paymentRepository.save(payment);


        eventPublisher.publishEvent(new OrderCreatedEvent(order.getId(), order.getCustomerId()));

        return mapToDto(order);
    }

    public Page<Order> getOrdersWithPagination(Pageable pageable) {
        return orderRepository.findAll(pageable);
    }

    public List<HighValueOrderDTO> getHighValueOrders() {
        return orderRepository.findHighValueOrders();
    }

    private OrderResponseDTO mapToDto(Order order) {
        OrderResponseDTO dto = new OrderResponseDTO();
        dto.setId(order.getId());
        dto.setCustomerId(order.getCustomerId());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus().name());
        dto.setCreatedAt(order.getCreatedAt());
        return dto;
    }

    private boolean simulatePayment(BigDecimal amount, String paymentMethod) {
        return amount.compareTo(new BigDecimal("999.99")) != 0;
    }

}
