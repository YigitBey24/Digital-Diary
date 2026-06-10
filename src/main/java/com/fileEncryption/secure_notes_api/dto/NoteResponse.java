package com.fileEncryption.secure_notes_api.dto;

public class NoteResponse {
    private Long id;
    private String title;
    private String content;
    private String username;

    public NoteResponse(Long id, String title, String content, String username) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.username = username;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getUsername() { return username; }
}