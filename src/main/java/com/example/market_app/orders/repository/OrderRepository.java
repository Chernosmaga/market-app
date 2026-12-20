package com.example.market_app.orders.repository;

import com.example.market_app.orders.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    @Query("select o from Order o join fetch o.items oi join fetch oi.item")
    List<Order> findAllOrders();

    @Query("select o from Order o join fetch o.items oi join fetch oi.item where o.id = :orderId")
    Optional<Order> findWithItems(@Param("orderId") Long orderId);
}
