package com.example.medicontrolpro.ui.expediente;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medicontrolpro.R;
import com.example.medicontrolpro.data.ExpedienteEntity;
import com.google.android.material.chip.Chip;

import java.util.List;

public class ExpedienteAdapter extends RecyclerView.Adapter<ExpedienteAdapter.ExpedienteViewHolder> {

    private List<ExpedienteEntity> expedientes;
    private OnItemClickListener itemClickListener;
    private Context context;

    public interface OnItemClickListener {
        void onItemClick(int position);
        void onEditClick(int position);
        void onDeleteClick(int position);
    }

    public ExpedienteAdapter(List<ExpedienteEntity> expedientes, Context context) {
        this.expedientes = expedientes;
        this.context = context;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    public void setExpedientes(List<ExpedienteEntity> expedientes) {
        this.expedientes = expedientes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExpedienteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expediente, parent, false);
        return new ExpedienteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpedienteViewHolder holder, int position) {
        ExpedienteEntity expediente = expedientes.get(position);
        holder.bind(expediente, itemClickListener);
    }

    @Override
    public int getItemCount() {
        return expedientes != null ? expedientes.size() : 0;
    }

    static class ExpedienteViewHolder extends RecyclerView.ViewHolder {
        // ✅ VISTAS DE TU XML ACTUAL
        private TextView textDoctor, textEspecialidad, textFechaCita, textFechaCreacion;
        private TextView textDiagnostico, textTratamiento, textMedicamentos, textNotas;
        private Chip chipSync;
        private ImageButton btnEdit, btnDelete;
        private Context context;

        public ExpedienteViewHolder(@NonNull View itemView) {
            super(itemView);
            context = itemView.getContext();

            // ✅ INICIALIZAR VISTAS EXISTENTES
            textDoctor = itemView.findViewById(R.id.text_doctor);
            textEspecialidad = itemView.findViewById(R.id.text_especialidad);
            textFechaCita = itemView.findViewById(R.id.text_fecha_cita);
            textFechaCreacion = itemView.findViewById(R.id.text_fecha_creacion);
            textDiagnostico = itemView.findViewById(R.id.text_diagnostico);
            textTratamiento = itemView.findViewById(R.id.text_tratamiento);
            textMedicamentos = itemView.findViewById(R.id.text_medicamentos);
            textNotas = itemView.findViewById(R.id.text_notas);
            chipSync = itemView.findViewById(R.id.chip_sync);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }

        public void bind(ExpedienteEntity expediente, OnItemClickListener listener) {
            // ✅ CONFIGURAR TEXTO CON CAMPOS EXISTENTES Y NUEVOS
            textDoctor.setText(expediente.doctor != null ? expediente.doctor : "Doctor no especificado");
            textEspecialidad.setText(expediente.especialidad != null ? expediente.especialidad : "Especialidad no especificada");

            String fechaCita = expediente.fechaCita != null ? expediente.fechaCita : "No especificada";
            textFechaCita.setText("Cita: " + fechaCita);

            textFechaCreacion.setText(expediente.fechaCreacion != null ? expediente.fechaCreacion : "Fecha no especificada");

            // ✅ USAR NUEVOS CAMPOS PARA MEJORAR LA INFORMACIÓN
            // Diagnóstico - usar el campo existente
            textDiagnostico.setText(expediente.diagnostico != null && !expediente.diagnostico.isEmpty() ?
                    expediente.diagnostico : "No especificado");

            // Tratamiento - usar el campo existente
            textTratamiento.setText(expediente.tratamiento != null && !expediente.tratamiento.isEmpty() ?
                    expediente.tratamiento : "No especificado");

            // Medicamentos - usar el campo existente
            textMedicamentos.setText(expediente.medicamentos != null && !expediente.medicamentos.isEmpty() ?
                    expediente.medicamentos : "No especificados");

            // Notas - combinar campos existentes y nuevos
            String notasCompletas = construirNotasCompletas(expediente);
            textNotas.setText(notasCompletas);

            // ✅ CONFIGURAR SINCRONIZACIÓN
            if (chipSync != null) {
                if (expediente.isSincronizado()) {
                    chipSync.setVisibility(View.VISIBLE);
                    chipSync.setText("Sincronizado");
                } else {
                    chipSync.setVisibility(View.GONE);
                }
            }

            // ✅ CONFIGURAR LISTENERS
            itemView.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onItemClick(getAdapterPosition());
                }
            });

            if (btnEdit != null) {
                btnEdit.setOnClickListener(v -> {
                    if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                        listener.onEditClick(getAdapterPosition());
                    }
                });
            }

            if (btnDelete != null) {
                btnDelete.setOnClickListener(v -> {
                    if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                        listener.onDeleteClick(getAdapterPosition());
                    }
                });
            }
        }

        // ✅ MÉTODO PARA CONSTRUIR NOTAS COMPLETAS CON NUEVOS CAMPOS
        private String construirNotasCompletas(ExpedienteEntity expediente) {
            StringBuilder notasBuilder = new StringBuilder();

            // Notas existentes
            if (expediente.notas != null && !expediente.notas.isEmpty()) {
                notasBuilder.append(expediente.notas);
            }

            // ✅ AGREGAR NUEVOS CAMPOS COMO INFORMACIÓN ADICIONAL
            // Síntomas
            if (expediente.sintomas != null && !expediente.sintomas.isEmpty()) {
                if (notasBuilder.length() > 0) notasBuilder.append(" • ");
                notasBuilder.append("Sx: ").append(expediente.sintomas);
            }

            // Alergias
            if (expediente.alergias != null && !expediente.alergias.isEmpty()) {
                if (notasBuilder.length() > 0) notasBuilder.append(" • ");
                notasBuilder.append("Alerg: ").append(expediente.alergias);
            }

            // Signos vitales
            if (expediente.signosVitales != null && !expediente.signosVitales.isEmpty()) {
                if (notasBuilder.length() > 0) notasBuilder.append(" • ");
                notasBuilder.append("SV: ").append(expediente.signosVitales);
            }

            // Próxima cita
            if (expediente.proximaCita != null && !expediente.proximaCita.isEmpty()) {
                if (notasBuilder.length() > 0) notasBuilder.append(" • ");
                notasBuilder.append("Próx: ").append(expediente.proximaCita);
            }

            // Si no hay información, mostrar mensaje por defecto
            if (notasBuilder.length() == 0) {
                notasBuilder.append("Cita completada");
            }

            return notasBuilder.toString();
        }
    }
}