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

public class DoctorRepository {
    private DoctorDao doctorDao;
    private LiveData<List<DoctorEntity>> allDoctores;
    private ExecutorService executorService;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private static final String TAG = "DoctorRepository";

    public DoctorRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        doctorDao = database.doctorDao();
        allDoctores = doctorDao.getAllDoctores();
        executorService = Executors.newSingleThreadExecutor();
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        Log.d(TAG, "DoctorRepository inicializado correctamente");
    }

    public LiveData<List<DoctorEntity>> getAllDoctores() {
        return allDoctores;
    }

    public LiveData<DoctorEntity> getDoctorById(int id) {
        return doctorDao.getDoctorById(id);
    }

    public LiveData<List<DoctorEntity>> getDoctoresFavoritos() {
        return doctorDao.getDoctoresFavoritos();
    }

    public void insert(DoctorEntity doctor) {
        executorService.execute(() -> {
            try {
                // ✅ CORREGIDO: Usar Long en lugar de Date
                doctor.sincronizado = false;
                doctor.pendienteSincronizar = true;
                doctor.ultimaActualizacion = System.currentTimeMillis();

                long id = doctorDao.insert(doctor);
                doctor.setId((int) id);
                Log.d(TAG, "✅ Doctor insertado localmente: " + doctor.nombre);

                // Luego sincronizar con Firebase
                sincronizarConFirebase(doctor);

            } catch (Exception e) {
                Log.e(TAG, "❌ Error insertando doctor: " + e.getMessage(), e);
            }
        });
    }

    public void update(DoctorEntity doctor) {
        executorService.execute(() -> {
            try {
                // ✅ CORREGIDO: Usar Long en lugar de Date
                doctor.sincronizado = false;
                doctor.pendienteSincronizar = true;
                doctor.ultimaActualizacion = System.currentTimeMillis();

                doctorDao.update(doctor);
                Log.d(TAG, "✅ Doctor actualizado localmente: " + doctor.id);

                // Luego sincronizar con Firebase
                sincronizarConFirebase(doctor);

            } catch (Exception e) {
                Log.e(TAG, "❌ Error actualizando doctor: " + e.getMessage(), e);
            }
        });
    }

    public void updateFavorito(int id, boolean esFavorito) {
        executorService.execute(() -> {
            try {
                // ✅ MEJORADO: Usar método directo sin necesidad de obtener el objeto completo
                long timestamp = System.currentTimeMillis();
                doctorDao.updateFavoritoDirecto(id, esFavorito, timestamp);
                Log.d(TAG, "✅ Favorito actualizado directamente: " + id + " -> " + esFavorito);

                // Si necesitas sincronizar, obtén el doctor después de actualizar
                DoctorEntity doctor = doctorDao.getDoctorByIdSync(id);
                if (doctor != null) {
                    sincronizarConFirebase(doctor);
                } else {
                    Log.w(TAG, "⚠️ Doctor no encontrado para sincronizar favorito: " + id);
                }

            } catch (Exception e) {
                Log.e(TAG, "❌ Error actualizando favorito: " + e.getMessage(), e);
            }
        });
    }

    // MISMO PATRÓN QUE CITA: Sincronizar con Firebase
    private void sincronizarConFirebase(DoctorEntity doctor) {
        if (auth.getCurrentUser() != null) {
            Map<String, Object> doctorMap = new HashMap<>();
            doctorMap.put("id", doctor.id);
            doctorMap.put("nombre", doctor.nombre);
            doctorMap.put("especialidad", doctor.especialidad);
            doctorMap.put("telefono", doctor.telefono);
            doctorMap.put("email", doctor.email);
            doctorMap.put("direccion", doctor.direccion);
            doctorMap.put("horarios", doctor.horarios);
            doctorMap.put("fotoPath", doctor.fotoPath);
            doctorMap.put("esFavorito", doctor.esFavorito);
            doctorMap.put("calificacion", doctor.calificacion);
            doctorMap.put("notas", doctor.notas); // ✅ CORREGIDO: notasPaciente → notas
            doctorMap.put("fechaCreacion", doctor.fechaCreacion);
            doctorMap.put("sincronizado", true);
            doctorMap.put("ultimaActualizacion", System.currentTimeMillis()); // ✅ CORREGIDO
            doctorMap.put("pendienteSincronizar", false);

            db.collection("doctores")
                    .document(String.valueOf(doctor.id))
                    .set(doctorMap)
                    .addOnSuccessListener(aVoid -> {
                        // MISMO PATRÓN: Marcar como sincronizado en Room
                        executorService.execute(() -> {
                            // ✅ CORREGIDO: Actualizar con Long
                            doctorDao.actualizarEstadoSincronizacion(
                                    doctor.id,
                                    true,
                                    false,
                                    System.currentTimeMillis()
                            );
                            Log.d(TAG, "✅ Doctor sincronizado con Firebase: " + doctor.id);
                        });
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "❌ Error sincronizando doctor con Firebase: " + e.getMessage());
                    });
        }
    }

    // MISMO PATRÓN: Obtener pendientes de sincronización
    public LiveData<List<DoctorEntity>> getDoctoresPendientesSincronizacion() {
        return doctorDao.getDoctoresPendientesSincronizacion();
    }

    // MISMO PATRÓN: Sincronizar todos los pendientes
    public void sincronizarPendientes() {
        executorService.execute(() -> {
            List<DoctorEntity> pendientes = doctorDao.getListaDoctoresPendientesSincronizacion();
            Log.d(TAG, "🔄 Sincronizando " + pendientes.size() + " doctores pendientes");

            for (DoctorEntity doctor : pendientes) {
                sincronizarConFirebase(doctor);
            }
        });
    }

    public void delete(DoctorEntity doctor) {
        executorService.execute(() -> {
            try {
                doctorDao.delete(doctor);
                Log.d(TAG, "✅ Doctor eliminado: " + doctor.id);

                // También eliminar de Firebase si está sincronizado
                if (auth.getCurrentUser() != null) {
                    db.collection("doctores").document(String.valueOf(doctor.id)).delete();
                }
            } catch (Exception e) {
                Log.e(TAG, "❌ Error eliminando doctor: " + e.getMessage(), e);
            }
        });
    }

    public LiveData<List<DoctorEntity>> searchDoctores(String query) {
        return doctorDao.searchDoctores(query);
    }

    public LiveData<List<DoctorEntity>> getDoctoresByEspecialidad(String especialidad) {
        return doctorDao.getDoctoresByEspecialidad(especialidad);
    }

    // ✅ NUEVO: Método para sincronizar desde Firebase
    public void sincronizarDesdeFirebase() {
        if (auth.getCurrentUser() != null) {
            db.collection("doctores")
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        executorService.execute(() -> {
                            for (var document : queryDocumentSnapshots.getDocuments()) {
                                DoctorEntity doctor = new DoctorEntity();
                                doctor.id = document.getLong("id").intValue();
                                doctor.nombre = document.getString("nombre");
                                doctor.especialidad = document.getString("especialidad");
                                doctor.telefono = document.getString("telefono");
                                doctor.email = document.getString("email");
                                doctor.direccion = document.getString("direccion");
                                doctor.horarios = document.getString("horarios");
                                doctor.fotoPath = document.getString("fotoPath");
                                doctor.esFavorito = Boolean.TRUE.equals(document.getBoolean("esFavorito"));
                                doctor.calificacion = document.getDouble("calificacion") != null ?
                                        document.getDouble("calificacion").floatValue() : 0.0f;
                                doctor.notas = document.getString("notas"); // ✅ CORREGIDO: notasPaciente → notas
                                doctor.fechaCreacion = document.getLong("fechaCreacion");
                                doctor.sincronizado = true;
                                doctor.pendienteSincronizar = false;
                                doctor.ultimaActualizacion = document.getLong("ultimaActualizacion"); // ✅ CORREGIDO

                                doctorDao.insert(doctor);
                            }
                            Log.d(TAG, "✅ Doctores sincronizados desde Firebase");
                        });
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "❌ Error sincronizando doctores desde Firebase: " + e.getMessage());
                    });
        }
    }
}