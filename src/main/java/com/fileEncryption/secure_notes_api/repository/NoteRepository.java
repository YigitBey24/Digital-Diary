package com.fileEncryption.secure_notes_api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fileEncryption.secure_notes_api.entity.Note;
import com.fileEncryption.secure_notes_api.entity.User;

public interface NoteRepository extends JpaRepository<Note, Long> {

    List<Note> findByUser(User user);

}