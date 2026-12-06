package com.example.market_app.file.model;

import com.example.market_app.items.model.Item;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import static jakarta.persistence.GenerationType.IDENTITY;

@Data
@Entity
@Table(name = "files")
@AllArgsConstructor
@NoArgsConstructor
public class File {
    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @Column(name = "file_url")
    private String fileUrl;

    private String filename;

    @OneToOne
    private Item item;
}
