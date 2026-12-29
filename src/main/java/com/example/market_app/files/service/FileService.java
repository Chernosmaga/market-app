package com.example.market_app.files.service;

import com.example.market_app.files.model.File;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

public interface FileService {
    Mono<File> save(Long itemId, MultipartFile file);
}
