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

public class CitaRepository {
    private CitaDao citaDao;
    private ExpedienteDao expedienteDao; // ✅ AGREGADO: Acceso directo a ExpedienteDao
    private LiveData<List<CitaEntity>> allCitas;
    private ExecutorService executorService;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private Application application; // ✅ AGREGADO: Guardar referencia al Application

    private static final String TAG = "CitaRepository";

    public CitaRepository(Application application) {
        this.application = application; // ✅ GUARDAR Application
        AppDatabase database = AppDatabase.getDatabase(application);
        citaDao = database.citaDao();
        expedienteDao = database.expedienteDao(); // ✅ INICIALIZAR ExpedienteDao
        allCitas = citaDao.getAllCitas();
        executorService = Executors.newSingleThreadExecutor();
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        Log.d(TAG, "CitaRepository inicializado correctamente");
    }

    public LiveData<List<CitaEntity>> getAllCitas() {
        return allCitas;
    }

    public void insert(CitaEntity cita) {
        executorService.execute(() -> {
            try {
                // ✅ CORREGIDO: Usar Long en lugar de Date
                cita.sincronizado = false;
                cita.pendienteSincronizar = true;
                cita.ultimaActualizacion = System.currentTimeMillis();

                // ✅ CORREGIDO: Obtener el ID asignado por Room
                long newId = citaDao.insert(cita);
                cita.id = (int) newId;  // ← Asignar el ID correcto
                Log.d(TAG, "✅ Cita insertada localmente, ID asignado: " + cita.id + ", Motivo: " + cita.motivo);

                // Luego sincronizar con Firebase
                sincronizarConFirebase(cita);

            } catch (Exception e) {
                Log.e(TAG, "❌ Error insertando cita: " + e.getMessage());
            }
        });
    }

    public void update(CitaEntity cita) {
        executorService.execute(() -> {
            try {
                // ✅ CORREGIDO: Usar Long en lugar de Date
                cita.sincronizado = false;
                cita.pendienteSincronizar = true;
                cita.ultimaActualizacion = System.currentTimeMillis();

                citaDao.update(cita);
                Log.d(TAG, "✅ Cita actualizada localmente: " + cita.id);

                // Luego sincronizar con Firebase
                sincronizarConFirebase(cita);

            } catch (Exception e) {
                Log.e(TAG, "❌ Error actualizando cita: " + e.getMessage());
            }
        });
    }

    // ✅ CORREGIDO: Método delete que recibe CitaEntity - usar cita.id
    public void delete(CitaEntity cita) {
        executorService.execute(() -> {
            try {
                // ✅ CORREGIDO: Pasar cita.id en lugar de cita
                citaDao.delete(cita.id);
                Log.d(TAG, "✅ Cita eliminada: " + cita.id);

                // También eliminar de Firebase si está sincronizado
                if (auth.getCurrentUser() != null) {
                    db.collection("citas").document(String.valueOf(cita.id)).delete();
                }
            } catch (Exception e) {
                Log.e(TAG, "❌ Error eliminando cita: " + e.getMessage());
            }
        });
    }

    // MISMO PATRÓN QUE USUARIO: Sincronizar con Firebase
    private void sincronizarConFirebase(CitaEntity cita) {
        if (auth.getCurrentUser() != null) {
            Map<String, Object> citaMap = new HashMap<>();
            citaMap.put("id", cita.id);
            citaMap.put("doctor", cita.doctor);
            citaMap.put("especialidad", cita.especialidad);
            citaMap.put("fecha", cita.fecha);
            citaMap.put("hora", cita.hora);
            citaMap.put("motivo", cita.motivo);
            citaMap.put("estado", cita.estado);
            citaMap.put("fechaTimestamp", cita.fechaTimestamp);
            citaMap.put("sincronizado", true);
            citaMap.put("ultimaActualizacion", System.currentTimeMillis()); // ✅ CORREGIDO
            citaMap.put("pendienteSincronizar", false);

            db.collection("citas")
                    .document(String.valueOf(cita.id))
                    .set(citaMap)
                    .addOnSuccessListener(aVoid -> {
                        // MISMO PATRÓN: Marcar como sincronizado en Room
                        executorService.execute(() -> {
                            // ✅ CORREGIDO: Actualizar con Long
                            citaDao.actualizarEstadoSincronizacion(
                                    cita.id,
                                    true,
                                    false,
                                    System.currentTimeMillis()
                            );
                            Log.d(TAG, "✅ Cita sincronizada con Firebase: " + cita.id);
                        });
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "❌ Error sincronizando cita con Firebase: " + e.getMessage());
                        // Los datos permanecen en Room con estado pendiente
                    });
        }
    }

    // MISMO PATRÓN: Obtener pendientes de sincronización
    public LiveData<List<CitaEntity>> getCitasPendientesSincronizacion() {
        return citaDao.getCitasPendientesSincronizacion();
    }

    // MISMO PATRÓN: Sincronizar todos los pendientes
    public void sincronizarPendientes() {
        executorService.execute(() -> {
            List<CitaEntity> pendientes = citaDao.getListaCitasPendientesSincronizacion();
            Log.d(TAG, "🔄 Sincronizando " + pendientes.size() + " citas pendientes");

            for (CitaEntity cita : pendientes) {
                sincronizarConFirebase(cita);
            }
        });
    }

    // MISMO PATRÓN: Sincronizar desde Firebase a local
    public void sincronizarDesdeFirebase() {
        if (auth.getCurrentUser() != null) {
            db.collection("citas")
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        executorService.execute(() -> {
                            for (var document : queryDocumentSnapshots.getDocuments()) {
                                CitaEntity cita = new CitaEntity();
                                cita.id = document.getLong("id").intValue();
                                cita.doctor = document.getString("doctor");
                                cita.especialidad = document.getString("especialidad");
                                cita.fecha = document.getString("fecha");
                                cita.hora = document.getString("hora");
                                cita.motivo = document.getString("motivo");
                                cita.estado = document.getString("estado");
                                cita.fechaTimestamp = document.getLong("fechaTimestamp");
                                cita.sincronizado = true;
                                cita.pendienteSincronizar = false;
                                cita.ultimaActualizacion = document.getLong("ultimaActualizacion"); // ✅ CORREGIDO

                                citaDao.insert(cita);
                            }
                            Log.d(TAG, "✅ Citas sincronizadas desde Firebase");
                        });
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "❌ Error sincronizando desde Firebase: " + e.getMessage());
                    });
        }
    }

    public void delete(int id) {
        executorService.execute(() -> {
            try {
                citaDao.delete(id);
                Log.d(TAG, "✅ Cita eliminada: " + id);

                // También eliminar de Firebase si está sincronizado
                if (auth.getCurrentUser() != null) {
                    db.collection("citas").document(String.valueOf(id)).delete();
                }
            } catch (Exception e) {
                Log.e(TAG, "❌ Error eliminando cita: " + e.getMessage());
            }
        });
    }

    // ✅ MÉTODO CORREGIDO: CREAR EXPEDIENTE DESDE CITA (SIMPLE Y FUNCIONAL)
    public void crearExpedienteDesdeCita(CitaEntity cita) {
        executorService.execute(() -> {
            try {
                Log.d(TAG, "🔄 CREANDO EXPEDIENTE para cita: " + cita.id);

                // ✅ CORREGIDO: Usar expedienteDao directamente (ya inicializado en el constructor)

                // Verificar si ya existe un expediente para esta cita
                ExpedienteEntity expedienteExistente = expedienteDao.getExpedienteByCitaIdSync(cita.id);

                if (expedienteExistente == null) {
                    // Crear nuevo expediente desde la cita
                    ExpedienteEntity nuevoExpediente = new ExpedienteEntity(cita);
                    nuevoExpediente.sincronizado = false;
                    nuevoExpediente.pendienteSincronizar = true;
                    nuevoExpediente.ultimaActualizacion = System.currentTimeMillis();

                    long expedienteId = expedienteDao.insert(nuevoExpediente);
                    Log.d(TAG, "✅✅✅ EXPEDIENTE CREADO EXITOSAMENTE. ID: " + expedienteId + " para cita: " + cita.id);

                    // Sincronizar el expediente con Firebase
                    sincronizarExpedienteConFirebase(nuevoExpediente);
                } else {
                    Log.d(TAG, "⚠️ Ya existe un expediente para la cita: " + cita.id);
                }

            } catch (Exception e) {
                Log.e(TAG, "❌❌❌ ERROR CREANDO EXPEDIENTE: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    // ✅ NUEVO: Método para sincronizar expediente con Firebase
    private void sincronizarExpedienteConFirebase(ExpedienteEntity expediente) {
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
            expedienteMap.put("ultimaActualizacion", System.currentTimeMillis());
            expedienteMap.put("pendienteSincronizar", false);

            db.collection("expedientes")
                    .document(String.valueOf(expediente.id))
                    .set(expedienteMap)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "✅ Expediente sincronizado con Firebase: " + expediente.id);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "❌ Error sincronizando expediente con Firebase: " + e.getMessage());
                    });
        }
    }
}