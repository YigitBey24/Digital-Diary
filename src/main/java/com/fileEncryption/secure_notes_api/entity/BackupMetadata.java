package com.fileEncryption.secure_notes_api.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "backup_metadata")
public class BackupMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Yedeğin oluşturulma tarihi ve saati
    private LocalDateTime createdAt;

    // "MANUAL" (kullanıcı tetikledi) veya "AUTO" (zamanlayıcı tetikledi)
    private String backupType;

    // Şifreli .bak dosyasının diskteki tam yolu
    private String filePath;

    // Yedeği oluşturan kullanıcı adı
    private String username;

    // Başarılı mı değil mi
    private boolean success;

    // Hata varsa mesajı
    private String errorMessage;

    // --------------- GETTER / SETTER ---------------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getBackupType() {
        return backupType;
    }

    public void setBackupType(String backupType) {
        this.backupType = backupType;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}