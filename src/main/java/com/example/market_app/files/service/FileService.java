package com.example.market_app.files.service;

import com.example.market_app.files.model.File;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {
    File save(Long itemId, MultipartFile file);
}
