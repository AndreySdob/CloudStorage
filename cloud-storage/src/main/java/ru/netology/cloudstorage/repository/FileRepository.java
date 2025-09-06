package ru.netology.cloudstorage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.netology.cloudstorage.entity.StorageFile;
import ru.netology.cloudstorage.entity.UserEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface FileRepository extends JpaRepository<StorageFile, Long> {
    List<StorageFile> findByUser(UserEntity user);
    Optional<StorageFile> findByUserAndFilename(UserEntity user, String filename);
    boolean existsByUserAndFilename(UserEntity user, String filename);
    void deleteByUserAndFilename(UserEntity user, String filename);
}
