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

    private static final String TAG = "CitasFragment";

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        Log.d(TAG, "🎯 onCreateView - Inicializando CitasFragment...");

        // ✅✅✅ CORRECCIÓN CRÍTICA: Usar el mismo patrón que PerfilFragment
        // PerfilFragment usa: new ViewModelProvider(requireActivity()).get(AuthViewModel.class)
        citasViewModel = new ViewModelProvider(this).get(CitasViewModel.class);

        binding = FragmentCitasBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        inicializarVistas();
        configurarRecyclerView();
        configurarListeners();
        configurarObservadores();

        Log.d(TAG, "✅ CitasFragment inicializado correctamente");

        return root;
    }

    private void inicializarVistas() {
        try {
            Log.d(TAG, "🔧 Inicializando vistas...");

            // Verificar que las vistas críticas existen
            if (binding.recyclerCitas == null) {
                throw new RuntimeException("recyclerCitas es NULL - Verifica tu XML");
            }
            if (binding.textSinCitas == null) {
                throw new RuntimeException("textSinCitas es NULL - Verifica tu XML");
            }
            if (binding.btnNuevaCita == null) {
                throw new RuntimeException("btnNuevaCita es NULL - Verifica tu XML");
            }

            Log.d(TAG, "✅ Vistas inicializadas correctamente");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error inicializando vistas: " + e.getMessage());
            Toast.makeText(getContext(), "Error al cargar interfaz: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void configurarRecyclerView() {
        try {
            Log.d(TAG, "🔄 Configurando RecyclerView...");

            // ✅ CONFIGURACIÓN BÁSICA DEL RECYCLERVIEW
            binding.recyclerCitas.setLayoutManager(new LinearLayoutManager(getContext()));
            binding.recyclerCitas.setHasFixedSize(true);

            // ✅ INICIALIZAR ADAPTER CON LISTA VACÍA
            citasAdapter = new CitasAdapter(new ArrayList<>(), getContext());
            binding.recyclerCitas.setAdapter(citasAdapter);

            // ✅ CONFIGURAR LISTENERS (igual que antes)
            citasAdapter.setOnItemClickListener(new CitasAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(int position) {
                    if (position >= 0 && position < citasFiltradas.size()) {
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
                    if (position >= 0 && position < citasFiltradas.size()) {
                        CitaEntity cita = citasFiltradas.get(position);
                        mostrarDialogoEditarCita(cita);
                    }
                }

                @Override
                public void onDeleteClick(int position) {
                    if (position >= 0 && position < citasFiltradas.size()) {
                        CitaEntity cita = citasFiltradas.get(position);
                        mostrarDialogoConfirmacionEliminacion(cita, position);
                    }
                }
            });

            Log.d(TAG, "✅ RecyclerView configurado correctamente");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error configurando RecyclerView: " + e.getMessage());
            Toast.makeText(getContext(), "Error al configurar lista: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void configurarListeners() {
        try {
            // Configurar búsqueda
            if (binding.searchEditText != null) {
                binding.searchEditText.addTextChangedListener(new TextWatcher() {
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
            }

            // Configurar filtros
            if (binding.btnFilterEstado != null) {
                binding.btnFilterEstado.setOnClickListener(v -> mostrarDialogoFiltroEstado());
            }

            if (binding.btnFilterFecha != null) {
                binding.btnFilterFecha.setOnClickListener(v -> mostrarDialogoFiltroFecha());
            }

            // Configurar botón de nueva cita
            if (binding.btnNuevaCita != null) {
                binding.btnNuevaCita.setOnClickListener(v -> mostrarDialogoNuevaCita());
            }

            // Configurar sincronización
            configurarSincronizacion();

            Log.d(TAG, "✅ Listeners configurados correctamente");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error configurando listeners: " + e.getMessage());
        }
    }

    private void configurarObservadores() {
        try {
            Log.d(TAG, "👀 Configurando observadores...");

            // ✅ OBSERVADOR PRINCIPAL DE CITAS
            citasViewModel.getAllCitas().observe(getViewLifecycleOwner(), citas -> {
                Log.d(TAG, "📊 Observador de citas activado - Citas recibidas: " + (citas != null ? citas.size() : 0));

                if (citas != null) {
                    citasActuales = citas;
                    Log.d(TAG, "🔄 Aplicando filtros a " + citasActuales.size() + " citas");
                    aplicarFiltros();
                } else {
                    Log.w(TAG, "⚠️ Lista de citas es NULL");
                    mostrarEstadoVacio();
                }
            });

            Log.d(TAG, "✅ Observadores configurados correctamente");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error configurando observadores: " + e.getMessage());
            Toast.makeText(getContext(), "Error al cargar datos", Toast.LENGTH_SHORT).show();
        }
    }

    private void configurarSincronizacion() {
        try {
            if (binding.btnSincronizar != null) {
                binding.btnSincronizar.setOnClickListener(v -> {
                    citasViewModel.sincronizarPendientes();
                    Toast.makeText(getContext(), "Sincronizando citas pendientes...", Toast.LENGTH_SHORT).show();
                });
            }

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

            Log.d(TAG, "✅ Sincronización configurada correctamente");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error configurando sincronización: " + e.getMessage());
        }
    }

    private void aplicarFiltros() {
        try {
            Log.d(TAG, "🔍 Aplicando filtros - Citas actuales: " + citasActuales.size());

            List<CitaEntity> citasFiltradasTemp = new ArrayList<>(citasActuales);

            // Aplicar filtro de búsqueda
            if (!textoBusqueda.isEmpty()) {
                List<CitaEntity> citasBusqueda = new ArrayList<>();
                for (CitaEntity cita : citasFiltradasTemp) {
                    if ((cita.doctor != null && cita.doctor.toLowerCase().contains(textoBusqueda.toLowerCase())) ||
                            (cita.especialidad != null && cita.especialidad.toLowerCase().contains(textoBusqueda.toLowerCase())) ||
                            (cita.motivo != null && cita.motivo.toLowerCase().contains(textoBusqueda.toLowerCase())) ||
                            (cita.estado != null && cita.estado.toLowerCase().contains(textoBusqueda.toLowerCase()))) {
                        citasBusqueda.add(cita);
                    }
                }
                citasFiltradasTemp = citasBusqueda;
                Log.d(TAG, "🔍 Después de búsqueda: " + citasFiltradasTemp.size() + " citas");
            }

            // Aplicar filtro de estado
            if (filtroEstado != null && !filtroEstado.isEmpty()) {
                List<CitaEntity> citasEstado = new ArrayList<>();
                String[] estadosFiltro = filtroEstado.split(",");

                for (CitaEntity cita : citasFiltradasTemp) {
                    for (String estado : estadosFiltro) {
                        if (cita.estado != null && cita.estado.equalsIgnoreCase(estado.trim())) {
                            citasEstado.add(cita);
                            break;
                        }
                    }
                }
                citasFiltradasTemp = citasEstado;
                Log.d(TAG, "🔍 Después de filtro estado: " + citasFiltradasTemp.size() + " citas");
            }

            // Aplicar filtro de fecha
            if (filtroFecha != null && !filtroFecha.isEmpty()) {
                List<CitaEntity> citasFecha = new ArrayList<>();
                for (CitaEntity cita : citasFiltradasTemp) {
                    if (cita.fecha != null && cita.fecha.equals(filtroFecha)) {
                        citasFecha.add(cita);
                    }
                }
                citasFiltradasTemp = citasFecha;
                Log.d(TAG, "🔍 Después de filtro fecha: " + citasFiltradasTemp.size() + " citas");
            }

            citasFiltradas = citasFiltradasTemp;
            actualizarVistaCitas();
            actualizarChipsFiltros();

        } catch (Exception e) {
            Log.e(TAG, "❌ Error aplicando filtros: " + e.getMessage());
        }
    }

    private void actualizarVistaCitas() {
        try {
            if (citasFiltradas.isEmpty()) {
                Log.d(TAG, "📭 No hay citas filtradas, mostrando estado vacío");
                binding.recyclerCitas.setVisibility(View.GONE);
                binding.textSinCitas.setVisibility(View.VISIBLE);
            } else {
                Log.d(TAG, "📋 Mostrando " + citasFiltradas.size() + " citas filtradas");
                binding.recyclerCitas.setVisibility(View.VISIBLE);
                binding.textSinCitas.setVisibility(View.GONE);
                citasAdapter.setCitas(citasFiltradas);
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error actualizando vista: " + e.getMessage());
        }
    }

    private void mostrarEstadoVacio() {
        binding.recyclerCitas.setVisibility(View.GONE);
        binding.textSinCitas.setVisibility(View.VISIBLE);
        citasActuales.clear();
        citasFiltradas.clear();
        citasAdapter.setCitas(new ArrayList<>());
    }

    // Los demás métodos permanecen igual...
    private void actualizarChipsFiltros() {
        binding.chipGroupFilters.removeAllViews();

        boolean tieneFiltros = false;

        if (filtroEstado != null) {
            String[] estados = filtroEstado.split(",");
            for (String estado : estados) {
                if (!estado.trim().isEmpty()) {
                    agregarChipFiltro("Estado: " + estado.trim(), () -> {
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
        chip.setChipBackgroundColorResource(android.R.color.transparent);
        chip.setChipStrokeWidth(2f);
        binding.chipGroupFilters.addView(chip);
    }

    private void mostrarDialogoFiltroEstado() {
        String[] estados = {"Pendiente", "Confirmada", "Cancelada", "Completada"};
        boolean[] estadosSeleccionados = new boolean[estados.length];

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
        TextInputEditText editFecha = new TextInputEditText(requireContext());
        editFecha.setHint("Seleccionar fecha");
        editFecha.setFocusable(false);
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
        try {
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
        } catch (Exception e) {
            Log.e(TAG, "❌ Error mostrando diálogo nueva cita: " + e.getMessage());
            Toast.makeText(getContext(), "Error al crear cita", Toast.LENGTH_SHORT).show();
        }
    }

    private void mostrarDialogoEditarCita(CitaEntity cita) {
        try {
            NuevaCitaDialogFragment dialog = NuevaCitaDialogFragment.newInstance(cita);
            dialog.setOnCitaGuardadaListener(citaEditada -> {
                String estadoAnterior = cita.estado;
                String estadoNuevo = citaEditada.estado;

                boolean seCompleto = "Completada".equalsIgnoreCase(estadoNuevo) &&
                        !"Completada".equalsIgnoreCase(estadoAnterior);

                Log.d(TAG, "🔍 Editando cita - Estado anterior: " + estadoAnterior + ", Estado nuevo: " + estadoNuevo);
                Log.d(TAG, "🔍 ¿Se completó la cita? " + seCompleto);

                cita.doctor = citaEditada.doctor;
                cita.especialidad = citaEditada.especialidad;
                cita.fecha = citaEditada.fecha;
                cita.hora = citaEditada.hora;
                cita.motivo = citaEditada.motivo;
                cita.estado = citaEditada.estado;

                citasViewModel.update(cita);

                if (seCompleto) {
                    Log.d(TAG, "🔄 Creando expediente para cita completada: " + cita.id);
                    citasViewModel.crearExpedienteDesdeCita(cita);
                    Toast.makeText(getContext(), "Cita completada y expediente creado", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Cita actualizada exitosamente", Toast.LENGTH_SHORT).show();
                }
            });
            dialog.show(getParentFragmentManager(), "EditarCitaDialog");
        } catch (Exception e) {
            Log.e(TAG, "❌ Error mostrando diálogo editar cita: " + e.getMessage());
            Toast.makeText(getContext(), "Error al editar cita", Toast.LENGTH_SHORT).show();
        }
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
        try {
            citasViewModel.delete(cita);
            Toast.makeText(getContext(), "Cita eliminada", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error eliminando cita: " + e.getMessage());
            Toast.makeText(getContext(), "Error al eliminar cita", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "🔍 onResume - Fragment visible");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        Log.d(TAG, "🗑️ onDestroyView - Limpiando recursos");
    }
}