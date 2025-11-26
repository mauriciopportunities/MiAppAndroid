package com.example.medicontrolpro.ui.citas;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medicontrolpro.R;
import com.example.medicontrolpro.data.CitaEntity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;

import java.util.List;

public class CitasAdapter extends RecyclerView.Adapter<CitasAdapter.CitaViewHolder> {

    private List<CitaEntity> citas;
    private OnItemClickListener itemClickListener;
    private Context context;

    public interface OnItemClickListener {
        void onItemClick(int position);
        void onItemLongClick(int position);
        void onEditClick(int position);
        void onDeleteClick(int position);
    }

    public CitasAdapter(List<CitaEntity> citas, Context context) {
        this.citas = citas;
        this.context = context;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    @NonNull
    @Override
    public CitaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cita, parent, false);
        return new CitaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CitaViewHolder holder, int position) {
        CitaEntity cita = citas.get(position);
        holder.bind(cita, itemClickListener);
    }

    @Override
    public int getItemCount() {
        return citas != null ? citas.size() : 0;
    }

    public void setCitas(List<CitaEntity> citas) {
        this.citas = citas;
        notifyDataSetChanged();
    }

    static class CitaViewHolder extends RecyclerView.ViewHolder {
        private TextView textDoctor, textEspecialidad, textFechaHora, textMotivo;
        private Chip chipEstado, chipSync;
        private MaterialButton btnEdit, btnDelete;
        private Context context;

        public CitaViewHolder(@NonNull View itemView) {
            super(itemView);
            context = itemView.getContext();

            textDoctor = itemView.findViewById(R.id.text_doctor);
            textEspecialidad = itemView.findViewById(R.id.text_especialidad);
            textFechaHora = itemView.findViewById(R.id.text_fecha_hora);
            textMotivo = itemView.findViewById(R.id.text_motivo);
            chipEstado = itemView.findViewById(R.id.text_estado);
            chipSync = itemView.findViewById(R.id.chip_sync);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }

        public void bind(CitaEntity cita, OnItemClickListener listener) {
            textDoctor.setText(cita.doctor != null ? cita.doctor : "No especificado");
            textEspecialidad.setText(cita.especialidad != null ? cita.especialidad : "No especificada");
            textFechaHora.setText(String.format("%s - %s",
                    cita.fecha != null ? cita.fecha : "No especificada",
                    cita.hora != null ? cita.hora : "No especificada"));
            textMotivo.setText(cita.motivo != null ? cita.motivo : "No especificado");

            configurarEstadoChip(cita.estado != null ? cita.estado : "Pendiente");
            configurarSincronizacionChip(cita);

            itemView.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onItemClick(getAdapterPosition());
                }
            });

            btnEdit.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onEditClick(getAdapterPosition());
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onDeleteClick(getAdapterPosition());
                }
            });
        }

        private void configurarEstadoChip(String estado) {
            chipEstado.setText(estado);

            int colorResId;
            switch (estado.toLowerCase()) {
                case "confirmada":
                case "confirmado":
                    colorResId = R.color.estado_confirmado;
                    break;
                case "pendiente":
                    colorResId = R.color.estado_pendiente;
                    break;
                case "cancelada":
                case "cancelado":
                    colorResId = R.color.estado_cancelado;
                    break;
                case "completada":
                case "completado":
                    colorResId = R.color.estado_completado;
                    break;
                default:
                    colorResId = R.color.textDark;
            }

            int backgroundColor = ContextCompat.getColor(context, colorResId);
            chipEstado.setChipBackgroundColor(android.content.res.ColorStateList.valueOf(backgroundColor));
        }

        private void configurarSincronizacionChip(CitaEntity cita) {
            // ✅ ELIMINADO: Código problemático que causaba el crash
            // Simplemente ocultar el chip de sync por ahora
            chipSync.setVisibility(View.GONE);
        }
    }
}