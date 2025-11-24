package com.example.medicontrolpro.data;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UsuarioRepository {

    private UsuarioDao usuarioDao;
    private LiveData<List<UsuarioEntity>> allUsuarios;
    private ExecutorService executorService;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private static final String TAG = "UsuarioRepository";

    public UsuarioRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        usuarioDao = database.usuarioDao();
        allUsuarios = usuarioDao.getAllUsuarios();
        executorService = Executors.newSingleThreadExecutor();
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        Log.d(TAG, "UsuarioRepository inicializado correctamente");
    }

    public LiveData<List<UsuarioEntity>> getAllUsuarios() {
        return allUsuarios;
    }

    public LiveData<UsuarioEntity> getUsuarioByEmail(String email) {
        Log.d(TAG, "🔍 Buscando usuario por email (async): " + email);

        MutableLiveData<UsuarioEntity> result = new MutableLiveData<>();

        executorService.execute(() -> {
            try {
                UsuarioEntity usuario = usuarioDao.getUsuarioByEmail(email);

                if (usuario != null) {
                    Log.d(TAG, "✅ Usuario encontrado (async): " + usuario.email);
                    Log.d(TAG, "   - Foto: " + usuario.fotoPerfil);
                } else {
                    Log.w(TAG, "⚠️ Usuario NO encontrado (async), creando: " + email);

                    // Crear usuario básico si no existe
                    UsuarioEntity nuevoUsuario = new UsuarioEntity();
                    nuevoUsuario.email = email;
                    nuevoUsuario.nombreCompleto = "Usuario";
                    nuevoUsuario.sincronizado = false;
                    nuevoUsuario.fotoPerfil = ""; // ✅ INICIALIZAR FOTO
                    nuevoUsuario.ultimaActualizacion = System.currentTimeMillis(); // ✅ AGREGADO
                    nuevoUsuario.pendienteSincronizar = true; // ✅ AGREGADO

                    usuarioDao.insert(nuevoUsuario);
                    Log.d(TAG, "✅ Nuevo usuario creado (async): " + email);

                    // Obtener el usuario recién creado
                    usuario = usuarioDao.getUsuarioByEmail(email);
                }

                result.postValue(usuario);

            } catch (Exception e) {
                Log.e(TAG, "❌ ERROR en getUsuarioByEmail (async): " + e.getMessage());
                result.postValue(null);
            }
        });

        return result;
    }

    // ✅✅✅ MÉTODO CRÍTICO CORREGIDO - SÍNCRONO CON CREACIÓN DE USUARIO
    public UsuarioEntity getUsuarioByEmailSync(String email) {
        try {
            Log.d(TAG, "🔍 Búsqueda síncrona para: " + email);

            UsuarioEntity usuario = usuarioDao.getUsuarioByEmail(email);

            if (usuario != null) {
                Log.d(TAG, "✅ Usuario encontrado (sync): " + usuario.email);
                Log.d(TAG, "   - Foto: " + usuario.fotoPerfil);
                return usuario;
            } else {
                Log.w(TAG, "⚠️ Usuario NO encontrado (sync), creando: " + email);

                // ✅✅✅ CREAR USUARIO SI NO EXISTE
                UsuarioEntity nuevoUsuario = new UsuarioEntity();
                nuevoUsuario.email = email;
                nuevoUsuario.nombreCompleto = "Usuario";
                nuevoUsuario.sincronizado = false;
                nuevoUsuario.fotoPerfil = ""; // ✅ INICIALIZAR FOTO
                nuevoUsuario.ultimaActualizacion = System.currentTimeMillis(); // ✅ AGREGADO
                nuevoUsuario.pendienteSincronizar = true; // ✅ AGREGADO

                usuarioDao.insert(nuevoUsuario);
                Log.d(TAG, "✅ Nuevo usuario creado (sync): " + email);

                // ✅ Obtener el usuario recién creado
                return usuarioDao.getUsuarioByEmail(email);
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ ERROR en búsqueda síncrona: " + e.getMessage());
            return null;
        }
    }

    public void insert(UsuarioEntity usuario) {
        executorService.execute(() -> {
            try {
                // ✅ AGREGADO: Campos de sincronización
                usuario.sincronizado = false;
                usuario.pendienteSincronizar = true;
                usuario.ultimaActualizacion = System.currentTimeMillis();

                usuarioDao.insert(usuario);
                Log.d(TAG, "✅ Usuario insertado: " + usuario.email);
                Log.d(TAG, "   - Foto: " + usuario.fotoPerfil);

                // Luego sincronizar con Firebase
                sincronizarConFirebase(usuario);

            } catch (Exception e) {
                Log.e(TAG, "❌ Error insertando usuario: " + e.getMessage());
            }
        });
    }

    // ✅✅✅ MÉTODO ACTUALIZADO - INCLUYE fotoPerfil Y CAMPOS DE SINCRONIZACIÓN
    public void actualizarPerfil(UsuarioEntity usuario) {
        executorService.execute(() -> {
            try {
                // ✅ AGREGADO: Campos de sincronización
                usuario.sincronizado = false;
                usuario.pendienteSincronizar = true;
                usuario.ultimaActualizacion = System.currentTimeMillis();

                // ✅ ORDEN CORRECTO SEGÚN EL DAO ACTUALIZADO
                usuarioDao.actualizarPerfil(
                        usuario.nombreCompleto,        // 1. nombreCompleto
                        usuario.telefono,              // 2. telefono
                        usuario.direccion,             // 3. direccion
                        usuario.tipoSangre,            // 4. tipoSangre
                        usuario.fechaNacimiento,       // 5. fechaNacimiento
                        usuario.genero,                // 6. genero
                        usuario.alergias,              // 7. alergias
                        usuario.condicionesMedicas,    // 8. condicionesMedicas
                        usuario.medicamentosActuales,  // 9. medicamentosActuales
                        usuario.fotoPerfil,            // 10. fotoPerfil ✅ NUEVO PARÁMETRO
                        usuario.sincronizado,          // 11. sincronizado
                        usuario.ultimaActualizacion,   // 12. ultimaActualizacion ✅ NUEVO
                        usuario.pendienteSincronizar,  // 13. pendienteSincronizar ✅ NUEVO
                        usuario.email                  // 14. email
                );
                Log.d(TAG, "✅✅✅ PERFIL ACTUALIZADO CORRECTAMENTE: " + usuario.email);
                Log.d(TAG, "   - Nombre: " + usuario.nombreCompleto);
                Log.d(TAG, "   - Teléfono: " + usuario.telefono);
                Log.d(TAG, "   - Dirección: " + usuario.direccion);
                Log.d(TAG, "   - Foto: " + usuario.fotoPerfil); // ✅ LOG DE LA FOTO

                // Luego sincronizar con Firebase
                sincronizarConFirebase(usuario);

            } catch (Exception e) {
                Log.e(TAG, "❌❌❌ ERROR actualizando perfil: " + e.getMessage());
            }
        });
    }

    // MISMO PATRÓN QUE LAS OTRAS ENTIDADES: Sincronizar con Firebase
    private void sincronizarConFirebase(UsuarioEntity usuario) {
        if (auth.getCurrentUser() != null) {
            Map<String, Object> usuarioMap = new HashMap<>();
            usuarioMap.put("email", usuario.email);
            usuarioMap.put("nombreCompleto", usuario.nombreCompleto);
            usuarioMap.put("password", usuario.password);
            usuarioMap.put("telefono", usuario.telefono);
            usuarioMap.put("direccion", usuario.direccion);
            usuarioMap.put("tipoSangre", usuario.tipoSangre);
            usuarioMap.put("fechaNacimiento", usuario.fechaNacimiento);
            usuarioMap.put("genero", usuario.genero);
            usuarioMap.put("alergias", usuario.alergias);
            usuarioMap.put("condicionesMedicas", usuario.condicionesMedicas);
            usuarioMap.put("medicamentosActuales", usuario.medicamentosActuales);
            usuarioMap.put("fotoPerfil", usuario.fotoPerfil);
            usuarioMap.put("sincronizado", true);
            usuarioMap.put("ultimaActualizacion", System.currentTimeMillis()); // ✅ CORREGIDO
            usuarioMap.put("pendienteSincronizar", false);

            db.collection("usuarios")
                    .document(usuario.email)
                    .set(usuarioMap)
                    .addOnSuccessListener(aVoid -> {
                        // MISMO PATRÓN: Marcar como sincronizado en Room
                        executorService.execute(() -> {
                            // ✅ CORREGIDO: Actualizar con Long
                            usuarioDao.actualizarEstadoSincronizacion(
                                    usuario.email,
                                    true,
                                    false,
                                    System.currentTimeMillis()
                            );
                            Log.d(TAG, "✅ Usuario sincronizado con Firebase: " + usuario.email);
                        });
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "❌ Error sincronizando usuario con Firebase: " + e.getMessage());
                    });
        }
    }

    // MISMO PATRÓN: Obtener pendientes de sincronización
    public LiveData<List<UsuarioEntity>> getUsuariosPendientesSincronizacion() {
        return usuarioDao.getUsuariosPendientesSincronizacion();
    }

    // MISMO PATRÓN: Sincronizar todos los pendientes
    public void sincronizarPendientes() {
        executorService.execute(() -> {
            List<UsuarioEntity> pendientes = usuarioDao.getListaUsuariosPendientesSincronizacion();
            Log.d(TAG, "🔄 Sincronizando " + pendientes.size() + " usuarios pendientes");

            for (UsuarioEntity usuario : pendientes) {
                sincronizarConFirebase(usuario);
            }
        });
    }

    // ✅ NUEVO: Método para sincronizar desde Firebase
    public void sincronizarDesdeFirebase() {
        if (auth.getCurrentUser() != null) {
            db.collection("usuarios")
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        executorService.execute(() -> {
                            for (var document : queryDocumentSnapshots.getDocuments()) {
                                UsuarioEntity usuario = new UsuarioEntity();
                                usuario.email = document.getString("email");
                                usuario.nombreCompleto = document.getString("nombreCompleto");
                                usuario.password = document.getString("password");
                                usuario.telefono = document.getString("telefono");
                                usuario.direccion = document.getString("direccion");
                                usuario.tipoSangre = document.getString("tipoSangre");
                                usuario.fechaNacimiento = document.getString("fechaNacimiento");
                                usuario.genero = document.getString("genero");
                                usuario.alergias = document.getString("alergias");
                                usuario.condicionesMedicas = document.getString("condicionesMedicas");
                                usuario.medicamentosActuales = document.getString("medicamentosActuales");
                                usuario.fotoPerfil = document.getString("fotoPerfil");
                                usuario.sincronizado = true;
                                usuario.pendienteSincronizar = false;
                                usuario.ultimaActualizacion = document.getLong("ultimaActualizacion"); // ✅ CORREGIDO

                                usuarioDao.insert(usuario);
                            }
                            Log.d(TAG, "✅ Usuarios sincronizados desde Firebase");
                        });
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "❌ Error sincronizando usuarios desde Firebase: " + e.getMessage());
                    });
        }
    }

    // Método delete corregido
    public void delete(UsuarioEntity usuario) {
        executorService.execute(() -> {
            try {
                usuarioDao.delete(usuario);
                Log.d(TAG, "✅ Usuario eliminado: " + usuario.email);

                // También eliminar de Firebase si está sincronizado
                if (auth.getCurrentUser() != null) {
                    db.collection("usuarios").document(usuario.email).delete();
                }
            } catch (Exception e) {
                Log.e(TAG, "❌ Error eliminando usuario: " + e.getMessage());
            }
        });
    }

    public void deleteAll() {
        executorService.execute(() -> {
            try {
                usuarioDao.deleteAll();
                Log.d(TAG, "✅ Todos los usuarios eliminados");
            } catch (Exception e) {
                Log.e(TAG, "❌ Error eliminando todos los usuarios: " + e.getMessage());
            }
        });
    }
}