package com.fileEncryption.secure_notes_api.service;

import com.fileEncryption.secure_notes_api.entity.FileEntity;
import com.fileEncryption.secure_notes_api.entity.User;
import com.fileEncryption.secure_notes_api.repository.FileRepository;
import com.fileEncryption.secure_notes_api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;

@Service
public class FileService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    private final FileRepository fileRepository;
    private final UserRepository userRepository;

    public FileService(FileRepository fileRepository, UserRepository userRepository) {
        this.fileRepository = fileRepository;
        this.userRepository = userRepository;
    }

    // Giriş yapmış kullanıcıyı getir
    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
    }

    // Dosya yükle — artık kullanıcı da atanıyor
    public FileEntity uploadFile(MultipartFile file) throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        FileEntity fileEntity = new FileEntity();
        fileEntity.setFileName(file.getOriginalFilename());
        fileEntity.setFileType(file.getContentType());
        fileEntity.setFilePath(filePath.toString());
        fileEntity.setUser(getCurrentUser()); // YENİ — sahibi atanıyor

        return fileRepository.save(fileEntity);
    }

    // Sadece giriş yapan kullanıcının dosyalarını listele
    public List<FileEntity> getAllFiles() {
        return fileRepository.findByUser(getCurrentUser()); // YENİ — kullanıcıya özel
    }

    public FileEntity getFileById(Long id) {
        FileEntity file = fileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dosya bulunamadı"));

        // Güvenlik: başkasının dosyasına erişilemesin
        if (!file.getUser().getId().equals(getCurrentUser().getId())) {
            throw new RuntimeException("Bu dosyaya erişim yetkiniz yok");
        }

        return file;
    }

    public void deleteFile(Long id) throws IOException {
        FileEntity file = getFileById(id); // içinde yetki kontrolü var
        Files.deleteIfExists(Paths.get(file.getFilePath()));
        fileRepository.deleteById(id);
    }
}