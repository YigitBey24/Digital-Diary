package com.fileEncryption.secure_notes_api.repository;

import com.fileEncryption.secure_notes_api.entity.FileEntity;
import com.fileEncryption.secure_notes_api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FileRepository extends JpaRepository<FileEntity, Long> {

    // Belirli kullanıcıya ait dosyaları getir — NoteRepository'deki gibi
    List<FileEntity> findByUser(User user);
}