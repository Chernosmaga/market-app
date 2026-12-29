package com.example.market_app.files.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Data
@Table("files")
@AllArgsConstructor
@NoArgsConstructor
public class File {
    @Id
    private Long id;

    @Column("file_url")
    private String fileUrl;

    private String filename;
}
