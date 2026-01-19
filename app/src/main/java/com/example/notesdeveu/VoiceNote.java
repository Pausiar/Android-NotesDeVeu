package com.example.notesdeveu;

public class VoiceNote {
    private String id;
    private String title;
    private String filePath;
    private long timestamp;
    private long duration; // en milisegundos

    public VoiceNote() {
        this.timestamp = System.currentTimeMillis();
    }

    public VoiceNote(String id, String title, String filePath) {
        this.id = id;
        this.title = title;
        this.filePath = filePath;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters y setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public String getFormattedDuration() {
        long seconds = duration / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}
