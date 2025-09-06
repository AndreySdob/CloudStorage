package ru.netology.cloudstorage.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.netology.cloudstorage.entity.StorageFile;
import ru.netology.cloudstorage.entity.UserEntity;
import ru.netology.cloudstorage.exception.FileNotFoundException;
import ru.netology.cloudstorage.repository.FileRepository;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FileService {

    private final FileRepository fileRepository;

    public List<StorageFile> getUserFiles(UserEntity user) {
        return fileRepository.findByUser(user);
    }

    public StorageFile saveFile(UserEntity user, String filename, MultipartFile file) throws IOException {
        StorageFile storageFile = StorageFile.builder()
                .filename(filename)
                .size(file.getSize())
                .content(file.getBytes())
                .user(user)
                .build();

        return fileRepository.save(storageFile);
    }

    public StorageFile getFile(UserEntity user, String filename) {
        return fileRepository.findByUserAndFilename(user, filename)
                .orElseThrow(() -> new FileNotFoundException("File not found: " + filename));
    }

    public void deleteFile(UserEntity user, String filename) {
        if (!fileRepository.existsByUserAndFilename(user, filename)) {
            throw new FileNotFoundException("File not found: " + filename);
        }
        fileRepository.deleteByUserAndFilename(user, filename);
    }

    public boolean fileExists(UserEntity user, String filename) {
        return fileRepository.existsByUserAndFilename(user, filename);
    }
}