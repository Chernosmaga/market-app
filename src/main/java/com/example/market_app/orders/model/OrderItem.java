package com.example.market_app.orders.model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Data
@Table("order_items")
@AllArgsConstructor
@NoArgsConstructor
public class OrderItem {
    @Id
    private Long id;

    private Long itemId;

    private Long orderId;

    @Column("price_at_purchase")
    private Long priceAtPurchase;

    private Integer quantity;

    @Column("purchased_at")
    private LocalDateTime purchasedAt;
}
