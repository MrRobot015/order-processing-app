package com.tech.ecommerce.repository;

import com.tech.ecommerce.api.HighValueOrderDTO;
import com.tech.ecommerce.core.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Page<Order> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query(value = "SELECT new com.tech.ecommerce.api.HighValueOrderDTO(o.id, o.customerId, o.totalAmount) FROM Order o WHERE o.totalAmount > 1000")
    List<HighValueOrderDTO> findHighValueOrders();

}
