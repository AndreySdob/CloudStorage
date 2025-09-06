package ru.netology.cloudstorage.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;
import ru.netology.cloudstorage.entity.StorageFile;
import ru.netology.cloudstorage.entity.UserEntity;
import ru.netology.cloudstorage.exception.FileNotFoundException;
import ru.netology.cloudstorage.repository.FileRepository;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileServiceTest {

    @Mock
    private FileRepository fileRepository;

    @InjectMocks
    private FileService fileService;

    private UserEntity createTestUser() {
        return UserEntity.builder()
                .id(1L)
                .login("testuser")
                .password("password")
                .enabled(true)
                .build();
    }

    @Test
    void getUserFiles_Success() {
        UserEntity user = createTestUser();
        StorageFile file1 = StorageFile.builder().filename("file1.txt").size(100L).build();
        StorageFile file2 = StorageFile.builder().filename("file2.txt").size(200L).build();

        when(fileRepository.findByUser(user)).thenReturn(List.of(file1, file2));

        List<StorageFile> files = fileService.getUserFiles(user);

        assertEquals(2, files.size());
        assertEquals("file1.txt", files.get(0).getFilename());
        assertEquals("file2.txt", files.get(1).getFilename());
    }

    @Test
    void saveFile_Success() throws IOException {
        UserEntity user = createTestUser();
        MultipartFile multipartFile = mock(MultipartFile.class);

        // Убрали ненужные стабы - оставляем только необходимые
        when(multipartFile.getSize()).thenReturn(100L);
        when(multipartFile.getBytes()).thenReturn("test content".getBytes());
        when(fileRepository.save(any(StorageFile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StorageFile savedFile = fileService.saveFile(user, "test.txt", multipartFile);

        assertNotNull(savedFile);
        assertEquals("test.txt", savedFile.getFilename());
        assertEquals(100L, savedFile.getSize());
        assertEquals(user, savedFile.getUser());

        verify(fileRepository, times(1)).save(any(StorageFile.class));
    }

    @Test
    void getFile_Success() {
        UserEntity user = createTestUser();
        StorageFile expectedFile = StorageFile.builder()
                .filename("test.txt")
                .size(100L)
                .user(user)
                .build();

        when(fileRepository.findByUserAndFilename(user, "test.txt"))
                .thenReturn(Optional.of(expectedFile));

        StorageFile file = fileService.getFile(user, "test.txt");

        assertNotNull(file);
        assertEquals("test.txt", file.getFilename());
        assertEquals(user, file.getUser());
    }

    @Test
    void getFile_NotFound() {
        UserEntity user = createTestUser();

        when(fileRepository.findByUserAndFilename(user, "nonexistent.txt"))
                .thenReturn(Optional.empty());

        assertThrows(FileNotFoundException.class, () -> {
            fileService.getFile(user, "nonexistent.txt");
        });
    }

    @Test
    void deleteFile_Success() {
        UserEntity user = createTestUser();

        when(fileRepository.existsByUserAndFilename(user, "test.txt")).thenReturn(true);

        fileService.deleteFile(user, "test.txt");

        verify(fileRepository, times(1)).deleteByUserAndFilename(user, "test.txt");
    }

    @Test
    void deleteFile_NotFound() {
        UserEntity user = createTestUser();

        when(fileRepository.existsByUserAndFilename(user, "nonexistent.txt")).thenReturn(false);

        assertThrows(FileNotFoundException.class, () -> {
            fileService.deleteFile(user, "nonexistent.txt");
        });

        verify(fileRepository, never()).deleteByUserAndFilename(any(), any());
    }

    @Test
    void fileExists_ReturnsTrue() {
        UserEntity user = createTestUser();
        when(fileRepository.existsByUserAndFilename(user, "existing.txt")).thenReturn(true);
        assertTrue(fileService.fileExists(user, "existing.txt"));
    }

    @Test
    void fileExists_ReturnsFalse() {
        UserEntity user = createTestUser();
        when(fileRepository.existsByUserAndFilename(user, "nonexistent.txt")).thenReturn(false);
        assertFalse(fileService.fileExists(user, "nonexistent.txt"));
    }

    @Test
    void saveFile_IOException() throws IOException {
        UserEntity user = createTestUser();
        MultipartFile multipartFile = mock(MultipartFile.class);

        // Убрали ненужные стабы - оставляем только необходимые
        when(multipartFile.getSize()).thenReturn(100L);
        when(multipartFile.getBytes()).thenThrow(new IOException("File read error"));

        assertThrows(IOException.class, () -> {
            fileService.saveFile(user, "test.txt", multipartFile);
        });

        verify(fileRepository, never()).save(any());
    }
}
