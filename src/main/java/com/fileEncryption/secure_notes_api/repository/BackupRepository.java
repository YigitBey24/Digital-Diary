package com.fileEncryption.secure_notes_api.repository;

import com.fileEncryption.secure_notes_api.entity.BackupMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BackupRepository extends JpaRepository<BackupMetadata, Long> {

    // Belirli kullanıcının tüm yedeklerini tarihe göre yeniden eskiye listele
    List<BackupMetadata> findByUsernameOrderByCreatedAtDesc(String username);

    // Sadece başarılı yedekleri getir
    List<BackupMetadata> findByUsernameAndSuccessOrderByCreatedAtDesc(String username, boolean success);
}