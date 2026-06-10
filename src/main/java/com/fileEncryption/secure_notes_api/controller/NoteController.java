package com.fileEncryption.secure_notes_api.controller;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.fileEncryption.secure_notes_api.dto.NoteResponse;
import com.fileEncryption.secure_notes_api.entity.Note;
import com.fileEncryption.secure_notes_api.service.NoteService;

@RestController
@RequestMapping("/notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @PostMapping
    public NoteResponse createNote(@RequestBody Note note) {
        return noteService.saveNote(note);
    }

    @GetMapping
    public List<NoteResponse> getAllNotes() {
        return noteService.getAllNotes();
    }

    @PutMapping("/{id}")
    public NoteResponse updateNote(@PathVariable Long id, @RequestBody Note updatedNote) {
        return noteService.updateNote(id, updatedNote);
    }

    @DeleteMapping("/{id}")
    public String deleteNote(@PathVariable Long id) {
        noteService.deleteNote(id);
        return "Note deleted successfully";
    }
}