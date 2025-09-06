package ru.netology.cloudstorage.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileResponse {
    private String filename;
    private Long size;

    // Добавьте геттеры, если их нет
    public String getFilename() {
        return filename;
    }

    public Long getSize() {
        return size;
    }
}