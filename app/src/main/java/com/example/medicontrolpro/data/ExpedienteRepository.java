package com.example.medicontrolpro.data;

import android.app.Application;
import android.util.Log;
import androidx.lifecycle.LiveData;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExpedienteRepository {
    private ExpedienteDao expedienteDao;
    private LiveData<List<ExpedienteEntity>> allExpedientes;
    private ExecutorService executorService;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private static final String TAG = "ExpedienteRepository";

    public ExpedienteRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        expedienteDao = database.expedienteDao();
        allExpedientes = expedienteDao.getAllExpedientes();
        executorService = Executors.newSingleThreadExecutor();
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        Log.d(TAG, "ExpedienteRepository inicializado correctamente");
    }

    public LiveData<List<ExpedienteEntity>> getAllExpedientes() {
        return allExpedientes;
    }

    public LiveData<ExpedienteEntity> getExpedienteById(int id) {
        return expedienteDao.getExpedienteById(id);
    }

    public LiveData<ExpedienteEntity> getExpedienteByCitaId(int citaId) {
        return expedienteDao.getExpedienteByCitaId(citaId);
    }

    public void insert(ExpedienteEntity expediente) {
        executorService.execute(() -> {
            try {
                // ✅ CORREGIDO: Usar Long en lugar de Date
                expediente.sincronizado = false;
                expediente.pendienteSincronizar = true;
                expediente.ultimaActualizacion = System.currentTimeMillis();

                long id = expedienteDao.insert(expediente);
                expediente.setId((int) id);
                Log.d(TAG, "✅ Expediente insertado localmente: " + expediente.diagnostico);

                // Luego sincronizar con Firebase
                sincronizarConFirebase(expediente);

            } catch (Exception e) {
                Log.e(TAG, "❌ Error insertando expediente: " + e.getMessage());
            }
        });
    }

    public void update(ExpedienteEntity expediente) {
        executorService.execute(() -> {
            try {
                // ✅ CORREGIDO: Usar Long en lugar de Date
                expediente.sincronizado = false;
                expediente.pendienteSincronizar = true;
                expediente.ultimaActualizacion = System.currentTimeMillis();
                expediente.fechaModificacion = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());

                expedienteDao.update(expediente);
                Log.d(TAG, "✅ Expediente actualizado localmente: " + expediente.id);

                // Luego sincronizar con Firebase
                sincronizarConFirebase(expediente);

            } catch (Exception e) {
                Log.e(TAG, "❌ Error actualizando expediente: " + e.getMessage());
            }
        });
    }

    // MISMO PATRÓN QUE CITA Y DOCTOR: Sincronizar con Firebase
    private void sincronizarConFirebase(ExpedienteEntity expediente) {
        if (auth.getCurrentUser() != null) {
            Map<String, Object> expedienteMap = new HashMap<>();
            expedienteMap.put("id", expediente.id);
            expedienteMap.put("citaId", expediente.citaId);
            expedienteMap.put("doctor", expediente.doctor);
            expedienteMap.put("especialidad", expediente.especialidad);
            expedienteMap.put("fechaCita", expediente.fechaCita);
            expedienteMap.put("diagnostico", expediente.diagnostico);
            expedienteMap.put("tratamiento", expediente.tratamiento);
            expedienteMap.put("medicamentos", expediente.medicamentos);
            expedienteMap.put("notas", expediente.notas);
            expedienteMap.put("fechaCreacion", expediente.fechaCreacion);
            expedienteMap.put("fechaModificacion", expediente.fechaModificacion);
            expedienteMap.put("sincronizado", true);
            expedienteMap.put("ultimaActualizacion", System.currentTimeMillis()); // ✅ CORREGIDO
            expedienteMap.put("pendienteSincronizar", false);

            db.collection("expedientes")
                    .document(String.valueOf(expediente.id))
                    .set(expedienteMap)
                    .addOnSuccessListener(aVoid -> {
                        // MISMO PATRÓN: Marcar como sincronizado en Room
                        executorService.execute(() -> {
                            // ✅ CORREGIDO: Actualizar con Long
                            expedienteDao.actualizarEstadoSincronizacion(
                                    expediente.id,
                                    true,
                                    false,
                                    System.currentTimeMillis()
                            );
                            Log.d(TAG, "✅ Expediente sincronizado con Firebase: " + expediente.id);
                        });
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "❌ Error sincronizando expediente con Firebase: " + e.getMessage());
                    });
        }
    }

    // MISMO PATRÓN: Obtener pendientes de sincronización
    public LiveData<List<ExpedienteEntity>> getExpedientesPendientesSincronizacion() {
        return expedienteDao.getExpedientesPendientesSincronizacion();
    }

    // MISMO PATRÓN: Sincronizar todos los pendientes
    public void sincronizarPendientes() {
        executorService.execute(() -> {
            List<ExpedienteEntity> pendientes = expedienteDao.getListaExpedientesPendientesSincronizacion();
            Log.d(TAG, "🔄 Sincronizando " + pendientes.size() + " expedientes pendientes");

            for (ExpedienteEntity expediente : pendientes) {
                sincronizarConFirebase(expediente);
            }
        });
    }

    public void delete(ExpedienteEntity expediente) {
        executorService.execute(() -> {
            try {
                expedienteDao.delete(expediente);
                Log.d(TAG, "✅ Expediente eliminado: " + expediente.id);

                // También eliminar de Firebase si está sincronizado
                if (auth.getCurrentUser() != null) {
                    db.collection("expedientes").document(String.valueOf(expediente.id)).delete();
                }
            } catch (Exception e) {
                Log.e(TAG, "❌ Error eliminando expediente: " + e.getMessage());
            }
        });
    }

    public LiveData<List<ExpedienteEntity>> searchExpedientes(String query) {
        return expedienteDao.searchExpedientes(query);
    }

    public LiveData<List<ExpedienteEntity>> getExpedientesByFecha(String fecha) {
        return expedienteDao.getExpedientesByFecha(fecha);
    }

    // ✅ NUEVO: Método para sincronizar desde Firebase
    public void sincronizarDesdeFirebase() {
        if (auth.getCurrentUser() != null) {
            db.collection("expedientes")
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        executorService.execute(() -> {
                            for (var document : queryDocumentSnapshots.getDocuments()) {
                                ExpedienteEntity expediente = new ExpedienteEntity();
                                expediente.id = document.getLong("id").intValue();
                                expediente.citaId = document.getLong("citaId").intValue();
                                expediente.doctor = document.getString("doctor");
                                expediente.especialidad = document.getString("especialidad");
                                expediente.fechaCita = document.getString("fechaCita");
                                expediente.diagnostico = document.getString("diagnostico");
                                expediente.tratamiento = document.getString("tratamiento");
                                expediente.medicamentos = document.getString("medicamentos");
                                expediente.notas = document.getString("notas");
                                expediente.fechaCreacion = document.getString("fechaCreacion");
                                expediente.fechaModificacion = document.getString("fechaModificacion");
                                expediente.sincronizado = true;
                                expediente.pendienteSincronizar = false;
                                expediente.ultimaActualizacion = document.getLong("ultimaActualizacion"); // ✅ CORREGIDO

                                expedienteDao.insert(expediente);
                            }
                            Log.d(TAG, "✅ Expedientes sincronizados desde Firebase");
                        });
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "❌ Error sincronizando expedientes desde Firebase: " + e.getMessage());
                    });
        }
    }

    // ✅ MÉTODO PARA CREAR EXPEDIENTE DESDE CITA
    public void crearExpedienteDesdeCita(CitaEntity cita) {
        executorService.execute(() -> {
            try {
                // Verificar si ya existe un expediente para esta cita
                ExpedienteEntity expedienteExistente = expedienteDao.getExpedienteByCitaIdSync(cita.id);

                if (expedienteExistente == null) {
                    // Crear nuevo expediente desde la cita
                    ExpedienteEntity nuevoExpediente = new ExpedienteEntity(cita);
                    nuevoExpediente.sincronizado = false;
                    nuevoExpediente.pendienteSincronizar = true;
                    nuevoExpediente.ultimaActualizacion = System.currentTimeMillis(); // ✅ CORREGIDO

                    long id = expedienteDao.insert(nuevoExpediente);
                    nuevoExpediente.setId((int) id);

                    Log.d(TAG, "✅ Expediente creado desde cita: " + cita.id);

                    // Sincronizar con Firebase
                    sincronizarConFirebase(nuevoExpediente);
                } else {
                    Log.d(TAG, "⚠️ Ya existe un expediente para la cita: " + cita.id);
                }
            } catch (Exception e) {
                Log.e(TAG, "❌ Error creando expediente desde cita: " + e.getMessage());
            }
        });
    }
}