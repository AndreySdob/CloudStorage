package ru.netology.cloudstorage.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import ru.netology.cloudstorage.config.TestSecurityConfig;
import ru.netology.cloudstorage.entity.StorageFile;
import ru.netology.cloudstorage.entity.UserEntity;
import ru.netology.cloudstorage.exception.FileNotFoundException;
import ru.netology.cloudstorage.service.FileService;
import ru.netology.cloudstorage.service.UserService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FileController.class)
@Import(TestSecurityConfig.class)
class FileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FileService fileService;

    @MockBean
    private UserService userService;

    private UserEntity createTestUser() {
        return UserEntity.builder()
                .id(1L)
                .login("testuser")
                .password("password")
                .enabled(true)
                .build();
    }

    @Test
    @WithMockUser(username = "testuser")
    void testListFiles() throws Exception {
        UserEntity user = createTestUser();
        StorageFile file = StorageFile.builder()
                .filename("test.txt")
                .size(100L)
                .build();

        when(userService.getUserByLogin("testuser")).thenReturn(user);
        when(fileService.getUserFiles(user)).thenReturn(List.of(file));

        mockMvc.perform(get("/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].filename").value("test.txt"))
                .andExpect(jsonPath("$[0].size").value(100));
    }

    @Test
    @WithMockUser(username = "testuser")
    void testDeleteFile() throws Exception {
        UserEntity user = createTestUser();

        when(userService.getUserByLogin("testuser")).thenReturn(user);
        when(fileService.fileExists(user, "test.txt")).thenReturn(true);

        mockMvc.perform(delete("/file")
                        .param("filename", "test.txt"))
                .andExpect(status().isOk());

        verify(fileService, times(1)).deleteFile(user, "test.txt");
    }

    @Test
    @WithMockUser(username = "testuser")
    void testDeleteFileNotFound() throws Exception {
        UserEntity user = createTestUser();

        when(userService.getUserByLogin("testuser")).thenReturn(user);
        when(fileService.fileExists(user, "nonexistent.txt")).thenReturn(false);
        doThrow(new FileNotFoundException("File not found"))
                .when(fileService).deleteFile(user, "nonexistent.txt");

        mockMvc.perform(delete("/file")
                        .param("filename", "nonexistent.txt"))
                .andExpect(status().isNotFound());
    }
}