package com.example.market_app.files.service;

import com.example.market_app.client.StorageApi;
import com.example.market_app.files.model.File;
import com.example.market_app.files.repository.FileRepository;
import com.example.market_app.items.repository.ItemRepository;
import com.example.market_app.utils.UtilService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {
    private final ItemRepository itemRepository;
    private final FileRepository fileRepository;
    private final StorageApi storageApi;
    private final UtilService utilService;
    private final Scheduler scheduler;

    @Override
    public Mono<File> save(Long itemId, MultipartFile multipartFile) {
        return utilService.findItem(itemId)
                .flatMap(item -> {
                    String filename = UUID.randomUUID() + "_" + multipartFile.getOriginalFilename();

                    return Mono.fromCallable(() -> storageApi.save(multipartFile))
                            .subscribeOn(scheduler)
                            .flatMap(fileUrl -> fileRepository.findById(item.getFileId())
                                    .switchIfEmpty(Mono.just(new File()))
                                    .flatMap(file -> {
                                        file.setFileUrl(fileUrl);
                                        file.setFilename(filename);
                                        return fileRepository.save(file);
                                    }))
                            .flatMap(file -> {
                                item.setFileId(file.getId());
                                return itemRepository.save(item).thenReturn(file);
                            });
                });
    }
}
