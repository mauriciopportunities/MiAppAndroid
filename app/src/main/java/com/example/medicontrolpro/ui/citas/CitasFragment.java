package com.example.medicontrolpro.ui.citas;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medicontrolpro.data.CitaEntity;
import com.example.medicontrolpro.databinding.FragmentCitasBinding;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CitasFragment extends Fragment {

    private FragmentCitasBinding binding;
    private CitasViewModel citasViewModel;
    private CitasAdapter citasAdapter;
    private List<CitaEntity> citasActuales = new ArrayList<>();
    private List<CitaEntity> citasFiltradas = new ArrayList<>();

    private String filtroEstado = null;
    private String filtroFecha = null;
    private String textoBusqueda = "";

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        citasViewModel = new ViewModelProvider(this).get(CitasViewModel.class);

        binding = FragmentCitasBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        final RecyclerView recyclerView = binding.recyclerCitas;
        final TextView textSinCitas = binding.textSinCitas;
        final Button btnNuevaCita = binding.btnNuevaCita;
        final TextInputEditText searchEditText = binding.searchEditText;
        final Button btnFilterEstado = binding.btnFilterEstado;
        final Button btnFilterFecha = binding.btnFilterFecha;
        final ChipGroup chipGroupFilters = binding.chipGroupFilters;

        // ✅ NUEVO: Inicializar vistas de sincronización
        final TextView txtEstadoSincronizacion = binding.txtEstadoSincronizacion;
        final Button btnSincronizar = binding.btnSincronizar;

        // Configurar RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        citasAdapter = new CitasAdapter(new ArrayList<>(), getContext());
        recyclerView.setAdapter(citasAdapter);

        // Configurar click listener para items del RecyclerView
        citasAdapter.setOnItemClickListener(new CitasAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                if (position < citasFiltradas.size()) {
                    CitaEntity cita = citasFiltradas.get(position);
                    Toast.makeText(getContext(), "Cita: " + cita.doctor, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onItemLongClick(int position) {
                Toast.makeText(getContext(), "Mantén presionado para opciones", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onEditClick(int position) {
                if (position < citasFiltradas.size()) {
                    CitaEntity cita = citasFiltradas.get(position);
                    mostrarDialogoEditarCita(cita);
                }
            }

            @Override
            public void onDeleteClick(int position) {
                if (position < citasFiltradas.size()) {
                    CitaEntity cita = citasFiltradas.get(position);
                    mostrarDialogoConfirmacionEliminacion(cita, position);
                }
            }
        });

        // ✅ NUEVO: Configurar sincronización
        configurarSincronizacion();

        // Observar cambios en las citas
        citasViewModel.getAllCitas().observe(getViewLifecycleOwner(), citas -> {
            if (citas != null && !citas.isEmpty()) {
                citasActuales = citas;
                aplicarFiltros();
            } else {
                recyclerView.setVisibility(View.GONE);
                textSinCitas.setVisibility(View.VISIBLE);
                citasActuales.clear();
                citasFiltradas.clear();
                citasAdapter.setCitas(new ArrayList<>());
            }
        });

        // Configurar búsqueda
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                textoBusqueda = s.toString().trim();
                aplicarFiltros();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Configurar filtro por estado
        btnFilterEstado.setOnClickListener(v -> mostrarDialogoFiltroEstado());

        // Configurar filtro por fecha
        btnFilterFecha.setOnClickListener(v -> mostrarDialogoFiltroFecha());

        // Configurar botón de nueva cita
        btnNuevaCita.setOnClickListener(v -> {
            mostrarDialogoNuevaCita();
        });

        return root;
    }

    // ✅ NUEVO: Método para configurar sincronización
    private void configurarSincronizacion() {
        binding.btnSincronizar.setOnClickListener(v -> {
            citasViewModel.sincronizarPendientes();
            Toast.makeText(getContext(), "Sincronizando citas pendientes...", Toast.LENGTH_SHORT).show();
        });

        // Observar estado de sincronización
        citasViewModel.getCitasPendientesSincronizacion().observe(getViewLifecycleOwner(), citasPendientes -> {
            if (citasPendientes != null && !citasPendientes.isEmpty()) {
                binding.txtEstadoSincronizacion.setText("⚠️ " + citasPendientes.size() + " citas pendientes de sincronizar");
                binding.txtEstadoSincronizacion.setVisibility(View.VISIBLE);
                binding.btnSincronizar.setVisibility(View.VISIBLE);
            } else {
                binding.txtEstadoSincronizacion.setText("✅ Todas las citas están sincronizadas");
                binding.txtEstadoSincronizacion.setVisibility(View.VISIBLE);
                binding.btnSincronizar.setVisibility(View.GONE);
            }
        });

        // Observar mensajes de sincronización
        citasViewModel.getMensajeSincronizacion().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje != null) {
                binding.txtEstadoSincronizacion.setText(mensaje);
                binding.txtEstadoSincronizacion.setVisibility(View.VISIBLE);

                // Ocultar el mensaje después de 3 segundos
                binding.txtEstadoSincronizacion.postDelayed(() -> {
                    if (binding.txtEstadoSincronizacion.getText().toString().equals(mensaje)) {
                        // Solo actualizar si no hay cambios pendientes
                        citasViewModel.getCitasPendientesSincronizacion().observe(getViewLifecycleOwner(), pendientes -> {
                            if (pendientes != null && !pendientes.isEmpty()) {
                                binding.txtEstadoSincronizacion.setText("⚠️ " + pendientes.size() + " citas pendientes de sincronizar");
                            } else {
                                binding.txtEstadoSincronizacion.setText("✅ Todas las citas están sincronizadas");
                            }
                        });
                    }
                }, 3000);
            }
        });
    }

    private void aplicarFiltros() {
        List<CitaEntity> citasFiltradasTemp = new ArrayList<>(citasActuales);

        // Aplicar filtro de búsqueda
        if (!textoBusqueda.isEmpty()) {
            List<CitaEntity> citasBusqueda = new ArrayList<>();
            for (CitaEntity cita : citasFiltradasTemp) {
                if (cita.doctor.toLowerCase().contains(textoBusqueda.toLowerCase()) ||
                        cita.especialidad.toLowerCase().contains(textoBusqueda.toLowerCase()) ||
                        cita.motivo.toLowerCase().contains(textoBusqueda.toLowerCase()) ||
                        cita.estado.toLowerCase().contains(textoBusqueda.toLowerCase())) {
                    citasBusqueda.add(cita);
                }
            }
            citasFiltradasTemp = citasBusqueda;
        }

        // Aplicar filtro de estado (puede ser múltiple)
        if (filtroEstado != null && !filtroEstado.isEmpty()) {
            List<CitaEntity> citasEstado = new ArrayList<>();
            String[] estadosFiltro = filtroEstado.split(",");

            for (CitaEntity cita : citasFiltradasTemp) {
                for (String estado : estadosFiltro) {
                    if (cita.estado.equalsIgnoreCase(estado.trim())) {
                        citasEstado.add(cita);
                        break;
                    }
                }
            }
            citasFiltradasTemp = citasEstado;
        }

        // Aplicar filtro de fecha
        if (filtroFecha != null && !filtroFecha.isEmpty()) {
            List<CitaEntity> citasFecha = new ArrayList<>();
            for (CitaEntity cita : citasFiltradasTemp) {
                if (cita.fecha.equals(filtroFecha)) {
                    citasFecha.add(cita);
                }
            }
            citasFiltradasTemp = citasFecha;
        }

        citasFiltradas = citasFiltradasTemp;
        actualizarVistaCitas();
        actualizarChipsFiltros();
    }

    private void actualizarVistaCitas() {
        if (citasFiltradas.isEmpty()) {
            binding.recyclerCitas.setVisibility(View.GONE);
            binding.textSinCitas.setVisibility(View.VISIBLE);
        } else {
            binding.recyclerCitas.setVisibility(View.VISIBLE);
            binding.textSinCitas.setVisibility(View.GONE);
            // ✅ MODIFICADO: Pasar las entidades directamente al adapter
            citasAdapter.setCitas(citasFiltradas);
        }
    }

    private void actualizarChipsFiltros() {
        binding.chipGroupFilters.removeAllViews();

        boolean tieneFiltros = false;

        if (filtroEstado != null) {
            String[] estados = filtroEstado.split(",");
            for (String estado : estados) {
                if (!estado.trim().isEmpty()) {
                    agregarChipFiltro("Estado: " + estado.trim(), () -> {
                        // Remover solo este estado específico
                        String nuevosEstados = filtroEstado.replace(estado.trim(), "")
                                .replace(",,", ",")
                                .replaceAll("^,|,$", "")
                                .trim();

                        if (nuevosEstados.isEmpty()) {
                            filtroEstado = null;
                        } else {
                            filtroEstado = nuevosEstados;
                        }
                        aplicarFiltros();
                    });
                    tieneFiltros = true;
                }
            }
        }

        if (filtroFecha != null) {
            agregarChipFiltro("Fecha: " + filtroFecha, () -> {
                filtroFecha = null;
                aplicarFiltros();
            });
            tieneFiltros = true;
        }

        binding.chipGroupFilters.setVisibility(tieneFiltros ? View.VISIBLE : View.GONE);
    }

    private void agregarChipFiltro(String texto, Runnable onCloseClick) {
        Chip chip = new Chip(requireContext());
        chip.setText(texto);
        chip.setCloseIconVisible(true);
        chip.setOnCloseIconClickListener(v -> onCloseClick.run());

        // Configuración básica del chip
        chip.setChipBackgroundColorResource(android.R.color.transparent);
        chip.setChipStrokeWidth(2f);

        binding.chipGroupFilters.addView(chip);
    }

    private void mostrarDialogoFiltroEstado() {
        String[] estados = {"Pendiente", "Confirmada", "Cancelada", "Completada"};
        boolean[] estadosSeleccionados = new boolean[estados.length];

        // Marcar el estado actual si existe
        if (filtroEstado != null) {
            String[] estadosActuales = filtroEstado.split(",");
            for (int i = 0; i < estados.length; i++) {
                for (String estadoActual : estadosActuales) {
                    if (estados[i].equalsIgnoreCase(estadoActual.trim())) {
                        estadosSeleccionados[i] = true;
                        break;
                    }
                }
            }
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Seleccionar estado para filtrar")
                .setMultiChoiceItems(estados, estadosSeleccionados, (dialog, which, isChecked) -> {
                    estadosSeleccionados[which] = isChecked;
                })
                .setPositiveButton("Aplicar", (dialog, which) -> {
                    // Obtener los estados seleccionados
                    StringBuilder estadosFiltro = new StringBuilder();
                    for (int i = 0; i < estados.length; i++) {
                        if (estadosSeleccionados[i]) {
                            if (estadosFiltro.length() > 0) {
                                estadosFiltro.append(",");
                            }
                            estadosFiltro.append(estados[i]);
                        }
                    }

                    if (estadosFiltro.length() > 0) {
                        filtroEstado = estadosFiltro.toString();
                    } else {
                        filtroEstado = null;
                    }
                    aplicarFiltros();
                })
                .setNegativeButton("Cancelar", null)
                .setNeutralButton("Limpiar todos", (dialog, which) -> {
                    filtroEstado = null;
                    aplicarFiltros();
                })
                .show();
    }

    private void mostrarDialogoFiltroFecha() {
        // Crear el diálogo programáticamente en lugar de usar XML
        TextInputEditText editFecha = new TextInputEditText(requireContext());
        editFecha.setHint("Seleccionar fecha");
        editFecha.setFocusable(false);

        // Configurar el selector de fecha
        editFecha.setOnClickListener(v -> mostrarDatePicker(editFecha));

        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(50, 30, 50, 30);
        container.addView(editFecha);

        new AlertDialog.Builder(requireContext())
                .setTitle("Seleccionar fecha para filtrar")
                .setView(container)
                .setPositiveButton("Aplicar filtro", (dialog, which) -> {
                    String fechaSeleccionada = editFecha.getText().toString().trim();
                    if (!fechaSeleccionada.isEmpty()) {
                        filtroFecha = fechaSeleccionada;
                        aplicarFiltros();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .setNeutralButton("Limpiar filtro", (dialog, which) -> {
                    filtroFecha = null;
                    aplicarFiltros();
                })
                .show();
    }

    private void mostrarDatePicker(TextInputEditText editFecha) {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String fechaFormateada = String.format(Locale.getDefault(),
                            "%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);
                    editFecha.setText(fechaFormateada);
                },
                year, month, day
        );
        datePickerDialog.show();
    }

    private void mostrarDialogoNuevaCita() {
        NuevaCitaDialogFragment dialog = new NuevaCitaDialogFragment();
        dialog.setOnCitaGuardadaListener(nuevaCita -> {
            CitaEntity citaEntity = new CitaEntity();
            citaEntity.doctor = nuevaCita.doctor;
            citaEntity.especialidad = nuevaCita.especialidad;
            citaEntity.fecha = nuevaCita.fecha;
            citaEntity.hora = nuevaCita.hora;
            citaEntity.motivo = nuevaCita.motivo;
            citaEntity.estado = nuevaCita.estado;

            citasViewModel.insert(citaEntity);
            Toast.makeText(getContext(), "Cita agregada exitosamente", Toast.LENGTH_SHORT).show();
        });
        dialog.show(getParentFragmentManager(), "NuevaCitaDialog");
    }

    private void mostrarDialogoEditarCita(CitaEntity cita) {
        NuevaCitaDialogFragment dialog = NuevaCitaDialogFragment.newInstance(cita);
        dialog.setOnCitaGuardadaListener(citaEditada -> {
            // ✅ CORREGIDO: Detectar correctamente cuando se completa la cita
            String estadoAnterior = cita.estado;
            String estadoNuevo = citaEditada.estado;

            boolean seCompleto = "Completada".equalsIgnoreCase(estadoNuevo) &&
                    !"Completada".equalsIgnoreCase(estadoAnterior);

            Log.d("CitasFragment", "🔍 Editando cita - Estado anterior: " + estadoAnterior + ", Estado nuevo: " + estadoNuevo);
            Log.d("CitasFragment", "🔍 ¿Se completó la cita? " + seCompleto);

            // Actualizar la cita existente
            cita.doctor = citaEditada.doctor;
            cita.especialidad = citaEditada.especialidad;
            cita.fecha = citaEditada.fecha;
            cita.hora = citaEditada.hora;
            cita.motivo = citaEditada.motivo;
            cita.estado = citaEditada.estado;

            citasViewModel.update(cita);

            // ✅ CORREGIDO: Crear expediente automáticamente si se completó la cita
            if (seCompleto) {
                Log.d("CitasFragment", "🔄 Creando expediente para cita completada: " + cita.id);
                citasViewModel.crearExpedienteDesdeCita(cita);
                Toast.makeText(getContext(), "Cita completada y expediente creado", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Cita actualizada exitosamente", Toast.LENGTH_SHORT).show();
            }
        });
        dialog.show(getParentFragmentManager(), "EditarCitaDialog");
    }

    private void mostrarDialogoConfirmacionEliminacion(CitaEntity cita, int position) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Confirmar eliminación")
                .setMessage("¿Estás seguro de que quieres eliminar la cita con el Dr. " + cita.doctor + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    eliminarCita(cita, position);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarCita(CitaEntity cita, int position) {
        citasViewModel.delete(cita);
        Toast.makeText(getContext(), "Cita eliminada", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}