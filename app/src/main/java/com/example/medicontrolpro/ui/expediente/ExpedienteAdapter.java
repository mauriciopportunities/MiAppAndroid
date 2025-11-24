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

import java.util.List;

public class ExpedienteAdapter extends RecyclerView.Adapter<ExpedienteAdapter.ExpedienteViewHolder> {

    private List<ExpedienteEntity> expedientes; // ✅ CAMBIADO: Usar ExpedienteEntity directamente
    private OnItemClickListener itemClickListener;
    private Context context;

    public interface OnItemClickListener {
        void onItemClick(int position);
        void onEditClick(int position);
        void onDeleteClick(int position);
    }

    public ExpedienteAdapter(List<ExpedienteEntity> expedientes, Context context) { // ✅ CAMBIADO: Usar ExpedienteEntity
        this.expedientes = expedientes;
        this.context = context;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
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
        ExpedienteEntity expediente = expedientes.get(position); // ✅ CAMBIADO: Usar ExpedienteEntity
        holder.bind(expediente, itemClickListener);
    }

    @Override
    public int getItemCount() {
        return expedientes != null ? expedientes.size() : 0;
    }

    public void setExpedientes(List<ExpedienteEntity> expedientes) { // ✅ CAMBIADO: Usar ExpedienteEntity
        this.expedientes = expedientes;
        notifyDataSetChanged();
    }

    public ExpedienteEntity getExpedienteAtPosition(int position) { // ✅ CAMBIADO: Usar ExpedienteEntity
        if (position >= 0 && position < expedientes.size()) {
            return expedientes.get(position);
        }
        return null;
    }

    public void removeExpediente(int position) {
        if (position >= 0 && position < expedientes.size()) {
            expedientes.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, expedientes.size());
        }
    }

    public void updateExpediente(int position, ExpedienteEntity expedienteActualizado) { // ✅ CAMBIADO: Usar ExpedienteEntity
        if (position >= 0 && position < expedientes.size()) {
            expedientes.set(position, expedienteActualizado);
            notifyItemChanged(position);
        }
    }

    public void addExpediente(ExpedienteEntity nuevoExpediente) { // ✅ CAMBIADO: Usar ExpedienteEntity
        expedientes.add(nuevoExpediente);
        notifyItemInserted(expedientes.size() - 1);
    }

    static class ExpedienteViewHolder extends RecyclerView.ViewHolder {
        private TextView textDoctor, textEspecialidad, textFechaCita, textDiagnostico, textTratamiento;
        private TextView textMedicamentos, textNotas, textFechaCreacion;
        private TextView textEstadoSincronizacion; // ✅ NUEVO: Estado de sincronización
        private ImageButton btnEdit, btnDelete;

        public ExpedienteViewHolder(@NonNull View itemView) {
            super(itemView);
            textDoctor = itemView.findViewById(R.id.text_doctor);
            textEspecialidad = itemView.findViewById(R.id.text_especialidad);
            textFechaCita = itemView.findViewById(R.id.text_fecha_cita);
            textDiagnostico = itemView.findViewById(R.id.text_diagnostico);
            textTratamiento = itemView.findViewById(R.id.text_tratamiento);
            textMedicamentos = itemView.findViewById(R.id.text_medicamentos);
            textNotas = itemView.findViewById(R.id.text_notas);
            textFechaCreacion = itemView.findViewById(R.id.text_fecha_creacion);
            textEstadoSincronizacion = itemView.findViewById(R.id.text_estado_sincronizacion); // ✅ NUEVO
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }

        public void bind(ExpedienteEntity expediente, OnItemClickListener listener) { // ✅ CAMBIADO: Usar ExpedienteEntity
            textDoctor.setText("Dr. " + expediente.doctor);
            textEspecialidad.setText(expediente.especialidad);
            textFechaCita.setText("Cita: " + expediente.fechaCita);
            textDiagnostico.setText("Diagnóstico: " + (expediente.diagnostico.isEmpty() ? "No especificado" : expediente.diagnostico));
            textTratamiento.setText("Tratamiento: " + (expediente.tratamiento.isEmpty() ? "No especificado" : expediente.tratamiento));
            textMedicamentos.setText("Medicamentos: " + (expediente.medicamentos.isEmpty() ? "No especificados" : expediente.medicamentos));
            textNotas.setText("Notas: " + expediente.notas);
            textFechaCreacion.setText("Creado: " + expediente.fechaCreacion);

            // ✅ NUEVO: Configurar estado de sincronización
            configurarEstadoSincronizacion(expediente);

            // Configurar click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onItemClick(getAdapterPosition());
                }
            });

            // Configurar botones de acción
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

        // ✅ NUEVO: Método para configurar estado de sincronización
        private void configurarEstadoSincronizacion(ExpedienteEntity expediente) {
            if (!expediente.isSincronizado() && expediente.isPendienteSincronizar()) {
                textEstadoSincronizacion.setVisibility(View.VISIBLE);
                textEstadoSincronizacion.setText("⏳ Pendiente");
                // Opcional: Aplicar un efecto visual sutil cuando está pendiente
                itemView.setAlpha(0.9f);
            } else {
                textEstadoSincronizacion.setVisibility(View.GONE);
                itemView.setAlpha(1.0f);
            }
        }
    }
}