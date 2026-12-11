package com.example.market_app.files.service;

import com.example.market_app.client.StorageApi;
import com.example.market_app.files.model.File;
import com.example.market_app.items.model.Item;
import com.example.market_app.items.repository.ItemRepository;
import com.example.market_app.utils.UtilService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {
    private final ItemRepository itemRepository;
    private final StorageApi storageApi;
    private final UtilService utilService;

    @Override
    public File save(Long itemId, MultipartFile file) {
        Item item = utilService.findItem(itemId);

        File toSave;
        if (item.getFile() != null) {
            toSave = item.getFile();
        } else {
            toSave = new File();
            item.setFile(toSave);
        }

        toSave.setFilename(UUID.randomUUID() + "_" + file.getOriginalFilename());
        toSave.setFileUrl(storageApi.save(file));

        itemRepository.save(item);

        return toSave;
    }
}
