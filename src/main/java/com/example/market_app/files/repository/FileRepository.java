package com.example.market_app.files.repository;

import com.example.market_app.files.model.File;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FileRepository extends R2dbcRepository<File, Long> {
}
