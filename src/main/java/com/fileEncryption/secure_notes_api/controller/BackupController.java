package com.fileEncryption.secure_notes_api.controller;

import com.fileEncryption.secure_notes_api.entity.BackupMetadata;
import com.fileEncryption.secure_notes_api.service.BackupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/backup")
public class BackupController {

    private final BackupService backupService;

    public BackupController(BackupService backupService) {
        this.backupService = backupService;
    }

    // ----------------------------------------------------------------
    // Manuel yedek oluştur
    // POST /backup/create
    // ----------------------------------------------------------------
    @PostMapping("/create")
    public ResponseEntity<BackupMetadata> createBackup() {
        BackupMetadata meta = backupService.createBackup("MANUAL");
        if (meta.isSuccess()) {
            return ResponseEntity.ok(meta);
        } else {
            return ResponseEntity.internalServerError().body(meta);
        }
    }

    // ----------------------------------------------------------------
    // Yedek listesini getir
    // GET /backup/list
    // ----------------------------------------------------------------
    @GetMapping("/list")
    public ResponseEntity<List<BackupMetadata>> listBackups() {
        return ResponseEntity.ok(backupService.listBackups());
    }

    // ----------------------------------------------------------------
    // Seçilen yedeği geri yükle
    // POST /backup/restore/{id}
    // ----------------------------------------------------------------
    @PostMapping("/restore/{id}")
    public ResponseEntity<String> restoreBackup(@PathVariable Long id) {
        try {
            String result = backupService.restoreBackup(id);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Hata: " + e.getMessage());
        }
    }
}