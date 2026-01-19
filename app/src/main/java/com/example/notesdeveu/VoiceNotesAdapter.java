package com.example.notesdeveu;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class VoiceNotesAdapter extends RecyclerView.Adapter<VoiceNotesAdapter.ViewHolder> {

    private List<VoiceNote> voiceNotes;
    private Context context;
    private OnNoteClickListener listener;

    public interface OnNoteClickListener {
        void onPlayClick(VoiceNote note);
        void onDeleteClick(VoiceNote note);
    }

    public VoiceNotesAdapter(Context context, List<VoiceNote> voiceNotes, OnNoteClickListener listener) {
        this.context = context;
        this.voiceNotes = voiceNotes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_voice_note, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        VoiceNote note = voiceNotes.get(position);

        holder.tvTitle.setText(note.getTitle());

        // Formatear fecha
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        holder.tvDate.setText(sdf.format(new Date(note.getTimestamp())));

        // Mostrar duración si está disponible
        if (note.getDuration() > 0) {
            holder.tvDuration.setText(note.getFormattedDuration());
        } else {
            holder.tvDuration.setText("--:--");
        }

        holder.btnPlay.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPlayClick(note);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(note);
            }
        });
    }

    @Override
    public int getItemCount() {
        return voiceNotes.size();
    }

    public void updateNotes(List<VoiceNote> newNotes) {
        this.voiceNotes = newNotes;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDate, tvDuration;
        MaterialButton btnPlay, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_note_title);
            tvDate = itemView.findViewById(R.id.tv_note_date);
            tvDuration = itemView.findViewById(R.id.tv_note_duration);
            btnPlay = itemView.findViewById(R.id.btn_play);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}
