package com.example.medicontrolpro.ui.expediente;

import android.os.Bundle;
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

import com.example.medicontrolpro.data.ExpedienteEntity;
import com.example.medicontrolpro.databinding.FragmentExpedienteBinding;

import java.util.ArrayList;
import java.util.List;

public class ExpedienteFragment extends Fragment {

    private FragmentExpedienteBinding binding;
    private ExpedienteViewModel expedienteViewModel;
    private ExpedienteAdapter expedienteAdapter;
    private List<ExpedienteEntity> expedientesActuales = new ArrayList<>();

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        expedienteViewModel = new ViewModelProvider(this).get(ExpedienteViewModel.class);

        binding = FragmentExpedienteBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        final TextView textView = binding.textExpediente;
        final RecyclerView recyclerView = binding.recyclerExpedientes;
        final TextView textSinExpedientes = binding.textSinExpedientes;

        // ✅ NUEVO: Inicializar vistas de sincronización
        final TextView txtEstadoSincronizacion = binding.txtEstadoSincronizacion;
        final View btnSincronizar = binding.btnSincronizar;

        // Configurar RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        expedienteAdapter = new ExpedienteAdapter(new ArrayList<>(), getContext()); // ✅ Ya usa ExpedienteEntity
        recyclerView.setAdapter(expedienteAdapter);

        // Configurar click listener para items del RecyclerView
        expedienteAdapter.setOnItemClickListener(new ExpedienteAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                if (position < expedientesActuales.size()) {
                    ExpedienteEntity expediente = expedientesActuales.get(position);
                    mostrarDialogoDetalleExpediente(expediente);
                }
            }

            @Override
            public void onEditClick(int position) {
                if (position < expedientesActuales.size()) {
                    ExpedienteEntity expediente = expedientesActuales.get(position);
                    mostrarDialogoEditarExpediente(expediente);
                }
            }

            @Override
            public void onDeleteClick(int position) {
                if (position < expedientesActuales.size()) {
                    ExpedienteEntity expediente = expedientesActuales.get(position);
                    mostrarDialogoConfirmacionEliminacion(expediente, position);
                }
            }
        });

        // ✅ NUEVO: Configurar sincronización
        configurarSincronizacion();

        // Observar cambios en los expedientes
        expedienteViewModel.getAllExpedientes().observe(getViewLifecycleOwner(), expedientes -> {
            if (expedientes != null && !expedientes.isEmpty()) {
                expedientesActuales = expedientes;
                recyclerView.setVisibility(View.VISIBLE);
                textSinExpedientes.setVisibility(View.GONE);
                // ✅ MODIFICADO: Pasar las entidades directamente al adapter
                expedienteAdapter.setExpedientes(expedientes);
            } else {
                recyclerView.setVisibility(View.GONE);
                textSinExpedientes.setVisibility(View.VISIBLE);
                expedientesActuales.clear();
            }
        });

        // ✅ ELIMINADO: Línea problemática que no existe en el ViewModel
        // expedienteViewModel.getText().observe(getViewLifecycleOwner(), textView::setText);

        return root;
    }

    // ✅ NUEVO: Método para configurar sincronización
    private void configurarSincronizacion() {
        binding.btnSincronizar.setOnClickListener(v -> {
            expedienteViewModel.sincronizarPendientes();
            Toast.makeText(getContext(), "Sincronizando expedientes pendientes...", Toast.LENGTH_SHORT).show();
        });

        // Observar estado de sincronización
        expedienteViewModel.getExpedientesPendientesSincronizacion().observe(getViewLifecycleOwner(), expedientesPendientes -> {
            if (expedientesPendientes != null && !expedientesPendientes.isEmpty()) {
                binding.txtEstadoSincronizacion.setText("⚠️ " + expedientesPendientes.size() + " expedientes pendientes de sincronizar");
                binding.txtEstadoSincronizacion.setVisibility(View.VISIBLE);
                binding.btnSincronizar.setVisibility(View.VISIBLE);
            } else {
                binding.txtEstadoSincronizacion.setText("✅ Todos los expedientes están sincronizados");
                binding.txtEstadoSincronizacion.setVisibility(View.VISIBLE);
                binding.btnSincronizar.setVisibility(View.GONE);
            }
        });

        // Observar mensajes de sincronización
        expedienteViewModel.getMensajeSincronizacion().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje != null) {
                binding.txtEstadoSincronizacion.setText(mensaje);
                binding.txtEstadoSincronizacion.setVisibility(View.VISIBLE);

                // Ocultar el mensaje después de 3 segundos
                binding.txtEstadoSincronizacion.postDelayed(() -> {
                    if (binding.txtEstadoSincronizacion.getText().toString().equals(mensaje)) {
                        // Solo actualizar si no hay cambios pendientes
                        expedienteViewModel.getExpedientesPendientesSincronizacion().observe(getViewLifecycleOwner(), pendientes -> {
                            if (pendientes != null && !pendientes.isEmpty()) {
                                binding.txtEstadoSincronizacion.setText("⚠️ " + pendientes.size() + " expedientes pendientes de sincronizar");
                            } else {
                                binding.txtEstadoSincronizacion.setText("✅ Todos los expedientes están sincronizados");
                            }
                        });
                    }
                }, 3000);
            }
        });
    }

    private void mostrarDialogoDetalleExpediente(ExpedienteEntity expediente) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Detalles del Expediente")
                .setMessage("Doctor: " + expediente.doctor + "\n" +
                        "Especialidad: " + expediente.especialidad + "\n" +
                        "Fecha de Cita: " + expediente.fechaCita + "\n" +
                        "Diagnóstico: " + (expediente.diagnostico.isEmpty() ? "No especificado" : expediente.diagnostico) + "\n" +
                        "Tratamiento: " + (expediente.tratamiento.isEmpty() ? "No especificado" : expediente.tratamiento) + "\n" +
                        "Medicamentos: " + (expediente.medicamentos.isEmpty() ? "No especificados" : expediente.medicamentos) + "\n" +
                        "Notas: " + expediente.notas + "\n" +
                        "Creado: " + expediente.fechaCreacion + "\n" +
                        "Modificado: " + expediente.fechaModificacion)
                .setPositiveButton("Cerrar", null)
                .show();
    }

    private void mostrarDialogoEditarExpediente(ExpedienteEntity expediente) {
        EditarExpedienteDialogFragment dialog = EditarExpedienteDialogFragment.newInstance(expediente);
        dialog.setOnExpedienteGuardadoListener(expedienteEditado -> {
            // ✅ CORREGIDO: Usar campos directos de ExpedienteEntity
            expediente.diagnostico = expedienteEditado.diagnostico;
            expediente.tratamiento = expedienteEditado.tratamiento;
            expediente.medicamentos = expedienteEditado.medicamentos;
            expediente.notas = expedienteEditado.notas;
            expediente.fechaModificacion = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());

            expedienteViewModel.update(expediente);
            Toast.makeText(getContext(), "Expediente actualizado exitosamente", Toast.LENGTH_SHORT).show();
        });
        dialog.show(getParentFragmentManager(), "EditarExpedienteDialog");
    }

    private void mostrarDialogoConfirmacionEliminacion(ExpedienteEntity expediente, int position) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Confirmar eliminación")
                .setMessage("¿Estás seguro de que quieres eliminar el expediente del Dr. " + expediente.doctor + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    eliminarExpediente(expediente, position);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarExpediente(ExpedienteEntity expediente, int position) {
        expedienteViewModel.delete(expediente);
        Toast.makeText(getContext(), "Expediente eliminado", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}