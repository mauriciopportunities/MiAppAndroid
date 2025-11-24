package com.example.medicontrolpro.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface DoctorDao {

    @Insert
    long insert(DoctorEntity doctor);

    @Update
    void update(DoctorEntity doctor);

    @Delete
    void delete(DoctorEntity doctor);

    @Query("SELECT * FROM doctores WHERE id = :id")
    LiveData<DoctorEntity> getDoctorById(int id);

    // ✅ NUEVO: Método síncrono para obtener doctor por ID
    @Query("SELECT * FROM doctores WHERE id = :id")
    DoctorEntity getDoctorByIdSync(int id);

    @Query("SELECT * FROM doctores ORDER BY nombre ASC")
    LiveData<List<DoctorEntity>> getAllDoctores();

    @Query("SELECT * FROM doctores WHERE esFavorito = 1 ORDER BY nombre ASC")
    LiveData<List<DoctorEntity>> getDoctoresFavoritos();

    @Query("SELECT * FROM doctores WHERE pendienteSincronizar = 1")
    LiveData<List<DoctorEntity>> getDoctoresPendientesSincronizacion();

    // ✅ NUEVO: Método síncrono para obtener lista de doctores pendientes
    @Query("SELECT * FROM doctores WHERE pendienteSincronizar = 1")
    List<DoctorEntity> getListaDoctoresPendientesSincronizacion();

    @Query("UPDATE doctores SET esFavorito = :esFavorito WHERE id = :id")
    void updateFavorito(int id, boolean esFavorito);

    // ✅ ACTUALIZADO: Incluir timestamp para sincronización
    @Query("UPDATE doctores SET sincronizado = :sincronizado, pendienteSincronizar = :pendienteSincronizar, ultimaActualizacion = :ultimaActualizacion WHERE id = :id")
    void actualizarEstadoSincronizacion(int id, boolean sincronizado, boolean pendienteSincronizar, Long ultimaActualizacion);

    @Query("SELECT * FROM doctores WHERE nombre LIKE '%' || :query || '%' OR especialidad LIKE '%' || :query || '%' OR telefono LIKE '%' || :query || '%'")
    LiveData<List<DoctorEntity>> searchDoctores(String query);

    @Query("SELECT * FROM doctores WHERE especialidad = :especialidad ORDER BY nombre ASC")
    LiveData<List<DoctorEntity>> getDoctoresByEspecialidad(String especialidad);
}