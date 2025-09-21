package com.tech.ecommerce;

import com.tech.ecommerce.api.OrderItemDTO;
import com.tech.ecommerce.api.OrderRequestDTO;
import com.tech.ecommerce.core.Order;
import com.tech.ecommerce.core.Product;
import com.tech.ecommerce.event.OrderCreatedEvent;
import com.tech.ecommerce.exception.InsufficientStockException;
import com.tech.ecommerce.exception.PaymentFailedException;
import com.tech.ecommerce.repository.OrderItemRepository;
import com.tech.ecommerce.repository.OrderRepository;
import com.tech.ecommerce.repository.PaymentRepository;
import com.tech.ecommerce.repository.ProductRepository;
import com.tech.ecommerce.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private OrderItemRepository orderItemRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private OrderService orderService;

    private Product laptop;
    private OrderRequestDTO validOrderRequest;

    @BeforeEach
    void setUp() {
        laptop = new Product(1L, "Laptop", 50, new BigDecimal("1200.00"));
        validOrderRequest = new OrderRequestDTO();
        validOrderRequest.setCustomerId(1L);
        validOrderRequest.setPaymentMethod("Credit Card");
        validOrderRequest.setOrderItems(List.of(
                new OrderItemDTO(1L, 1, new BigDecimal("1200.00"))
        ));
    }

    @Test
    void testCreateOrder_Success() {

        when(productRepository.findByIdWithLock(1L)).thenReturn(Optional.of(laptop));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            ReflectionTestUtils.setField(order, "id", 1L);
            return order;
        });
        when(orderItemRepository.saveAll(any())).thenReturn(null);
        when(paymentRepository.save(any())).thenReturn(null);

        orderService.createOrder(validOrderRequest);

        verify(productRepository, times(1)).findByIdWithLock(1L);
        verify(productRepository, times(1)).save(laptop);
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(orderItemRepository, times(1)).saveAll(any());
        verify(paymentRepository, times(1)).save(any());
        verify(eventPublisher, times(1)).publishEvent(any(OrderCreatedEvent.class));
    }

    @Test
    void testCreateOrder_InsufficientStock() {

        validOrderRequest.getOrderItems().get(0).setQuantity(100);
        when(productRepository.findByIdWithLock(1L)).thenReturn(Optional.of(laptop));

        assertThrows(InsufficientStockException.class, () -> orderService.createOrder(validOrderRequest));

        verify(orderRepository, never()).save(any());
        verify(paymentRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any(OrderCreatedEvent.class));
    }

    @Test
    void testCreateOrder_PaymentFailed() {

        validOrderRequest.getOrderItems().get(0).setPrice(new BigDecimal("999.99"));
        when(productRepository.findByIdWithLock(1L)).thenReturn(Optional.of(new Product(1L, "Laptop", 50, new BigDecimal("999.99"))));

        assertThrows(PaymentFailedException.class, () -> orderService.createOrder(validOrderRequest));

        verify(orderRepository, never()).save(any());
        verify(paymentRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any(OrderCreatedEvent.class));
    }
}
