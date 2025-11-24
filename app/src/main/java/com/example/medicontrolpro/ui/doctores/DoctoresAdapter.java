package com.example.medicontrolpro.ui.doctores;

import de.hdodenhof.circleimageview.CircleImageView;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.medicontrolpro.R;
import com.example.medicontrolpro.data.DoctorEntity;

import java.io.File;
import java.util.List;

public class DoctoresAdapter extends RecyclerView.Adapter<DoctoresAdapter.DoctorViewHolder> {

    private List<DoctorEntity> doctores; // ✅ CAMBIADO: Usar DoctorEntity directamente
    private OnItemClickListener itemClickListener;
    private Context context;

    private static final String TAG = "DoctoresAdapter";

    public interface OnItemClickListener {
        void onItemClick(int position);
        void onEditClick(int position);
        void onDeleteClick(int position);
        void onFavoritoClick(int position, boolean esFavorito);
    }

    public DoctoresAdapter(List<DoctorEntity> doctores, Context context) { // ✅ CAMBIADO: Usar DoctorEntity
        this.doctores = doctores;
        this.context = context;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    @NonNull
    @Override
    public DoctorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_doctor, parent, false);
        return new DoctorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DoctorViewHolder holder, int position) {
        DoctorEntity doctor = doctores.get(position); // ✅ CAMBIADO: Usar DoctorEntity
        holder.bind(doctor, itemClickListener, context);
    }

    @Override
    public int getItemCount() {
        return doctores != null ? doctores.size() : 0;
    }

    public void setDoctores(List<DoctorEntity> doctores) { // ✅ CAMBIADO: Usar DoctorEntity
        this.doctores = doctores;
        notifyDataSetChanged();
        Log.d(TAG, "✅ Doctores actualizados en adapter: " + doctores.size());
    }

    public DoctorEntity getDoctorAtPosition(int position) { // ✅ CAMBIADO: Usar DoctorEntity
        if (position >= 0 && position < doctores.size()) {
            return doctores.get(position);
        }
        return null;
    }

    static class DoctorViewHolder extends RecyclerView.ViewHolder {
        private TextView textNombre, textEspecialidad, textTelefono, textHorarios;
        private TextView textEstadoSincronizacion; // ✅ NUEVO: Estado de sincronización
        private ImageButton btnFavorito, btnLlamar;
        private Button btnEditar, btnEliminar;
        private CircleImageView fotoDoctor;

        public DoctorViewHolder(@NonNull View itemView) {
            super(itemView);
            textNombre = itemView.findViewById(R.id.text_nombre);
            textEspecialidad = itemView.findViewById(R.id.text_especialidad);
            textTelefono = itemView.findViewById(R.id.text_telefono);
            textHorarios = itemView.findViewById(R.id.text_horarios);
            textEstadoSincronizacion = itemView.findViewById(R.id.text_estado_sincronizacion); // ✅ NUEVO
            btnFavorito = itemView.findViewById(R.id.btn_favorito);
            btnLlamar = itemView.findViewById(R.id.btn_llamar);
            btnEditar = itemView.findViewById(R.id.btn_editar);
            btnEliminar = itemView.findViewById(R.id.btn_eliminar);
            fotoDoctor = itemView.findViewById(R.id.foto_doctor);
        }

        public void bind(DoctorEntity doctor, OnItemClickListener listener, Context context) { // ✅ CAMBIADO: Usar DoctorEntity
            textNombre.setText(doctor.nombre);
            textEspecialidad.setText(doctor.especialidad);
            textTelefono.setText(doctor.telefono.isEmpty() ? "Sin teléfono" : doctor.telefono);
            textHorarios.setText(doctor.horarios.isEmpty() ? "Horario no especificado" : doctor.horarios);

            // ✅ NUEVO: Configurar estado de sincronización
            configurarEstadoSincronizacion(doctor);

            // Ícono de favorito
            btnFavorito.setImageResource(doctor.esFavorito ?
                    R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border);

            // ✅✅✅ CARGAR FOTO DEL DOCTOR CORRECTAMENTE
            cargarFotoDoctor(doctor);

            // Eventos
            itemView.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onItemClick(getAdapterPosition());
                }
            });

            btnFavorito.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    boolean nuevoEstado = !doctor.esFavorito;
                    listener.onFavoritoClick(getAdapterPosition(), nuevoEstado);

                    // Actualizar inmediatamente la UI
                    if (nuevoEstado) {
                        btnFavorito.setImageResource(R.drawable.ic_favorite_filled);
                    } else {
                        btnFavorito.setImageResource(R.drawable.ic_favorite_border);
                    }
                }
            });

            btnLlamar.setOnClickListener(v -> {
                if (doctor.telefono != null && !doctor.telefono.isEmpty()) {
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + doctor.telefono));
                    context.startActivity(intent);
                } else {
                    Toast.makeText(context, "No hay número de teléfono disponible", Toast.LENGTH_SHORT).show();
                }
            });

            btnEditar.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onEditClick(getAdapterPosition());
                }
            });

            btnEliminar.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onDeleteClick(getAdapterPosition());
                }
            });
        }

        // ✅ NUEVO: Método para configurar estado de sincronización
        private void configurarEstadoSincronizacion(DoctorEntity doctor) {
            if (!doctor.isSincronizado() && doctor.isPendienteSincronizar()) {
                textEstadoSincronizacion.setVisibility(View.VISIBLE);
                textEstadoSincronizacion.setText("⏳");
                // Opcional: Aplicar un efecto visual sutil cuando está pendiente
                itemView.setAlpha(0.9f);
            } else {
                textEstadoSincronizacion.setVisibility(View.GONE);
                itemView.setAlpha(1.0f);
            }
        }

        // ✅✅✅ MÉTODO MEJORADO PARA CARGAR FOTOS
        private void cargarFotoDoctor(DoctorEntity doctor) {
            try {
                String fotoPath = doctor.fotoPath;

                Log.d(TAG, "🖼️ Intentando cargar foto para doctor: " + doctor.nombre);
                Log.d(TAG, "   - Foto path: " + fotoPath);

                if (fotoPath != null && !fotoPath.isEmpty()) {
                    File imgFile = new File(fotoPath);
                    if (imgFile.exists()) {
                        // Usar Glide para cargar la imagen de forma eficiente
                        Glide.with(itemView.getContext())
                                .load(imgFile)
                                .placeholder(R.drawable.ic_medico_default)
                                .error(R.drawable.ic_medico_default)
                                .circleCrop()
                                .into(fotoDoctor);
                        Log.d(TAG, "✅ Foto cargada exitosamente: " + fotoPath);
                    } else {
                        // Si el archivo no existe, usar placeholder
                        fotoDoctor.setImageResource(R.drawable.ic_medico_default);
                        Log.w(TAG, "⚠️ Archivo de foto no existe: " + fotoPath);
                    }
                } else {
                    // Si no hay foto, usar placeholder
                    fotoDoctor.setImageResource(R.drawable.ic_medico_default);
                    Log.d(TAG, "📸 Sin foto, usando placeholder");
                }
            } catch (Exception e) {
                Log.e(TAG, "❌ Error cargando foto del doctor: " + e.getMessage());
                fotoDoctor.setImageResource(R.drawable.ic_medico_default);
            }
        }
    }
}