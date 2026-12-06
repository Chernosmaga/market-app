package com.example.market_app.file.service;

import com.example.market_app.file.model.File;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {
    File save(Long itemId, MultipartFile file);

    File get(Long itemId);
}
