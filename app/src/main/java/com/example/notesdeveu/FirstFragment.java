package com.example.notesdeveu;

import android.Manifest;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.notesdeveu.databinding.FragmentFirstBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FirstFragment extends Fragment {

    private FragmentFirstBinding binding;
    private AudioRecorderManager audioRecorderManager;
    private VoiceNotesManager voiceNotesManager;
    private Handler timerHandler;
    private Runnable timerRunnable;
    private long recordingStartTime;
    private String currentRecordingPath;

    // Permisos amb API moderna
    private boolean permissionToRecordAccepted = false;
    private String[] permissions = {Manifest.permission.RECORD_AUDIO};

    // Permission Result Launcher (modern replacement per requestPermissions)
    private ActivityResultLauncher<String[]> permissionLauncher =
        registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
            result -> {
                permissionToRecordAccepted = Boolean.TRUE.equals(
                    result.get(Manifest.permission.RECORD_AUDIO));

                if (!permissionToRecordAccepted) {
                    Toast.makeText(
                            getContext(),
                            "Permission needed",
                            Toast.LENGTH_LONG
                    ).show();
                    // No tanquem l'app, només mostrem el missatge
                }
            });

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentFirstBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        audioRecorderManager = new AudioRecorderManager(requireContext());
        voiceNotesManager = new VoiceNotesManager(requireContext());
        timerHandler = new Handler();

        // Configurem els listeners després d'inicialitzar els managers
        setupButtonListeners();

        updateUI();

        // Sol·licitem a l'usuari els permisos necessaris després que la vista estigui creada
        permissionLauncher.launch(permissions);
    }

    private void setupButtonListeners() {
        // Botó RECORD: Quan es polsi mostrarem la imatge ic_recording
        binding.record.setOnClickListener(v -> {
            binding.logo.setImageDrawable(
                    getResources().getDrawable(R.drawable.ic_recording, null)
            );

            if (permissionToRecordAccepted && audioRecorderManager != null) {
                startRecording();
            } else {
                permissionLauncher.launch(permissions);
            }
        });

        // Botó STOP: Quan es polsi mostrarem la imatge ic_idle
        binding.stop.setOnClickListener(v -> {
            binding.logo.setImageDrawable(
                    getResources().getDrawable(R.drawable.ic_idle, null)
            );

            if (audioRecorderManager != null) {
                if (audioRecorderManager.isRecording()) {
                    stopRecording();
                }
                if (audioRecorderManager.isPlaying()) {
                    audioRecorderManager.stopPlaying();
                    binding.tvRecordingStatus.setText("Reproducció aturada");
                }
            }
        });

        // Botó PLAY: Quan es polsi mostrarem la imatge ic_playing
        binding.play.setOnClickListener(v -> {
            binding.logo.setImageDrawable(
                    getResources().getDrawable(R.drawable.ic_playing, null)
            );

            if (currentRecordingPath != null && audioRecorderManager != null) {
                audioRecorderManager.startPlaying(currentRecordingPath);
                binding.tvRecordingStatus.setText("Reproduint...");
            } else {
                Toast.makeText(getContext(), "No hi ha gravació per reproduir", Toast.LENGTH_SHORT).show();
            }
        });

        // Botó per guardar la nota
        binding.btnSave.setOnClickListener(v -> saveRecording());

        // Botó per veure les notes guardades
        binding.btnViewNotes.setOnClickListener(v ->
                NavHostFragment.findNavController(FirstFragment.this)
                        .navigate(R.id.action_FirstFragment_to_SecondFragment)
        );
    }

    private void startRecording() {
        audioRecorderManager.startRecording();
        recordingStartTime = System.currentTimeMillis();

        binding.tvRecordingStatus.setText("Gravant...");
        binding.tvTimer.setVisibility(View.VISIBLE);
        binding.layoutSaveControls.setVisibility(View.GONE);

        startTimer();
    }

    private void stopRecording() {
        currentRecordingPath = audioRecorderManager.stopRecording();
        stopTimer();

        if (currentRecordingPath != null) {
            binding.tvRecordingStatus.setText("Gravació completada");
            binding.layoutSaveControls.setVisibility(View.VISIBLE);

            // Generar títol automàtic
            String autoTitle = "Nota " + new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
                    .format(new Date());
            binding.etNoteTitle.setText(autoTitle);
        } else {
            showError("Error al guardar la gravació");
            resetUI();
        }
    }

    private void saveRecording() {
        String title = binding.etNoteTitle.getText().toString().trim();
        if (TextUtils.isEmpty(title)) {
            binding.etNoteTitle.setError("Si us plau, introdueix un títol");
            return;
        }

        if (currentRecordingPath != null) {
            VoiceNote voiceNote = new VoiceNote();
            voiceNote.setId(String.valueOf(System.currentTimeMillis()));
            voiceNote.setTitle(title);
            voiceNote.setFilePath(currentRecordingPath);
            voiceNote.setTimestamp(System.currentTimeMillis());

            voiceNotesManager.saveVoiceNote(voiceNote);

            Toast.makeText(requireContext(), "Nota guardada correctament", Toast.LENGTH_SHORT).show();
            resetUI();
        }
    }

    private void startTimer() {
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                long elapsedTime = System.currentTimeMillis() - recordingStartTime;
                long seconds = elapsedTime / 1000;
                long minutes = seconds / 60;
                seconds = seconds % 60;

                binding.tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
                timerHandler.postDelayed(this, 1000);
            }
        };
        timerHandler.post(timerRunnable);
    }

    private void stopTimer() {
        if (timerRunnable != null) {
            timerHandler.removeCallbacks(timerRunnable);
        }
    }

    private void resetUI() {
        binding.logo.setImageDrawable(
                getResources().getDrawable(R.drawable.ic_idle, null)
        );
        binding.tvRecordingStatus.setText("Pulsa per gravar");
        binding.tvTimer.setVisibility(View.GONE);
        binding.tvTimer.setText("00:00");
        binding.layoutSaveControls.setVisibility(View.GONE);
        binding.etNoteTitle.setText("");
        currentRecordingPath = null;
    }

    private void updateUI() {
        resetUI();
    }

    private void showError(String message) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Error")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (audioRecorderManager != null) {
            audioRecorderManager.release();
        }
        stopTimer();
        binding = null; // Evitar memory leaks
    }
}

