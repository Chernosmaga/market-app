package com.example.market_app.files;

import com.example.market_app.exception.NotFoundException;
import com.example.market_app.files.service.FileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class FileServiceTest {
    private final FileService fileService;

    private final MockMultipartFile MOCK_MULTIPART = new MockMultipartFile(
            "test2.jpeg",
            "test2.jpeg",
            "image/jpeg",
            new byte[] {0, 1, 2, 3});

    @Autowired
    public FileServiceTest(FileService fileService) {
        this.fileService = fileService;
    }

    @Test
    public void save_shouldSaveFile() {
        var file = fileService.save(1L, MOCK_MULTIPART);

        StepVerifier
                .create(file)
                .assertNext(saved -> {
                    assertEquals("images/test2.jpeg", saved.getFileUrl());
                    assertTrue(saved.getFilename().endsWith("_test2.jpeg"));
                })
                .verifyComplete();
    }

    @Test
    public void save_shouldThrowExceptionIfItemNotFound() {
        var file = fileService.save(999L, MOCK_MULTIPART);

        StepVerifier
                .create(file)
                .expectErrorMatches(throwable -> throwable instanceof NotFoundException
                        && throwable.getMessage().equals("Requested item was not found"))
                .verify();
    }

    @Test
    public void save_shouldReplaceSavedFile() {
        var file = fileService.save(1L, MOCK_MULTIPART);
        var updated = fileService.save(1L, new MockMultipartFile(
                        "test3.jpeg",
                        "test3.jpeg",
                        "image/jpeg",
                        new byte[] {0, 1, 2, 3}));

        StepVerifier
                .create(file)
                .assertNext(firstSaved -> {
                    assertEquals("images/test2.jpeg", firstSaved.getFileUrl());
                    assertTrue(firstSaved.getFilename().endsWith("_test2.jpeg"));
                })
                .verifyComplete();

        StepVerifier
                .create(updated)
                .assertNext(secondSaved -> {
                    assertEquals("images/test3.jpeg", secondSaved.getFileUrl());
                    assertTrue(secondSaved.getFilename().endsWith("_test3.jpeg"));
                })
                .verifyComplete();
    }
}
