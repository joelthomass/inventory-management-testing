package com.iiitb.inventorymanagement.repository;

import com.iiitb.inventorymanagement.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNumber(String orderNumber);

    List<Order> findByStatus(Order.OrderStatus status);

    List<Order> findByCustomerEmail(String customerEmail);

    List<Order> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    boolean existsByOrderNumber(String orderNumber);
}