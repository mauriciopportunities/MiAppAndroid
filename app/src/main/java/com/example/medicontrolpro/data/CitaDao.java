package com.example.medicontrolpro.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface CitaDao {
    // ✅ CORREGIDO: Cambiar void por long para obtener el ID asignado
    @Insert
    long insert(CitaEntity cita);

    @Update
    void update(CitaEntity cita);

    @Query("SELECT * FROM citas WHERE id = :id")
    LiveData<CitaEntity> getCitaById(int id);

    @Query("SELECT * FROM citas ORDER BY fechaTimestamp DESC")
    LiveData<List<CitaEntity>> getAllCitas();

    // MISMO PATRÓN QUE USUARIO - Para sincronización
    @Query("SELECT * FROM citas WHERE pendienteSincronizar = 1")
    LiveData<List<CitaEntity>> getCitasPendientesSincronizacion();

    @Query("SELECT * FROM citas WHERE pendienteSincronizar = 1")
    List<CitaEntity> getListaCitasPendientesSincronizacion();

    @Query("DELETE FROM citas WHERE id = :id")
    void delete(int id);

    // ✅ ACTUALIZADO: Incluir timestamp para sincronización
    @Query("UPDATE citas SET sincronizado = :sincronizado, pendienteSincronizar = :pendiente, ultimaActualizacion = :ultimaActualizacion WHERE id = :id")
    void actualizarEstadoSincronizacion(int id, boolean sincronizado, boolean pendiente, Long ultimaActualizacion);

    // Query existente que probablemente ya tienes
    @Query("SELECT * FROM citas WHERE fecha = :fecha ORDER BY hora ASC")
    LiveData<List<CitaEntity>> getCitasPorFecha(String fecha);
}