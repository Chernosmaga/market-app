package com.example.market_app.items.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Data
@Table("items")
@AllArgsConstructor
@NoArgsConstructor
public class Item {
    @Id
    private Long id;

    private String title;

    private String description;

    private Long price;

    private Integer count;

    private Long fileId;
}
