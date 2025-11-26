package com.example.medicontrolpro.ui.doctores;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.example.medicontrolpro.R;
import com.example.medicontrolpro.data.DoctorEntity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;

import java.io.File;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class DoctoresAdapter extends RecyclerView.Adapter<DoctoresAdapter.DoctorViewHolder> {

    private List<DoctorEntity> doctores;
    private OnItemClickListener itemClickListener;
    private Context context;

    public interface OnItemClickListener {
        void onItemClick(int position);
        void onEditClick(int position);
        void onDeleteClick(int position);
        void onFavoritoClick(int position);
        void onLlamarClick(int position);
        void onFotoClick(int position);
    }

    public DoctoresAdapter(List<DoctorEntity> doctores, Context context) {
        this.doctores = doctores;
        this.context = context;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    public void setDoctores(List<DoctorEntity> doctores) {
        this.doctores = doctores;
        notifyDataSetChanged();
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
        DoctorEntity doctor = doctores.get(position);
        holder.bind(doctor, itemClickListener);
    }

    @Override
    public int getItemCount() {
        return doctores != null ? doctores.size() : 0;
    }

    static class DoctorViewHolder extends RecyclerView.ViewHolder {
        private TextView textNombre, textEspecialidad, textTelefono, textHorarios;
        private CircleImageView fotoDoctor;
        private MaterialButton btnEditar, btnEliminar;
        private ImageButton btnFavorito, btnLlamar;
        private Chip chipSync;
        private Context context;

        public DoctorViewHolder(@NonNull View itemView) {
            super(itemView);
            context = itemView.getContext();

            textNombre = itemView.findViewById(R.id.text_nombre);
            textEspecialidad = itemView.findViewById(R.id.text_especialidad);
            textTelefono = itemView.findViewById(R.id.text_telefono);
            textHorarios = itemView.findViewById(R.id.text_horarios);

            btnEditar = itemView.findViewById(R.id.btn_editar);
            btnEliminar = itemView.findViewById(R.id.btn_eliminar);
            btnFavorito = itemView.findViewById(R.id.btn_favorito);
            btnLlamar = itemView.findViewById(R.id.btn_llamar);
            chipSync = itemView.findViewById(R.id.chip_sync);
            fotoDoctor = itemView.findViewById(R.id.foto_doctor);
        }

        public void bind(DoctorEntity doctor, OnItemClickListener listener) {
            // Configurar textos
            textNombre.setText(doctor.nombre != null ? doctor.nombre : "No especificado");
            textEspecialidad.setText(doctor.especialidad != null ? doctor.especialidad : "No especificada");
            textTelefono.setText(doctor.telefono != null ? doctor.telefono : "No especificado");

            if (textHorarios != null) {
                textHorarios.setText(doctor.horarios != null ? doctor.horarios : "Horarios no especificados");
            }

            // ✅ CONFIGURAR FOTO DEL DOCTOR
            configurarFotoDoctor(doctor);

            // Configurar estado del botón favorito
            if (btnFavorito != null) {
                if (doctor.esFavorito) {
                    btnFavorito.setImageResource(R.drawable.ic_favorite_filled);
                    btnFavorito.setContentDescription("Quitar de favoritos");
                } else {
                    btnFavorito.setImageResource(R.drawable.ic_favorite_border);
                    btnFavorito.setContentDescription("Agregar a favoritos");
                }
            }

            // Configurar sincronización
            if (chipSync != null) {
                if (doctor.isSincronizado()) {
                    chipSync.setVisibility(View.VISIBLE);
                    chipSync.setText("Sync");
                } else {
                    chipSync.setVisibility(View.GONE);
                }
            }

            // Listeners
            itemView.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onItemClick(getAdapterPosition());
                }
            });

            if (btnEditar != null) {
                btnEditar.setOnClickListener(v -> {
                    if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                        listener.onEditClick(getAdapterPosition());
                    }
                });
            }

            if (btnEliminar != null) {
                btnEliminar.setOnClickListener(v -> {
                    if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                        listener.onDeleteClick(getAdapterPosition());
                    }
                });
            }

            if (btnFavorito != null) {
                btnFavorito.setOnClickListener(v -> {
                    if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                        listener.onFavoritoClick(getAdapterPosition());
                    }
                });
            }

            if (btnLlamar != null) {
                btnLlamar.setOnClickListener(v -> {
                    if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                        listener.onLlamarClick(getAdapterPosition());
                    }
                });
            }

            // ✅ LISTENER PARA CLICK EN LA FOTO
            if (fotoDoctor != null) {
                fotoDoctor.setOnClickListener(v -> {
                    if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                        listener.onFotoClick(getAdapterPosition());
                    }
                });
            }
        }

        // ✅ MÉTODO MEJORADO PARA CONFIGURAR FOTO CON GLIDE
        private void configurarFotoDoctor(DoctorEntity doctor) {
            if (fotoDoctor != null) {
                try {
                    // Limpiar imagen anterior
                    fotoDoctor.setImageResource(R.drawable.ic_medico_default);

                    // Si hay una foto local, cargarla
                    if (doctor.fotoPath != null && !doctor.fotoPath.isEmpty()) {

                        // Verificar si es un URI de galería o una ruta de archivo
                        if (doctor.fotoPath.startsWith("content://")) {
                            // Es un URI de galería
                            Glide.with(context)
                                    .load(Uri.parse(doctor.fotoPath))
                                    .transform(new CircleCrop())
                                    .placeholder(R.drawable.ic_medico_default)
                                    .error(R.drawable.ic_medico_default)
                                    .into(fotoDoctor);
                        } else {
                            // Es una ruta de archivo local
                            File fotoFile = new File(doctor.fotoPath);
                            if (fotoFile.exists()) {
                                Glide.with(context)
                                        .load(fotoFile)
                                        .transform(new CircleCrop())
                                        .placeholder(R.drawable.ic_medico_default)
                                        .error(R.drawable.ic_medico_default)
                                        .into(fotoDoctor);
                            } else {
                                // Si el archivo no existe, usar imagen por defecto
                                fotoDoctor.setImageResource(R.drawable.ic_medico_default);
                            }
                        }
                    } else {
                        // No hay foto, usar imagen por defecto
                        fotoDoctor.setImageResource(R.drawable.ic_medico_default);
                    }
                } catch (Exception e) {
                    android.util.Log.e("DoctoresAdapter", "Error cargando foto: " + e.getMessage());
                    // En caso de error, usar imagen por defecto
                    fotoDoctor.setImageResource(R.drawable.ic_medico_default);
                }
            }
        }
    }
}