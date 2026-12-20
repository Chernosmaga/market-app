package com.example.market_app.client;

import org.springframework.web.multipart.MultipartFile;

public interface StorageApi {
    String save(MultipartFile file);
}
