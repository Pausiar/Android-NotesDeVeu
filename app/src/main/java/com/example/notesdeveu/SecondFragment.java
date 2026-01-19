package com.example.notesdeveu;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.notesdeveu.databinding.FragmentSecondBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.util.List;

public class SecondFragment extends Fragment implements VoiceNotesAdapter.OnNoteClickListener {

    private FragmentSecondBinding binding;
    private VoiceNotesAdapter adapter;
    private VoiceNotesManager voiceNotesManager;
    private AudioRecorderManager audioManager;
    private List<VoiceNote> voiceNotes;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentSecondBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        voiceNotesManager = new VoiceNotesManager(requireContext());
        audioManager = new AudioRecorderManager(requireContext());

        setupRecyclerView();
        setupClickListeners();
        loadVoiceNotes();
    }

    private void setupRecyclerView() {
        binding.rvVoiceNotes.setLayoutManager(new LinearLayoutManager(requireContext()));
    }

    private void setupClickListeners() {
        binding.btnBackToRecord.setOnClickListener(v ->
                NavHostFragment.findNavController(SecondFragment.this)
                        .navigate(R.id.action_SecondFragment_to_FirstFragment)
        );
    }

    private void loadVoiceNotes() {
        voiceNotes = voiceNotesManager.getAllVoiceNotes();

        if (voiceNotes.isEmpty()) {
            binding.tvEmptyMessage.setVisibility(View.VISIBLE);
            binding.rvVoiceNotes.setVisibility(View.GONE);
        } else {
            binding.tvEmptyMessage.setVisibility(View.GONE);
            binding.rvVoiceNotes.setVisibility(View.VISIBLE);

            if (adapter == null) {
                adapter = new VoiceNotesAdapter(requireContext(), voiceNotes, this);
                binding.rvVoiceNotes.setAdapter(adapter);
            } else {
                adapter.updateNotes(voiceNotes);
            }
        }
    }

    @Override
    public void onPlayClick(VoiceNote note) {
        File audioFile = new File(note.getFilePath());

        if (!audioFile.exists()) {
            Toast.makeText(requireContext(), "Archivo de audio no encontrado", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            if (audioManager.isPlaying()) {
                audioManager.stopPlaying();
                Toast.makeText(requireContext(), "Reproducción detenida", Toast.LENGTH_SHORT).show();
            } else {
                audioManager.startPlaying(note.getFilePath());
                Toast.makeText(requireContext(), "Reproduciendo: " + note.getTitle(), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Error al reproducir el audio", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    @Override
    public void onDeleteClick(VoiceNote note) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Eliminar nota")
                .setMessage("¿Estás seguro de que deseas eliminar la nota \"" + note.getTitle() + "\"?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    // Eliminar archivo físico
                    File audioFile = new File(note.getFilePath());
                    if (audioFile.exists()) {
                        audioFile.delete();
                    }

                    // Eliminar de la base de datos
                    voiceNotesManager.deleteVoiceNote(note.getId());

                    // Actualizar la lista
                    loadVoiceNotes();

                    Toast.makeText(requireContext(), "Nota eliminada", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadVoiceNotes(); // Recargar las notas cuando se regrese a esta pantalla
    }

    @Override
    public void onPause() {
        super.onPause();
        // Detener cualquier reproducción en curso
        if (audioManager != null && audioManager.isPlaying()) {
            audioManager.stopPlaying();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (audioManager != null) {
            audioManager.release();
        }
        binding = null;
    }

}