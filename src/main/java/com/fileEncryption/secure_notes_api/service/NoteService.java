package com.fileEncryption.secure_notes_api.service;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import com.fileEncryption.secure_notes_api.dto.NoteResponse;
import com.fileEncryption.secure_notes_api.entity.Note;
import com.fileEncryption.secure_notes_api.entity.User;
import com.fileEncryption.secure_notes_api.repository.NoteRepository;
import com.fileEncryption.secure_notes_api.repository.UserRepository;

@Service
public class NoteService {

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;

    public NoteService(NoteRepository noteRepository, UserRepository userRepository) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
    }

    private NoteResponse toResponse(Note note) {
        return new NoteResponse(
                note.getId(),
                note.getTitle(),
                note.getContent(),
                note.getUser().getUsername()
        );
    }

    public NoteResponse saveNote(Note note) {
        User user = getCurrentUser();
        note.setUser(user);
        return toResponse(noteRepository.save(note));
    }

    public List<NoteResponse> getAllNotes() {
        User user = getCurrentUser();
        return noteRepository.findByUser(user)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public NoteResponse updateNote(Long id, Note updatedNote) {
        User user = getCurrentUser();
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Not bulunamadı"));
        if (!note.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Bu notu düzenleme yetkiniz yok");
        }
        note.setTitle(updatedNote.getTitle());
        note.setContent(updatedNote.getContent());
        return toResponse(noteRepository.save(note));
    }

    public void deleteNote(Long id) {
        User user = getCurrentUser();
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Not bulunamadı"));
        if (!note.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Bu notu silme yetkiniz yok");
        }
        noteRepository.delete(note);
    }
}