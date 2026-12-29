package com.example.market_app.orders.model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Table;

import java.util.List;

@Data
@Table("orders")
@AllArgsConstructor
@NoArgsConstructor
public class Order {
    @Id
    private Long id;

    @Transient
    private List<OrderItem> items;

    private Long total = 0L;
}
