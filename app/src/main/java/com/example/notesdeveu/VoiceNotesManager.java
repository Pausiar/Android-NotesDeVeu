package com.example.notesdeveu;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class VoiceNotesManager {
    private static final String PREFS_NAME = "VoiceNotesPrefs";
    private static final String NOTES_KEY = "voice_notes";

    private SharedPreferences sharedPreferences;
    private Gson gson;

    public VoiceNotesManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void saveVoiceNote(VoiceNote voiceNote) {
        List<VoiceNote> notes = getAllVoiceNotes();
        notes.add(voiceNote);
        saveNotesList(notes);
    }

    public List<VoiceNote> getAllVoiceNotes() {
        String notesJson = sharedPreferences.getString(NOTES_KEY, null);
        if (notesJson != null) {
            Type listType = new TypeToken<List<VoiceNote>>(){}.getType();
            List<VoiceNote> notes = gson.fromJson(notesJson, listType);
            // Ordenar por timestamp descendente (más recientes primero)
            Collections.sort(notes, new Comparator<VoiceNote>() {
                @Override
                public int compare(VoiceNote o1, VoiceNote o2) {
                    return Long.compare(o2.getTimestamp(), o1.getTimestamp());
                }
            });
            return notes;
        }
        return new ArrayList<>();
    }

    public void deleteVoiceNote(String noteId) {
        List<VoiceNote> notes = getAllVoiceNotes();
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).getId().equals(noteId)) {
                notes.remove(i);
                break;
            }
        }
        saveNotesList(notes);
    }

    public VoiceNote getVoiceNoteById(String noteId) {
        List<VoiceNote> notes = getAllVoiceNotes();
        for (VoiceNote note : notes) {
            if (note.getId().equals(noteId)) {
                return note;
            }
        }
        return null;
    }

    public void updateVoiceNote(VoiceNote updatedNote) {
        List<VoiceNote> notes = getAllVoiceNotes();
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).getId().equals(updatedNote.getId())) {
                notes.set(i, updatedNote);
                break;
            }
        }
        saveNotesList(notes);
    }

    private void saveNotesList(List<VoiceNote> notes) {
        String notesJson = gson.toJson(notes);
        sharedPreferences.edit().putString(NOTES_KEY, notesJson).apply();
    }

    public int getNotesCount() {
        return getAllVoiceNotes().size();
    }
}
