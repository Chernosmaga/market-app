package com.example.market_app.file.service;

import com.example.market_app.client.StorageApi;
import com.example.market_app.exception.NotFoundException;
import com.example.market_app.file.model.File;
import com.example.market_app.file.repository.FileRepository;
import com.example.market_app.utils.UtilService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {
    private final FileRepository fileRepository;
    private final StorageApi storageApi;
    private final UtilService utilService;

    @Override
    public File save(Long itemId, MultipartFile file) {
        File toSave = fileRepository.findByItemId(itemId).orElse(new File());
        toSave.setFilename(UUID.randomUUID() + "_" + file.getOriginalFilename());
        toSave.setItem(utilService.findItem(itemId));
        toSave.setFileUrl(storageApi.save(file));

        return fileRepository.save(toSave);
    }

    @Override
    @Transactional(readOnly = true)
    public File get(Long itemId) {
        return fileRepository.findByItemId(itemId)
                .orElseThrow(() -> new NotFoundException("Requested file was not found"));
    }
}
