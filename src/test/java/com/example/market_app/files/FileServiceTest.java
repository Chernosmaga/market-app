package com.example.market_app.files;

import com.example.market_app.exception.NotFoundException;
import com.example.market_app.files.service.FileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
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
        var saved = fileService.save(2L, MOCK_MULTIPART);

        assertNotNull(saved);
        assertTrue(saved.getFilename().contains("test2.jpeg"));
    }

    @Test
    public void save_shouldThrowExceptionIfItemNotFound() {
        assertThrows(NotFoundException.class, () -> fileService.save(999L, MOCK_MULTIPART));
    }

    @Test
    public void save_shouldReplaceSavedFile() {
        var saved = fileService.save(1L, MOCK_MULTIPART);

        assertNotNull(saved);
        assertTrue(saved.getFilename().contains("test2.jpeg"));
    }
}
