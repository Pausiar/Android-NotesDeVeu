package com.example.notesdeveu;

import android.content.Context;
import android.media.AudioManager;
import android.media.MediaRecorder;
import android.media.MediaPlayer;
import android.os.Environment;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

public class AudioRecorderManager {
    private MediaRecorder mediaRecorder;
    private MediaPlayer mediaPlayer;
    private String audioFilePath;
    private boolean isRecording = false;
    private boolean isPlaying = false;
    private Context context;

    public AudioRecorderManager(Context context) {
        this.context = context;
    }

    public void startRecording() {
        if (isRecording) {
            return;
        }

        // Crear directori per a les gravacions si no existeix
        File audioDir = new File(context.getExternalFilesDir(Environment.DIRECTORY_MUSIC), "VoiceNotes");
        if (!audioDir.exists()) {
            audioDir.mkdirs();
        }

        // Generar nom únic per al fitxer amb extensió .ts per MPEG_2_TS
        String fileName = "voice_note_" + UUID.randomUUID().toString() + ".ts";
        audioFilePath = new File(audioDir, fileName).getAbsolutePath();

        // 1. Inicialitzem una nova instància de MediaRecorder
        mediaRecorder = new MediaRecorder(context);

        // 2. Establim la font d'àudio
        // Comprovem si UNPROCESSED està disponible, si no usem VOICE_RECOGNITION
        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        String unprocessedSupport = audioManager.getProperty(AudioManager.PROPERTY_SUPPORT_AUDIO_SOURCE_UNPROCESSED);

        if (unprocessedSupport != null && unprocessedSupport.equals("true")) {
            // UNPROCESSED disponible - àudio en brut sense processar
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.UNPROCESSED);
        } else {
            // Utilitzem VOICE_RECOGNITION que no utilitza AGC ni supressió de soroll
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.VOICE_RECOGNITION);
        }

        // 3. Establim el format del fitxer de sortida (MPEG_2_TS per streaming en temps real)
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_2_TS);

        // 4. Establim el nom del fitxer de sortida
        mediaRecorder.setOutputFile(audioFilePath);

        // 5. Establim el codificador d'àudio
        mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);

        try {
            // 6. Completem la inicialització
            mediaRecorder.prepare();

            // 7. Engeguem la gravadora
            mediaRecorder.start();
            isRecording = true;
        } catch (IOException e) {
            e.printStackTrace();
            // Alliberem recursos en cas d'error
            mediaRecorder.release();
            mediaRecorder = null;
        }
    }

    public String stopRecording() {
        if (!isRecording) {
            return null;
        }

        try {
            // 7. Aturem la gravadora
            mediaRecorder.stop();

            // 8. Alliberem els recursos al més aviat possible
            mediaRecorder.release();
            mediaRecorder = null;
            isRecording = false;
            return audioFilePath;
        } catch (RuntimeException e) {
            e.printStackTrace();
            // Alliberem recursos en cas d'error
            if (mediaRecorder != null) {
                mediaRecorder.release();
                mediaRecorder = null;
            }
            isRecording = false;
            return null;
        }
    }

    public void startPlaying(String filePath) {
        if (isPlaying) {
            stopPlaying();
        }

        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(filePath);
            mediaPlayer.prepare();
            mediaPlayer.start();
            isPlaying = true;

            mediaPlayer.setOnCompletionListener(mp -> {
                isPlaying = false;
                mp.release();
                mediaPlayer = null;
            });
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void stopPlaying() {
        if (mediaPlayer != null && isPlaying) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
            isPlaying = false;
        }
    }

    public boolean isRecording() {
        return isRecording;
    }

    public boolean isPlaying() {
        return isPlaying;
    }

    public void release() {
        // Alliberem recursos de MediaRecorder
        if (mediaRecorder != null) {
            mediaRecorder.release();
            mediaRecorder = null;
        }
        // Alliberem recursos de MediaPlayer
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
