package ru.netology.cloudstorage.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.netology.cloudstorage.dto.ErrorResponse;
import ru.netology.cloudstorage.dto.FileResponse;
import ru.netology.cloudstorage.entity.StorageFile;
import ru.netology.cloudstorage.entity.UserEntity;
import ru.netology.cloudstorage.exception.FileNotFoundException;
import ru.netology.cloudstorage.service.FileService;
import ru.netology.cloudstorage.service.UserService;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;
    private final UserService userService;

    @GetMapping("list")
    public ResponseEntity<List<FileResponse>> listFiles(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            UserEntity user = getUserFromDetails(userDetails);
            List<StorageFile> files = fileService.getUserFiles(user);

            List<FileResponse> response = files.stream()
                    .map(file -> new FileResponse(file.getFilename(), file.getSize()))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error getting file list for user: {}", userDetails.getUsername(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping(value = "file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadFile(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails) {

        try {
            UserEntity user = getUserFromDetails(userDetails);
            String filename = file.getOriginalFilename();

            if (filename == null || filename.isEmpty() || filename.contains("..")) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Invalid filename", 400));
            }

            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("File is empty", 400));
            }

            if (fileService.fileExists(user, filename)) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("File already exists", 400));
            }

            fileService.saveFile(user, filename, file);
            log.info("File uploaded successfully: {} by user: {}", filename, user.getLogin());
            return ResponseEntity.ok().build();

        } catch (IOException e) {
            log.error("File upload error for user: {}", userDetails.getUsername(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to upload file", 500));
        } catch (Exception e) {
            log.error("Unexpected error during file upload", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Internal server error", 500));
        }
    }

    @PutMapping(value = "file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateFile(
            @RequestParam("filename") String filename,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails) {

        try {
            UserEntity user = getUserFromDetails(userDetails);

            if (filename == null || filename.isEmpty() || filename.contains("..")) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Invalid filename", 400));
            }

            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("File is empty", 400));
            }

            // Удаляем старый файл если существует и сохраняем новый
            if (fileService.fileExists(user, filename)) {
                fileService.deleteFile(user, filename);
            }

            fileService.saveFile(user, filename, file);
            log.info("File updated successfully: {} by user: {}", filename, user.getLogin());
            return ResponseEntity.ok().build();

        } catch (IOException e) {
            log.error("File update error for user: {}", userDetails.getUsername(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to update file", 500));
        } catch (Exception e) {
            log.error("Unexpected error during file update", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Internal server error", 500));
        }
    }

    @DeleteMapping("file")
    public ResponseEntity<?> deleteFile(
            @RequestParam("filename") String filename,
            @AuthenticationPrincipal UserDetails userDetails) {

        try {
            UserEntity user = getUserFromDetails(userDetails);

            if (filename == null || filename.isEmpty() || filename.contains("..")) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Invalid filename", 400));
            }

            fileService.deleteFile(user, filename);
            log.info("File deleted successfully: {} by user: {}", filename, user.getLogin());
            return ResponseEntity.ok().build();

        } catch (FileNotFoundException e) {
            log.warn("File not found for deletion: {}", filename);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error deleting file: {}", filename, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to delete file", 500));
        }
    }

    @GetMapping(value = "file", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<?> getFile(
            @RequestParam("filename") String filename,
            @AuthenticationPrincipal UserDetails userDetails) {

        try {
            UserEntity user = getUserFromDetails(userDetails);

            if (filename == null || filename.isEmpty() || filename.contains("..")) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Invalid filename", 400));
            }

            StorageFile file = fileService.getFile(user, filename);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getFilename() + "\"")
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE)
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(file.getSize()))
                    .body(file.getContent());

        } catch (FileNotFoundException e) {
            log.warn("File not found: {}", filename);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error retrieving file: {}", filename, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to retrieve file", 500));
        }
    }

    private UserEntity getUserFromDetails(UserDetails userDetails) {
        return userService.getUserByLogin(userDetails.getUsername());
    }
}