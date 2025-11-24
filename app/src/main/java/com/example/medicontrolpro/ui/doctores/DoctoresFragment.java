package com.example.medicontrolpro.ui.doctores;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medicontrolpro.data.DoctorEntity;
import com.example.medicontrolpro.databinding.FragmentDoctoresBinding;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class DoctoresFragment extends Fragment {

    private FragmentDoctoresBinding binding;
    private DoctoresViewModel doctoresViewModel;
    private DoctoresAdapter doctoresAdapter;

    private static final String TAG = "DoctoresFragment";

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        doctoresViewModel = new ViewModelProvider(requireActivity()).get(DoctoresViewModel.class);

        binding = FragmentDoctoresBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        final RecyclerView recyclerView = binding.recyclerDoctores;
        final TextView textSinDoctores = binding.textSinDoctores;
        final TextInputEditText searchEditText = binding.searchEditText;

        // ✅ NUEVO: Inicializar vistas de sincronización
        final TextView txtEstadoSincronizacion = binding.txtEstadoSincronizacion;
        final View btnSincronizar = binding.btnSincronizar;

        // Configurar RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        doctoresAdapter = new DoctoresAdapter(new ArrayList<>(), getContext()); // ✅ Ya usa DoctorEntity
        recyclerView.setAdapter(doctoresAdapter);

        // Configurar click listener para items del RecyclerView
        doctoresAdapter.setOnItemClickListener(new DoctoresAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                DoctorEntity doctor = doctoresAdapter.getDoctorAtPosition(position); // ✅ CAMBIADO: DoctorEntity
                if (doctor != null) {
                    mostrarDialogoDetalleDoctor(doctor);
                }
            }

            @Override
            public void onEditClick(int position) {
                DoctorEntity doctor = doctoresAdapter.getDoctorAtPosition(position); // ✅ CAMBIADO: DoctorEntity
                if (doctor != null) {
                    mostrarDialogoEditarDoctor(doctor);
                }
            }

            @Override
            public void onDeleteClick(int position) {
                DoctorEntity doctor = doctoresAdapter.getDoctorAtPosition(position); // ✅ CAMBIADO: DoctorEntity
                if (doctor != null) {
                    mostrarDialogoConfirmacionEliminacion(doctor);
                }
            }

            @Override
            public void onFavoritoClick(int position, boolean esFavorito) {
                DoctorEntity doctor = doctoresAdapter.getDoctorAtPosition(position); // ✅ CAMBIADO: DoctorEntity
                if (doctor != null) {
                    // Actualizar el favorito en la base de datos
                    doctoresViewModel.updateFavorito(doctor.id, esFavorito);
                    String mensaje = esFavorito ? "Agregado a favoritos" : "Removido de favoritos";
                    Toast.makeText(getContext(), mensaje, Toast.LENGTH_SHORT).show();
                }
            }
        });

        // ✅ NUEVO: Configurar sincronización
        configurarSincronizacion();

        // Configurar búsqueda
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    // Mostrar todos los doctores
                    doctoresViewModel.getAllDoctores().observe(getViewLifecycleOwner(), doctores -> {
                        if (doctores != null) {
                            if (doctores.isEmpty()) {
                                recyclerView.setVisibility(View.GONE);
                                textSinDoctores.setVisibility(View.VISIBLE);
                            } else {
                                recyclerView.setVisibility(View.VISIBLE);
                                textSinDoctores.setVisibility(View.GONE);
                            }
                            // ✅ MODIFICADO: Pasar las entidades directamente
                            doctoresAdapter.setDoctores(doctores);
                        }
                    });
                } else {
                    // Buscar doctores
                    doctoresViewModel.searchDoctores(query).observe(getViewLifecycleOwner(), doctores -> {
                        if (doctores != null) {
                            if (doctores.isEmpty()) {
                                recyclerView.setVisibility(View.GONE);
                                textSinDoctores.setVisibility(View.VISIBLE);
                            } else {
                                recyclerView.setVisibility(View.VISIBLE);
                                textSinDoctores.setVisibility(View.GONE);
                            }
                            // ✅ MODIFICADO: Pasar las entidades directamente
                            doctoresAdapter.setDoctores(doctores);
                        }
                    });
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Observar cambios en los doctores
        doctoresViewModel.getAllDoctores().observe(getViewLifecycleOwner(), doctores -> {
            if (doctores != null && !doctores.isEmpty()) {
                recyclerView.setVisibility(View.VISIBLE);
                textSinDoctores.setVisibility(View.GONE);
                // ✅ MODIFICADO: Pasar las entidades directamente
                doctoresAdapter.setDoctores(doctores);
            } else {
                recyclerView.setVisibility(View.GONE);
                textSinDoctores.setVisibility(View.VISIBLE);
                doctoresAdapter.setDoctores(new ArrayList<>());
            }
        });

        // Configurar botón de nuevo doctor
        binding.btnNuevoDoctor.setOnClickListener(v -> {
            mostrarDialogoNuevoDoctor();
        });

        return root;
    }

    // ✅ NUEVO: Método para configurar sincronización
    private void configurarSincronizacion() {
        binding.btnSincronizar.setOnClickListener(v -> {
            doctoresViewModel.sincronizarPendientes();
            Toast.makeText(getContext(), "Sincronizando doctores pendientes...", Toast.LENGTH_SHORT).show();
        });

        // Observar estado de sincronización
        doctoresViewModel.getDoctoresPendientesSincronizacion().observe(getViewLifecycleOwner(), doctoresPendientes -> {
            if (doctoresPendientes != null && !doctoresPendientes.isEmpty()) {
                binding.txtEstadoSincronizacion.setText("⚠️ " + doctoresPendientes.size() + " doctores pendientes de sincronizar");
                binding.txtEstadoSincronizacion.setVisibility(View.VISIBLE);
                binding.btnSincronizar.setVisibility(View.VISIBLE);
            } else {
                binding.txtEstadoSincronizacion.setText("✅ Todos los doctores están sincronizados");
                binding.txtEstadoSincronizacion.setVisibility(View.VISIBLE);
                binding.btnSincronizar.setVisibility(View.GONE);
            }
        });

        // Observar mensajes de sincronización
        doctoresViewModel.getMensajeSincronizacion().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje != null) {
                binding.txtEstadoSincronizacion.setText(mensaje);
                binding.txtEstadoSincronizacion.setVisibility(View.VISIBLE);

                // Ocultar el mensaje después de 3 segundos
                binding.txtEstadoSincronizacion.postDelayed(() -> {
                    if (binding.txtEstadoSincronizacion.getText().toString().equals(mensaje)) {
                        // Solo actualizar si no hay cambios pendientes
                        doctoresViewModel.getDoctoresPendientesSincronizacion().observe(getViewLifecycleOwner(), pendientes -> {
                            if (pendientes != null && !pendientes.isEmpty()) {
                                binding.txtEstadoSincronizacion.setText("⚠️ " + pendientes.size() + " doctores pendientes de sincronizar");
                            } else {
                                binding.txtEstadoSincronizacion.setText("✅ Todos los doctores están sincronizados");
                            }
                        });
                    }
                }, 3000);
            }
        });
    }

    // ✅ MODIFICADO: Ahora recibe DoctorEntity directamente
    private void mostrarDialogoDetalleDoctor(DoctorEntity doctor) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Detalles del Doctor")
                .setMessage("Nombre: " + doctor.nombre + "\n" +
                        "Especialidad: " + doctor.especialidad + "\n" +
                        "Teléfono: " + (doctor.telefono.isEmpty() ? "No especificado" : doctor.telefono) + "\n" +
                        "Email: " + (doctor.email.isEmpty() ? "No especificado" : doctor.email) + "\n" +
                        "Dirección: " + (doctor.direccion.isEmpty() ? "No especificada" : doctor.direccion) + "\n" +
                        "Horarios: " + (doctor.horarios.isEmpty() ? "No especificados" : doctor.horarios) + "\n" +
                        "Notas: " + (doctor.notasPaciente.isEmpty() ? "Sin notas" : doctor.notasPaciente))
                .setPositiveButton("Cerrar", null)
                .setNeutralButton("Llamar", (dialog, which) -> {
                    if (doctor.telefono != null && !doctor.telefono.isEmpty()) {
                        Intent intent = new Intent(Intent.ACTION_DIAL);
                        intent.setData(Uri.parse("tel:" + doctor.telefono));
                        startActivity(intent);
                    } else {
                        Toast.makeText(getContext(), "No hay número de teléfono", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void mostrarDialogoNuevoDoctor() {
        DoctorDialogFragment dialog = new DoctorDialogFragment();
        dialog.setOnDoctorGuardadaListener(nuevoDoctor -> {
            // ✅ CORREGIDO: Ya recibimos DoctorEntity directamente
            doctoresViewModel.insert(nuevoDoctor);
            Log.d(TAG, "✅✅✅ NUEVO DOCTOR GUARDADO:");
            Log.d(TAG, "   - Nombre: " + nuevoDoctor.nombre);
            Log.d(TAG, "   - Foto: " + nuevoDoctor.fotoPath);
            Log.d(TAG, "   - Notas: " + nuevoDoctor.notasPaciente);

            Toast.makeText(getContext(), "Doctor agregado exitosamente", Toast.LENGTH_SHORT).show();
        });
        dialog.show(getParentFragmentManager(), "NuevoDoctorDialog");
    }

    // ✅ MODIFICADO: Ahora recibe DoctorEntity directamente
    private void mostrarDialogoEditarDoctor(DoctorEntity doctor) {
        // Ya tenemos la entidad directamente, no necesitamos convertir
        DoctorDialogFragment dialog = DoctorDialogFragment.newInstance(doctor);
        dialog.setOnDoctorGuardadaListener(doctorEditado -> {
            // ✅ CORREGIDO: Actualizar la entidad existente directamente
            doctor.nombre = doctorEditado.nombre;
            doctor.especialidad = doctorEditado.especialidad;
            doctor.telefono = doctorEditado.telefono;
            doctor.email = doctorEditado.email;
            doctor.direccion = doctorEditado.direccion;
            doctor.horarios = doctorEditado.horarios;
            doctor.notasPaciente = doctorEditado.notasPaciente;
            doctor.fotoPath = doctorEditado.fotoPath; // ✅ ACTUALIZAR FOTO PATH CORRECTAMENTE

            doctoresViewModel.update(doctor);
            Log.d(TAG, "✅✅✅ DOCTOR ACTUALIZADO:");
            Log.d(TAG, "   - Nombre: " + doctor.nombre);
            Log.d(TAG, "   - Foto: " + doctor.fotoPath);
            Log.d(TAG, "   - Notas: " + doctor.notasPaciente);

            Toast.makeText(getContext(), "Doctor actualizado exitosamente", Toast.LENGTH_SHORT).show();
        });
        dialog.show(getParentFragmentManager(), "EditarDoctorDialog");
    }

    // ✅ MODIFICADO: Ahora recibe DoctorEntity directamente
    private void mostrarDialogoConfirmacionEliminacion(DoctorEntity doctor) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Confirmar eliminación")
                .setMessage("¿Estás seguro de que quieres eliminar al Dr. " + doctor.nombre + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    // Ya tenemos la entidad directamente
                    doctoresViewModel.delete(doctor);
                    Toast.makeText(getContext(), "Doctor eliminado", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}