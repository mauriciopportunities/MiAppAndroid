package com.example.medicontrolpro.data;

import android.app.Application;
import android.util.Log;
import androidx.lifecycle.LiveData;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PacienteRepository {
    private PacienteDao pacienteDao;
    private LiveData<PacienteEntity> paciente;
    private ExecutorService executorService;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private static final String TAG = "PacienteRepository";

    public PacienteRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        pacienteDao = database.pacienteDao();
        paciente = pacienteDao.getPaciente();
        executorService = Executors.newSingleThreadExecutor();
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        Log.d(TAG, "PacienteRepository inicializado correctamente");
    }

    public LiveData<PacienteEntity> getPaciente() {
        return paciente;
    }

    public void insert(PacienteEntity paciente) {
        executorService.execute(() -> {
            try {
                if (pacienteDao.count() == 0) {
                    // ✅ AGREGADO: Campos de sincronización
                    paciente.sincronizado = false;
                    paciente.pendienteSincronizar = true;
                    paciente.ultimaActualizacion = System.currentTimeMillis();

                    pacienteDao.insert(paciente);
                    Log.d(TAG, "✅ Paciente insertado localmente: " + paciente.nombreCompleto);

                    // Luego sincronizar con Firebase
                    sincronizarConFirebase(paciente);
                }
            } catch (Exception e) {
                Log.e(TAG, "❌ Error insertando paciente: " + e.getMessage());
            }
        });
    }

    public void update(PacienteEntity paciente) {
        executorService.execute(() -> {
            try {
                // ✅ AGREGADO: Campos de sincronización
                paciente.fechaActualizacion = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());
                paciente.sincronizado = false;
                paciente.pendienteSincronizar = true;
                paciente.ultimaActualizacion = System.currentTimeMillis();

                pacienteDao.update(paciente);
                Log.d(TAG, "✅ Paciente actualizado localmente: " + paciente.id);

                // Luego sincronizar con Firebase
                sincronizarConFirebase(paciente);

            } catch (Exception e) {
                Log.e(TAG, "❌ Error actualizando paciente: " + e.getMessage());
            }
        });
    }

    // MISMO PATRÓN QUE LAS OTRAS ENTIDADES: Sincronizar con Firebase
    private void sincronizarConFirebase(PacienteEntity paciente) {
        if (auth.getCurrentUser() != null) {
            Map<String, Object> pacienteMap = new HashMap<>();
            pacienteMap.put("id", paciente.id);
            pacienteMap.put("nombreCompleto", paciente.nombreCompleto);
            pacienteMap.put("email", paciente.email);
            pacienteMap.put("fechaNacimiento", paciente.fechaNacimiento);
            pacienteMap.put("genero", paciente.genero);
            pacienteMap.put("telefono", paciente.telefono);
            pacienteMap.put("direccion", paciente.direccion);
            pacienteMap.put("tipoSangre", paciente.tipoSangre);
            pacienteMap.put("alergias", paciente.alergias);
            pacienteMap.put("condicionesMedicas", paciente.condicionesMedicas);
            pacienteMap.put("medicamentos", paciente.medicamentos);
            pacienteMap.put("fotoPath", paciente.fotoPath);
            pacienteMap.put("fechaCreacion", paciente.fechaCreacion);
            pacienteMap.put("fechaActualizacion", paciente.fechaActualizacion);
            pacienteMap.put("sincronizado", true);
            pacienteMap.put("ultimaActualizacion", System.currentTimeMillis());
            pacienteMap.put("pendienteSincronizar", false);

            db.collection("pacientes")
                    .document(String.valueOf(paciente.id))
                    .set(pacienteMap)
                    .addOnSuccessListener(aVoid -> {
                        // MISMO PATRÓN: Marcar como sincronizado en Room
                        executorService.execute(() -> {
                            // ✅ CORREGIDO: Actualizar con Long
                            pacienteDao.actualizarEstadoSincronizacion(
                                    paciente.id,
                                    true,
                                    false,
                                    System.currentTimeMillis()
                            );
                            Log.d(TAG, "✅ Paciente sincronizado con Firebase: " + paciente.id);
                        });
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "❌ Error sincronizando paciente con Firebase: " + e.getMessage());
                    });
        }
    }

    // MISMO PATRÓN: Obtener pendiente de sincronización
    public LiveData<PacienteEntity> getPacientePendienteSincronizacion() {
        return pacienteDao.getPacientePendienteSincronizacion();
    }

    // MISMO PATRÓN: Sincronizar si está pendiente
    public void sincronizarPendientes() {
        executorService.execute(() -> {
            PacienteEntity pendiente = pacienteDao.getPacientePendienteSincronizacionSync();
            if (pendiente != null) {
                Log.d(TAG, "🔄 Sincronizando paciente pendiente: " + pendiente.id);
                sincronizarConFirebase(pendiente);
            }
        });
    }

    public void delete(PacienteEntity paciente) {
        executorService.execute(() -> {
            try {
                pacienteDao.delete(paciente);
                Log.d(TAG, "✅ Paciente eliminado: " + paciente.id);

                // También eliminar de Firebase si está sincronizado
                if (auth.getCurrentUser() != null) {
                    db.collection("pacientes").document(String.valueOf(paciente.id)).delete();
                }
            } catch (Exception e) {
                Log.e(TAG, "❌ Error eliminando paciente: " + e.getMessage());
            }
        });
    }

    // ✅ NUEVO: Método para sincronizar desde Firebase
    public void sincronizarDesdeFirebase() {
        if (auth.getCurrentUser() != null) {
            db.collection("pacientes")
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        executorService.execute(() -> {
                            for (var document : queryDocumentSnapshots.getDocuments()) {
                                PacienteEntity paciente = new PacienteEntity();
                                paciente.id = document.getLong("id").intValue();
                                paciente.nombreCompleto = document.getString("nombreCompleto");
                                paciente.email = document.getString("email");
                                paciente.fechaNacimiento = document.getString("fechaNacimiento");
                                paciente.genero = document.getString("genero");
                                paciente.telefono = document.getString("telefono");
                                paciente.direccion = document.getString("direccion");
                                paciente.tipoSangre = document.getString("tipoSangre");
                                paciente.alergias = document.getString("alergias");
                                paciente.condicionesMedicas = document.getString("condicionesMedicas");
                                paciente.medicamentos = document.getString("medicamentos");
                                paciente.fotoPath = document.getString("fotoPath");
                                paciente.fechaCreacion = document.getString("fechaCreacion");
                                paciente.fechaActualizacion = document.getString("fechaActualizacion");
                                paciente.sincronizado = true;
                                paciente.pendienteSincronizar = false;
                                paciente.ultimaActualizacion = document.getLong("ultimaActualizacion");

                                // Insertar o actualizar el paciente
                                if (pacienteDao.count() == 0) {
                                    pacienteDao.insert(paciente);
                                } else {
                                    pacienteDao.update(paciente);
                                }
                            }
                            Log.d(TAG, "✅ Paciente sincronizado desde Firebase");
                        });
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "❌ Error sincronizando paciente desde Firebase: " + e.getMessage());
                    });
        }
    }
}