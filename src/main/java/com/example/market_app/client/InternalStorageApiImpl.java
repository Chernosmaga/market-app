package com.example.market_app.client;

import com.example.market_app.exception.FileUploadException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

@Component
public class InternalStorageApiImpl implements StorageApi {
    @Value("${storage.files.paths}")
    private Path filesPath;

    @Override
    @Transactional
    public String save(MultipartFile file) {
        try {
            Path filepath = filesPath.resolve(Objects.requireNonNull(file.getOriginalFilename()));
            Files.createDirectories(filesPath);
            file.transferTo(filepath.toFile());
            return filepath.toString();
        } catch (IOException exception) {
            throw new FileUploadException("File upload error");
        }
    }
}
