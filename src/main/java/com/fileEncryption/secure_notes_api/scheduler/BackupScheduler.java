package com.fileEncryption.secure_notes_api.scheduler;

import com.fileEncryption.secure_notes_api.entity.BackupMetadata;
import com.fileEncryption.secure_notes_api.entity.FileEntity;
import com.fileEncryption.secure_notes_api.entity.Note;
import com.fileEncryption.secure_notes_api.entity.User;
import com.fileEncryption.secure_notes_api.repository.BackupRepository;
import com.fileEncryption.secure_notes_api.repository.FileRepository;
import com.fileEncryption.secure_notes_api.repository.NoteRepository;
import com.fileEncryption.secure_notes_api.repository.UserRepository;
import com.fileEncryption.secure_notes_api.service.EncryptionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@EnableScheduling
public class BackupScheduler {

    @Value("${backup.dir:backups}")
    private String backupDir;

    private final UserRepository userRepository;
    private final NoteRepository noteRepository;
    private final FileRepository fileRepository;
    private final BackupRepository backupRepository;
    private final EncryptionService encryptionService;

    public BackupScheduler(UserRepository userRepository,
                           NoteRepository noteRepository,
                           FileRepository fileRepository,
                           BackupRepository backupRepository,
                           EncryptionService encryptionService) {
        this.userRepository = userRepository;
        this.noteRepository = noteRepository;
        this.fileRepository = fileRepository;
        this.backupRepository = backupRepository;
        this.encryptionService = encryptionService;
    }

    // ----------------------------------------------------------------
    // Her gece 02:00'de tüm kullanıcılar için otomatik yedek alır
    // cron = "saniye dakika saat gün ay haftanınGünü"
    // ----------------------------------------------------------------
    @Scheduled(cron = "0 0 2 * * *")
    public void runDailyBackup() {
        System.out.println("[BackupScheduler] Otomatik yedekleme başladı: "
                + LocalDateTime.now());

        List<User> allUsers = userRepository.findAll();
        int success = 0;
        int fail = 0;

        for (User user : allUsers) {
            BackupMetadata meta = new BackupMetadata();
            meta.setUsername(user.getUsername());
            meta.setBackupType("AUTO");
            meta.setCreatedAt(LocalDateTime.now());

            try {
                // 1) Kullanıcıya ait verileri topla
                List<Note> notes = noteRepository.findByUser(user);
                List<FileEntity> files = fileRepository.findAll();

                // 2) JSON'a çevir
                Map<String, Object> backupData = new HashMap<>();
                backupData.put("username", user.getUsername());
                backupData.put("backupTime", LocalDateTime.now().toString());
                backupData.put("notes", notes);
                backupData.put("files", files);

                ObjectMapper mapper = new ObjectMapper();
                mapper.registerModule(new JavaTimeModule());
                String json = mapper.writeValueAsString(backupData);

                // 3) AES/GCM ile şifrele
                String encrypted = encryptionService.encrypt(json);

                // 4) Dosyaya yaz
                Path backupPath = Paths.get(backupDir);
                if (!Files.exists(backupPath)) {
                    Files.createDirectories(backupPath);
                }

                String fileName = user.getUsername() + "_AUTO_"
                        + LocalDateTime.now().format(
                                DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
                        + ".bak";
                Path filePath = backupPath.resolve(fileName);
                Files.write(filePath, encrypted.getBytes(StandardCharsets.UTF_8));

                // 5) Metadata kaydet
                meta.setFilePath(filePath.toString());
                meta.setSuccess(true);
                success++;

            } catch (Exception e) {
                meta.setSuccess(false);
                meta.setErrorMessage(e.getMessage());
                fail++;
                System.out.println("[BackupScheduler] Hata - kullanıcı: "
                        + user.getUsername() + " | " + e.getMessage());
            }

            backupRepository.save(meta);
        }

        System.out.println("[BackupScheduler] Tamamlandı. Başarılı: "
                + success + " | Başarısız: " + fail);
    }
}