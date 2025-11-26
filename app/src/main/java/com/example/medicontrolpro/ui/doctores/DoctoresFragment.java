package com.example.medicontrolpro.ui.doctores;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.example.medicontrolpro.data.DoctorEntity;
import com.example.medicontrolpro.databinding.FragmentDoctoresBinding;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class DoctoresFragment extends Fragment {

    private FragmentDoctoresBinding binding;
    private DoctoresViewModel doctoresViewModel;
    private DoctoresAdapter doctoresAdapter;
    private List<DoctorEntity> doctoresActuales = new ArrayList<>();
    private List<DoctorEntity> doctoresFiltrados = new ArrayList<>();
    private String textoBusqueda = "";

    // Variables para manejo de fotos
    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_PICK_IMAGE = 2;
    private static final int REQUEST_IMAGE_CAPTURE_FORM = 3;
    private static final int REQUEST_PICK_IMAGE_FORM = 4;

    private String currentPhotoPath;
    private String currentFormPhotoPath;
    private DoctorEntity currentDoctorForPhoto;
    private int currentDoctorPosition = -1;

    private static final String TAG = "DoctoresFragment";

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate - Inicializando ViewModel...");

        try {
            doctoresViewModel = new ViewModelProvider(this).get(DoctoresViewModel.class);
            Log.d(TAG, "✅ ViewModel inicializado en onCreate");
        } catch (Exception e) {
            Log.e(TAG, "❌ Error crítico al crear ViewModel: " + e.getMessage(), e);
        }
    }

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        Log.d(TAG, "🎯 onCreateView - Inicializando UI...");

        try {
            binding = FragmentDoctoresBinding.inflate(inflater, container, false);
            View root = binding.getRoot();

            if (doctoresViewModel == null) {
                Log.e(TAG, "❌ ViewModel es NULL, recreando...");
                doctoresViewModel = new ViewModelProvider(this).get(DoctoresViewModel.class);
            }

            inicializarVistas();
            configurarRecyclerView();
            configurarListeners();
            configurarObservadores();

            Log.d(TAG, "✅ DoctoresFragment inicializado correctamente");
            return root;

        } catch (Exception e) {
            Log.e(TAG, "❌ ERROR en onCreateView: " + e.getMessage(), e);
            Toast.makeText(getContext(), "Error al cargar módulo de doctores", Toast.LENGTH_LONG).show();
            throw new RuntimeException("Error fatal en DoctoresFragment", e);
        }
    }

    private void inicializarVistas() {
        try {
            Log.d(TAG, "🔧 Inicializando vistas...");

            if (binding.recyclerDoctores == null) {
                throw new RuntimeException("recyclerDoctores es NULL");
            }
            if (binding.textSinDoctores == null) {
                throw new RuntimeException("textSinDoctores es NULL");
            }

            if (binding.btnEmptyAction != null) {
                binding.btnEmptyAction.setOnClickListener(v -> mostrarFormularioDoctor(null, -1));
            }

            Log.d(TAG, "✅ Vistas inicializadas correctamente");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error inicializando vistas: " + e.getMessage());
            Toast.makeText(getContext(), "Error al cargar interfaz", Toast.LENGTH_LONG).show();
        }
    }

    private void configurarRecyclerView() {
        try {
            Log.d(TAG, "🔄 Configurando RecyclerView...");

            binding.recyclerDoctores.setLayoutManager(new LinearLayoutManager(getContext()));
            binding.recyclerDoctores.setHasFixedSize(true);

            doctoresAdapter = new DoctoresAdapter(new ArrayList<>(), getContext());
            binding.recyclerDoctores.setAdapter(doctoresAdapter);

            doctoresAdapter.setOnItemClickListener(new DoctoresAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(int position) {
                    if (position >= 0 && position < doctoresFiltrados.size()) {
                        DoctorEntity doctor = doctoresFiltrados.get(position);
                        Toast.makeText(getContext(), "Doctor: " + doctor.nombre, Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onEditClick(int position) {
                    if (position >= 0 && position < doctoresFiltrados.size()) {
                        DoctorEntity doctor = doctoresFiltrados.get(position);
                        mostrarFormularioDoctor(doctor, position);
                    }
                }

                @Override
                public void onDeleteClick(int position) {
                    if (position >= 0 && position < doctoresFiltrados.size()) {
                        DoctorEntity doctor = doctoresFiltrados.get(position);
                        mostrarDialogoConfirmacionEliminacion(doctor, position);
                    }
                }

                @Override
                public void onFavoritoClick(int position) {
                    if (position >= 0 && position < doctoresFiltrados.size()) {
                        DoctorEntity doctor = doctoresFiltrados.get(position);
                        toggleFavorito(doctor, position);
                    }
                }

                @Override
                public void onLlamarClick(int position) {
                    if (position >= 0 && position < doctoresFiltrados.size()) {
                        DoctorEntity doctor = doctoresFiltrados.get(position);
                        realizarLlamada(doctor);
                    }
                }

                @Override
                public void onFotoClick(int position) {
                    if (position >= 0 && position < doctoresFiltrados.size()) {
                        DoctorEntity doctor = doctoresFiltrados.get(position);
                        mostrarOpcionesFoto(doctor, position);
                    }
                }
            });

            Log.d(TAG, "✅ RecyclerView configurado correctamente");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error configurando RecyclerView: " + e.getMessage());
            Toast.makeText(getContext(), "Error al configurar lista", Toast.LENGTH_LONG).show();
        }
    }

    private void configurarListeners() {
        try {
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

            if (binding.btnNuevoDoctor != null) {
                binding.btnNuevoDoctor.setOnClickListener(v -> {
                    mostrarFormularioDoctor(null, -1);
                });
            }

            Log.d(TAG, "✅ Listeners configurados correctamente");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error configurando listeners: " + e.getMessage());
        }
    }

    private void configurarObservadores() {
        try {
            Log.d(TAG, "👀 Configurando observadores...");

            if (doctoresViewModel == null) {
                Log.e(TAG, "❌ ViewModel es NULL, no se pueden configurar observadores");
                Toast.makeText(getContext(), "Error: ViewModel no disponible", Toast.LENGTH_LONG).show();
                return;
            }

            doctoresViewModel.getAllDoctores().observe(getViewLifecycleOwner(), doctores -> {
                Log.d(TAG, "📊 Observador de doctores activado - Doctores recibidos: " + (doctores != null ? doctores.size() : 0));

                if (doctores != null) {
                    doctoresActuales = doctores;
                    Log.d(TAG, "🔄 Aplicando filtros a " + doctoresActuales.size() + " doctores");
                    aplicarFiltros();
                } else {
                    Log.w(TAG, "⚠️ Lista de doctores es NULL");
                    mostrarEstadoVacio();
                }
            });

            Log.d(TAG, "✅ Observadores configurados correctamente");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error configurando observadores: " + e.getMessage());
            Toast.makeText(getContext(), "Error al cargar datos", Toast.LENGTH_SHORT).show();
        }
    }

    // ==============================================
    // FORMULARIO DE DOCTOR - SOLUCIÓN PROGRAMÁTICA
    // ==============================================

    private void mostrarFormularioDoctor(DoctorEntity doctor, int position) {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());

            // Crear formulario programáticamente
            android.widget.ScrollView scrollView = new android.widget.ScrollView(requireContext());
            android.widget.LinearLayout mainLayout = new android.widget.LinearLayout(requireContext());
            mainLayout.setOrientation(android.widget.LinearLayout.VERTICAL);
            mainLayout.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));
            scrollView.addView(mainLayout);

            // Header con foto
            android.widget.LinearLayout headerLayout = new android.widget.LinearLayout(requireContext());
            headerLayout.setOrientation(android.widget.LinearLayout.VERTICAL);
            headerLayout.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
            headerLayout.setPadding(0, 0, 0, dpToPx(16));

            // Foto del doctor
            CircleImageView fotoDoctor = new CircleImageView(requireContext());
            fotoDoctor.setLayoutParams(new android.widget.LinearLayout.LayoutParams(dpToPx(100), dpToPx(100)));
            fotoDoctor.setImageResource(android.R.drawable.ic_menu_camera); // Imagen temporal
            fotoDoctor.setBorderWidth(dpToPx(2));
            fotoDoctor.setBorderColor(requireContext().getColor(android.R.color.holo_blue_dark));
            headerLayout.addView(fotoDoctor);

            // Botón cambiar foto
            android.widget.TextView btnCambiarFoto = new android.widget.TextView(requireContext());
            btnCambiarFoto.setText("Cambiar foto");
            btnCambiarFoto.setTextColor(requireContext().getColor(android.R.color.holo_blue_dark));
            btnCambiarFoto.setTextSize(14);
            btnCambiarFoto.setTypeface(null, android.graphics.Typeface.BOLD);
            btnCambiarFoto.setClickable(true);
            btnCambiarFoto.setFocusable(true);
            btnCambiarFoto.setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8));
            android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.topMargin = dpToPx(8);
            btnCambiarFoto.setLayoutParams(params);
            headerLayout.addView(btnCambiarFoto);

            mainLayout.addView(headerLayout);

            // Campos del formulario
            android.widget.EditText editNombre = crearCampoTexto("Nombre completo del doctor", doctor != null ? doctor.nombre : "");
            android.widget.EditText editEspecialidad = crearCampoTexto("Especialidad médica", doctor != null ? doctor.especialidad : "");
            android.widget.EditText editTelefono = crearCampoTelefono("Teléfono de contacto", doctor != null ? doctor.telefono : "");
            android.widget.EditText editEmail = crearCampoEmail("Email", doctor != null ? doctor.email : "");
            android.widget.EditText editDireccion = crearCampoTexto("Dirección del consultorio", doctor != null ? doctor.direccion : "");
            android.widget.EditText editHorarios = crearCampoTexto("Horarios de atención", doctor != null ? doctor.horarios : "");
            android.widget.EditText editNotas = crearCampoTexto("Notas personales", doctor != null ? doctor.notas : "");
            editNotas.setMinLines(3);

            mainLayout.addView(editNombre);
            mainLayout.addView(editEspecialidad);
            mainLayout.addView(editTelefono);
            mainLayout.addView(editEmail);
            mainLayout.addView(editDireccion);
            mainLayout.addView(editHorarios);
            mainLayout.addView(editNotas);

            // Botones de acción
            android.widget.LinearLayout buttonLayout = new android.widget.LinearLayout(requireContext());
            buttonLayout.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            buttonLayout.setGravity(android.view.Gravity.END);
            buttonLayout.setPadding(0, dpToPx(16), 0, 0);

            android.widget.Button btnCancelar = new android.widget.Button(requireContext());
            btnCancelar.setText("Cancelar");

            android.widget.Button btnGuardar = new android.widget.Button(requireContext());
            btnGuardar.setText("Guardar");

            android.widget.LinearLayout.LayoutParams btnParams = new android.widget.LinearLayout.LayoutParams(
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            );
            btnParams.setMargins(dpToPx(8), 0, 0, 0);
            btnGuardar.setLayoutParams(btnParams);

            // Configurar diálogo
            builder.setView(scrollView);
            builder.setTitle(doctor != null ? "Editar Doctor" : "Nuevo Doctor");

            AlertDialog dialog = builder.create();

            // Listener para cancelar
            btnCancelar.setOnClickListener(v -> dialog.dismiss());

            // Listener para guardar
            btnGuardar.setOnClickListener(v -> {
                guardarDoctorDesdeFormularioProgramatico(doctor, position,
                        editNombre, editEspecialidad, editTelefono, editEmail,
                        editDireccion, editHorarios, editNotas, fotoDoctor);
                dialog.dismiss();
            });

            buttonLayout.addView(btnCancelar);
            buttonLayout.addView(btnGuardar);
            mainLayout.addView(buttonLayout);

            // Cargar foto existente si hay
            if (doctor != null && doctor.fotoPath != null && !doctor.fotoPath.isEmpty()) {
                cargarFotoProgramatico(doctor, fotoDoctor);
            }

            // Listener para cambiar foto
            btnCambiarFoto.setOnClickListener(v -> {
                mostrarOpcionesFotoProgramatico(doctor, fotoDoctor);
            });

            dialog.show();

            Log.d(TAG, "✅ Formulario programático mostrado correctamente");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error mostrando formulario programático: " + e.getMessage());
            Toast.makeText(getContext(), "Error al abrir formulario", Toast.LENGTH_SHORT).show();
        }
    }

    // Métodos auxiliares para el formulario programático
    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    private android.widget.EditText crearCampoTexto(String hint, String texto) {
        android.widget.EditText editText = new android.widget.EditText(requireContext());
        editText.setHint(hint);
        editText.setText(texto);
        editText.setPadding(0, 0, 0, dpToPx(8));
        editText.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        return editText;
    }

    private android.widget.EditText crearCampoTelefono(String hint, String texto) {
        android.widget.EditText editText = crearCampoTexto(hint, texto);
        editText.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        return editText;
    }

    private android.widget.EditText crearCampoEmail(String hint, String texto) {
        android.widget.EditText editText = crearCampoTexto(hint, texto);
        editText.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        return editText;
    }

    private void guardarDoctorDesdeFormularioProgramatico(DoctorEntity doctor, int position,
                                                          android.widget.EditText editNombre,
                                                          android.widget.EditText editEspecialidad,
                                                          android.widget.EditText editTelefono,
                                                          android.widget.EditText editEmail,
                                                          android.widget.EditText editDireccion,
                                                          android.widget.EditText editHorarios,
                                                          android.widget.EditText editNotas,
                                                          CircleImageView fotoDoctor) {
        try {
            String nombre = editNombre.getText().toString().trim();
            String especialidad = editEspecialidad.getText().toString().trim();
            String telefono = editTelefono.getText().toString().trim();
            String email = editEmail.getText().toString().trim();
            String direccion = editDireccion.getText().toString().trim();
            String horarios = editHorarios.getText().toString().trim();
            String notas = editNotas.getText().toString().trim();

            if (nombre.isEmpty()) {
                Toast.makeText(getContext(), "El nombre es obligatorio", Toast.LENGTH_SHORT).show();
                return;
            }

            if (doctor == null) {
                DoctorEntity nuevoDoctor = new DoctorEntity();
                nuevoDoctor.nombre = nombre;
                nuevoDoctor.especialidad = especialidad;
                nuevoDoctor.telefono = telefono;
                nuevoDoctor.email = email;
                nuevoDoctor.direccion = direccion;
                nuevoDoctor.horarios = horarios;
                nuevoDoctor.notas = notas;
                nuevoDoctor.esFavorito = false;
                nuevoDoctor.sincronizado = false;

                doctoresViewModel.insert(nuevoDoctor);
                Toast.makeText(getContext(), "Doctor agregado", Toast.LENGTH_SHORT).show();
            } else {
                doctor.nombre = nombre;
                doctor.especialidad = especialidad;
                doctor.telefono = telefono;
                doctor.email = email;
                doctor.direccion = direccion;
                doctor.horarios = horarios;
                doctor.notas = notas;

                doctoresViewModel.update(doctor);
                Toast.makeText(getContext(), "Doctor actualizado", Toast.LENGTH_SHORT).show();
            }

            Log.d(TAG, "✅ Doctor guardado desde formulario programático");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error guardando doctor: " + e.getMessage());
            Toast.makeText(getContext(), "Error al guardar doctor", Toast.LENGTH_SHORT).show();
        }
    }

    private void cargarFotoProgramatico(DoctorEntity doctor, CircleImageView fotoDoctor) {
        try {
            if (doctor.fotoPath != null && !doctor.fotoPath.isEmpty()) {
                if (doctor.fotoPath.startsWith("content://")) {
                    Glide.with(requireContext())
                            .load(Uri.parse(doctor.fotoPath))
                            .transform(new CircleCrop())
                            .into(fotoDoctor);
                } else {
                    File fotoFile = new File(doctor.fotoPath);
                    if (fotoFile.exists()) {
                        Glide.with(requireContext())
                                .load(fotoFile)
                                .transform(new CircleCrop())
                                .into(fotoDoctor);
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error cargando foto programática: " + e.getMessage());
        }
    }

    private void mostrarOpcionesFotoProgramatico(DoctorEntity doctor, CircleImageView fotoDoctor) {
        try {
            CharSequence[] opciones = {"Tomar Foto", "Elegir de Galería"};

            new AlertDialog.Builder(requireContext())
                    .setTitle("Cambiar Foto")
                    .setItems(opciones, (dialog, which) -> {
                        switch (which) {
                            case 0:
                                tomarFotoProgramatico();
                                break;
                            case 1:
                                elegirFotoDeGaleriaProgramatico();
                                break;
                        }
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error mostrando opciones de foto programática: " + e.getMessage());
            Toast.makeText(getContext(), "Error al cambiar foto", Toast.LENGTH_SHORT).show();
        }
    }

    private void tomarFotoProgramatico() {
        try {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (takePictureIntent.resolveActivity(requireContext().getPackageManager()) != null) {
                File photoFile = createImageFile();
                if (photoFile != null) {
                    Uri photoURI = FileProvider.getUriForFile(requireContext(),
                            requireContext().getPackageName() + ".provider",
                            photoFile);
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                    startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE_FORM);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error tomando foto programática: " + e.getMessage());
            Toast.makeText(getContext(), "Error al abrir cámara", Toast.LENGTH_SHORT).show();
        }
    }

    private void elegirFotoDeGaleriaProgramatico() {
        try {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            intent.setType("image/*");
            startActivityForResult(Intent.createChooser(intent, "Seleccionar Foto"), REQUEST_PICK_IMAGE_FORM);
        } catch (Exception e) {
            Log.e(TAG, "❌ Error eligiendo foto programática: " + e.getMessage());
            Toast.makeText(getContext(), "Error al abrir galería", Toast.LENGTH_SHORT).show();
        }
    }

    // ==============================================
    // MÉTODOS EXISTENTES (FUNCIONALIDAD ORIGINAL)
    // ==============================================

    private void aplicarFiltros() {
        try {
            Log.d(TAG, "🔍 Aplicando filtros - Doctores actuales: " + doctoresActuales.size());

            List<DoctorEntity> doctoresFiltradosTemp = new ArrayList<>(doctoresActuales);

            if (!textoBusqueda.isEmpty()) {
                List<DoctorEntity> doctoresBusqueda = new ArrayList<>();
                for (DoctorEntity doctor : doctoresFiltradosTemp) {
                    if ((doctor.nombre != null && doctor.nombre.toLowerCase().contains(textoBusqueda.toLowerCase())) ||
                            (doctor.especialidad != null && doctor.especialidad.toLowerCase().contains(textoBusqueda.toLowerCase())) ||
                            (doctor.telefono != null && doctor.telefono.toLowerCase().contains(textoBusqueda.toLowerCase())) ||
                            (doctor.email != null && doctor.email.toLowerCase().contains(textoBusqueda.toLowerCase()))) {
                        doctoresBusqueda.add(doctor);
                    }
                }
                doctoresFiltradosTemp = doctoresBusqueda;
                Log.d(TAG, "🔍 Después de búsqueda: " + doctoresFiltradosTemp.size() + " doctores");
            }

            doctoresFiltrados = doctoresFiltradosTemp;
            actualizarVistaDoctores();

        } catch (Exception e) {
            Log.e(TAG, "❌ Error aplicando filtros: " + e.getMessage());
        }
    }

    private void actualizarVistaDoctores() {
        try {
            if (doctoresFiltrados.isEmpty()) {
                Log.d(TAG, "📭 No hay doctores filtrados, mostrando estado vacío");
                binding.recyclerDoctores.setVisibility(View.GONE);
                binding.textSinDoctores.setVisibility(View.VISIBLE);
                binding.emptyState.setVisibility(View.VISIBLE);
            } else {
                Log.d(TAG, "📋 Mostrando " + doctoresFiltrados.size() + " doctores filtrados");
                binding.recyclerDoctores.setVisibility(View.VISIBLE);
                binding.textSinDoctores.setVisibility(View.GONE);
                binding.emptyState.setVisibility(View.GONE);
                doctoresAdapter.setDoctores(doctoresFiltrados);
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error actualizando vista: " + e.getMessage());
        }
    }

    private void mostrarEstadoVacio() {
        try {
            binding.recyclerDoctores.setVisibility(View.GONE);
            binding.textSinDoctores.setVisibility(View.VISIBLE);
            binding.emptyState.setVisibility(View.VISIBLE);
            doctoresActuales.clear();
            doctoresFiltrados.clear();
            if (doctoresAdapter != null) {
                doctoresAdapter.setDoctores(new ArrayList<>());
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error mostrando estado vacío: " + e.getMessage());
        }
    }

    private void toggleFavorito(DoctorEntity doctor, int position) {
        try {
            boolean nuevoEstadoFavorito = !doctor.esFavorito;
            doctoresViewModel.updateFavorito(doctor.id, nuevoEstadoFavorito);

            String mensaje = nuevoEstadoFavorito ? "Doctor agregado a favoritos" : "Doctor removido de favoritos";
            Toast.makeText(getContext(), mensaje, Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Log.e(TAG, "❌ Error cambiando favorito: " + e.getMessage());
            Toast.makeText(getContext(), "Error al actualizar favorito", Toast.LENGTH_SHORT).show();
        }
    }

    private void realizarLlamada(DoctorEntity doctor) {
        try {
            if (doctor.telefono != null && !doctor.telefono.isEmpty()) {
                Toast.makeText(getContext(), "Llamando a: " + doctor.telefono, Toast.LENGTH_SHORT).show();
                Log.d(TAG, "📞 Iniciando llamada a: " + doctor.telefono);
            } else {
                Toast.makeText(getContext(), "No hay número de teléfono disponible", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error realizando llamada: " + e.getMessage());
            Toast.makeText(getContext(), "Error al realizar llamada", Toast.LENGTH_SHORT).show();
        }
    }

    private void mostrarDialogoConfirmacionEliminacion(DoctorEntity doctor, int position) {
        try {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Confirmar Eliminación")
                    .setMessage("¿Estás seguro de que quieres eliminar al Dr. " + doctor.nombre + "?")
                    .setPositiveButton("Eliminar", (dialog, which) -> {
                        eliminarDoctor(doctor, position);
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error mostrando diálogo eliminación: " + e.getMessage());
            Toast.makeText(getContext(), "Error al eliminar doctor", Toast.LENGTH_SHORT).show();
        }
    }

    private void eliminarDoctor(DoctorEntity doctor, int position) {
        try {
            doctoresViewModel.delete(doctor);
            Toast.makeText(getContext(), "Doctor eliminado", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error eliminando doctor: " + e.getMessage());
            Toast.makeText(getContext(), "Error al eliminar doctor", Toast.LENGTH_SHORT).show();
        }
    }

    // ==============================================
    // MÉTODOS PARA FOTOS (FUNCIONALIDAD ORIGINAL)
    // ==============================================

    private void mostrarOpcionesFoto(DoctorEntity doctor, int position) {
        try {
            CharSequence[] opciones;

            if (doctor.fotoPath != null && !doctor.fotoPath.isEmpty()) {
                opciones = new CharSequence[]{"Ver Foto", "Cambiar Foto", "Eliminar Foto"};
            } else {
                opciones = new CharSequence[]{"Tomar Foto", "Elegir de Galería"};
            }

            new AlertDialog.Builder(requireContext())
                    .setTitle("Foto del Doctor")
                    .setItems(opciones, (dialog, which) -> {
                        currentDoctorForPhoto = doctor;
                        currentDoctorPosition = position;

                        switch (which) {
                            case 0: // Ver Foto / Tomar Foto
                                if (doctor.fotoPath != null && !doctor.fotoPath.isEmpty()) {
                                    verFotoDoctor(doctor);
                                } else {
                                    tomarFoto();
                                }
                                break;
                            case 1: // Cambiar Foto / Elegir de Galería
                                if (doctor.fotoPath != null && !doctor.fotoPath.isEmpty()) {
                                    elegirFotoDeGaleria();
                                } else {
                                    elegirFotoDeGaleria();
                                }
                                break;
                            case 2: // Eliminar Foto
                                eliminarFotoDoctor(doctor, position);
                                break;
                        }
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error mostrando opciones de foto: " + e.getMessage());
            Toast.makeText(getContext(), "Error al manejar foto", Toast.LENGTH_SHORT).show();
        }
    }

    private void tomarFoto() {
        try {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (takePictureIntent.resolveActivity(requireContext().getPackageManager()) != null) {
                File photoFile = createImageFile();
                if (photoFile != null) {
                    Uri photoURI = FileProvider.getUriForFile(requireContext(),
                            requireContext().getPackageName() + ".provider",
                            photoFile);
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                    startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error tomando foto: " + e.getMessage());
            Toast.makeText(getContext(), "Error al abrir cámara", Toast.LENGTH_SHORT).show();
        }
    }

    private void elegirFotoDeGaleria() {
        try {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            intent.setType("image/*");
            startActivityForResult(Intent.createChooser(intent, "Seleccionar Foto"), REQUEST_PICK_IMAGE);
        } catch (Exception e) {
            Log.e(TAG, "❌ Error eligiendo foto: " + e.getMessage());
            Toast.makeText(getContext(), "Error al abrir galería", Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    private void verFotoDoctor(DoctorEntity doctor) {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            builder.setTitle("Foto de " + doctor.nombre);

            android.widget.ImageView imageView = new android.widget.ImageView(requireContext());
            imageView.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                    android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            imageView.setAdjustViewBounds(true);
            imageView.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);

            if (doctor.fotoPath != null && !doctor.fotoPath.isEmpty()) {
                if (doctor.fotoPath.startsWith("content://")) {
                    Glide.with(requireContext())
                            .load(Uri.parse(doctor.fotoPath))
                            .into(imageView);
                } else {
                    File fotoFile = new File(doctor.fotoPath);
                    if (fotoFile.exists()) {
                        Glide.with(requireContext())
                                .load(fotoFile)
                                .into(imageView);
                    }
                }
            }

            builder.setView(imageView);
            builder.setPositiveButton("Cerrar", null);
            builder.show();

        } catch (Exception e) {
            Log.e(TAG, "❌ Error viendo foto: " + e.getMessage());
            Toast.makeText(getContext(), "Error al ver foto", Toast.LENGTH_SHORT).show();
        }
    }

    private void eliminarFotoDoctor(DoctorEntity doctor, int position) {
        try {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Eliminar Foto")
                    .setMessage("¿Estás seguro de que quieres eliminar la foto del Dr. " + doctor.nombre + "?")
                    .setPositiveButton("Eliminar", (dialog, which) -> {
                        // Eliminar archivo físico
                        if (doctor.fotoPath != null && !doctor.fotoPath.isEmpty()) {
                            File fotoFile = new File(doctor.fotoPath);
                            if (fotoFile.exists()) {
                                fotoFile.delete();
                            }
                        }

                        // Actualizar en la base de datos
                        doctor.fotoPath = "";
                        doctoresViewModel.update(doctor);

                        // ✅ ACTUALIZAR LA VISTA INMEDIATAMENTE
                        if (position >= 0 && position < doctoresFiltrados.size()) {
                            doctoresFiltrados.set(position, doctor);
                            if (doctoresAdapter != null) {
                                doctoresAdapter.notifyItemChanged(position);
                            }
                        }

                        Toast.makeText(getContext(), "Foto eliminada", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error eliminando foto: " + e.getMessage());
            Toast.makeText(getContext(), "Error al eliminar foto", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == getActivity().RESULT_OK) {
            try {
                // Manejar fotos del formulario programático
                if (requestCode == REQUEST_IMAGE_CAPTURE_FORM || requestCode == REQUEST_PICK_IMAGE_FORM) {
                    // Las fotos del formulario se manejan con las variables globales
                    return;
                }

                // Manejar fotos de la lista (código existente)
                if (currentDoctorForPhoto != null) {
                    boolean fotoActualizada = false;

                    if (requestCode == REQUEST_IMAGE_CAPTURE) {
                        // Foto tomada con cámara
                        if (currentPhotoPath != null) {
                            currentDoctorForPhoto.fotoPath = currentPhotoPath;
                            doctoresViewModel.update(currentDoctorForPhoto);
                            fotoActualizada = true;
                        }
                    } else if (requestCode == REQUEST_PICK_IMAGE && data != null) {
                        // Foto seleccionada de galería
                        Uri selectedImageUri = data.getData();
                        if (selectedImageUri != null) {
                            currentDoctorForPhoto.fotoPath = selectedImageUri.toString();
                            doctoresViewModel.update(currentDoctorForPhoto);
                            fotoActualizada = true;
                        }
                    }

                    if (fotoActualizada) {
                        Toast.makeText(getContext(), "Foto actualizada", Toast.LENGTH_SHORT).show();

                        // ✅ FORZAR ACTUALIZACIÓN DEL ADAPTER
                        if (currentDoctorPosition >= 0 && currentDoctorPosition < doctoresFiltrados.size()) {
                            doctoresFiltrados.set(currentDoctorPosition, currentDoctorForPhoto);
                            if (doctoresAdapter != null) {
                                doctoresAdapter.notifyItemChanged(currentDoctorPosition);
                            }
                        }

                        // ✅ ACTUALIZAR TODA LA LISTA POR SI ACASO
                        aplicarFiltros();
                    }
                }

            } catch (Exception e) {
                Log.e(TAG, "❌ Error en onActivityResult: " + e.getMessage());
                Toast.makeText(getContext(), "Error al procesar resultado", Toast.LENGTH_SHORT).show();
            } finally {
                // Limpiar variables temporales
                currentDoctorForPhoto = null;
                currentDoctorPosition = -1;
                currentPhotoPath = null;
                currentFormPhotoPath = null;
            }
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