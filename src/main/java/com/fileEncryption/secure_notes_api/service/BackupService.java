package com.fileEncryption.secure_notes_api.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fileEncryption.secure_notes_api.entity.BackupMetadata;
import com.fileEncryption.secure_notes_api.entity.FileEntity;
import com.fileEncryption.secure_notes_api.entity.Note;
import com.fileEncryption.secure_notes_api.entity.User;
import com.fileEncryption.secure_notes_api.repository.BackupRepository;
import com.fileEncryption.secure_notes_api.repository.FileRepository;
import com.fileEncryption.secure_notes_api.repository.NoteRepository;
import com.fileEncryption.secure_notes_api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BackupService {

    @Value("${backup.dir:backups}")
    private String backupDir;

    private final NoteRepository noteRepository;
    private final FileRepository fileRepository;
    private final UserRepository userRepository;
    private final BackupRepository backupRepository;
    private final EncryptionService encryptionService;

    public BackupService(NoteRepository noteRepository,
                         FileRepository fileRepository,
                         UserRepository userRepository,
                         BackupRepository backupRepository,
                         EncryptionService encryptionService) {
        this.noteRepository = noteRepository;
        this.fileRepository = fileRepository;
        this.userRepository = userRepository;
        this.backupRepository = backupRepository;
        this.encryptionService = encryptionService;
    }

    // Giriş yapmış kullanıcıyı getir
    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
    }

    // ----------------------------------------------------------------
    // YEDEK OLUŞTUR
    // ----------------------------------------------------------------
    public BackupMetadata createBackup(String backupType) {
        User user = getCurrentUser();
        BackupMetadata meta = new BackupMetadata();
        meta.setUsername(user.getUsername());
        meta.setBackupType(backupType);
        meta.setCreatedAt(LocalDateTime.now());

        try {
            // 1) Sadece bu kullanıcıya ait notları ve dosyaları getir
            List<Note> notes = noteRepository.findByUser(user);
            List<FileEntity> files = fileRepository.findByUser(user); // GÜNCELLENDİ

            // 2) Tek bir Map içine koy
            Map<String, Object> backupData = new HashMap<>();
            backupData.put("username", user.getUsername());
            backupData.put("backupTime", LocalDateTime.now().toString());
            backupData.put("notes", notes);
            backupData.put("files", files);

            // 3) Map → JSON string
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            String json = mapper.writeValueAsString(backupData);

            // 4) JSON → AES/GCM ile şifrele
            String encrypted = encryptionService.encrypt(json);

            // 5) backups/ klasörünü oluştur ve dosyayı kaydet
            Path backupPath = Paths.get(backupDir);
            if (!Files.exists(backupPath)) {
                Files.createDirectories(backupPath);
            }

            String fileName = user.getUsername() + "_"
                    + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
                    + ".bak";
            Path filePath = backupPath.resolve(fileName);
            Files.write(filePath, encrypted.getBytes(StandardCharsets.UTF_8));

            // 6) Metadata kaydet
            meta.setFilePath(filePath.toString());
            meta.setSuccess(true);

        } catch (Exception e) {
            meta.setSuccess(false);
            meta.setErrorMessage(e.getMessage());
        }

        return backupRepository.save(meta);
    }

    // ----------------------------------------------------------------
    // YEDEKLERİ LİSTELE
    // ----------------------------------------------------------------
    public List<BackupMetadata> listBackups() {
        User user = getCurrentUser();
        return backupRepository.findByUsernameOrderByCreatedAtDesc(user.getUsername());
    }

    // ----------------------------------------------------------------
    // KURTARMA — seçilen yedeği geri yükle
    // ----------------------------------------------------------------
    public String restoreBackup(Long backupId) {
        User user = getCurrentUser();

        // 1) Metadata'yı bul
        BackupMetadata meta = backupRepository.findById(backupId)
                .orElseThrow(() -> new RuntimeException("Yedek bulunamadı: " + backupId));

        // Güvenlik: sadece kendi yedeğini geri yükleyebilir
        if (!meta.getUsername().equals(user.getUsername())) {
            throw new RuntimeException("Bu yedeğe erişim yetkiniz yok");
        }

        if (!meta.isSuccess()) {
            throw new RuntimeException("Bu yedek başarısız kaydedilmiş, geri yüklenemez");
        }

        try {
            // 2) .bak dosyasını oku
            Path filePath = Paths.get(meta.getFilePath());
            if (!Files.exists(filePath)) {
                throw new RuntimeException("Yedek dosyası diskte bulunamadı: " + meta.getFilePath());
            }
            String encrypted = new String(Files.readAllBytes(filePath), StandardCharsets.UTF_8);

            // 3) Şifre çöz → JSON
            String json = encryptionService.decrypt(encrypted);

            // 4) JSON → Map
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            Map<String, Object> backupData = mapper.readValue(json, Map.class);

            // 5) Notları geri yükle
            List<Map<String, Object>> notesData =
                    (List<Map<String, Object>>) backupData.get("notes");

            if (notesData != null) {
                for (Map<String, Object> noteMap : notesData) {
                    String title = (String) noteMap.get("title");
                    String content = (String) noteMap.get("content");

                    // Aynı başlıklı not yoksa ekle
                    boolean exists = noteRepository.findByUser(user)
                            .stream()
                            .anyMatch(n -> n.getTitle().equals(title));

                    if (!exists) {
                        Note note = new Note();
                        note.setTitle(title);
                        note.setContent(content);
                        note.setUser(user);
                        noteRepository.save(note);
                    }
                }
            }

            // 6) Dosya meta kayıtlarını geri yükle
            List<Map<String, Object>> filesData =
                    (List<Map<String, Object>>) backupData.get("files");

            if (filesData != null) {
                for (Map<String, Object> fileMap : filesData) {
                    String fileName = (String) fileMap.get("fileName");
                    String fileType = (String) fileMap.get("fileType");
                    String existingPath = (String) fileMap.get("filePath");

                    // DB'de kayıt yoksa ekle
                    boolean exists = fileRepository.findByUser(user)
                            .stream()
                            .anyMatch(f -> f.getFileName().equals(fileName));

                    if (!exists) {
                        FileEntity fe = new FileEntity();
                        fe.setFileName(fileName);
                        fe.setFileType(fileType);
                        fe.setFilePath(existingPath);
                        fe.setUser(user); // GÜNCELLENDİ — sahibi atanıyor
                        fileRepository.save(fe);
                    }
                }
            }

            return "Geri yükleme başarılı. Yedek tarihi: " + meta.getCreatedAt();

        } catch (IOException e) {
            throw new RuntimeException("Geri yükleme sırasında hata: " + e.getMessage());
        }
    }
}