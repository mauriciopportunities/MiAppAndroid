package com.example.medicontrolpro.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface PacienteDao {

    @Insert
    void insert(PacienteEntity paciente);

    @Update
    void update(PacienteEntity paciente);

    @Delete
    void delete(PacienteEntity paciente);

    @Query("SELECT * FROM pacientes LIMIT 1")
    LiveData<PacienteEntity> getPaciente();

    @Query("SELECT COUNT(*) FROM pacientes")
    int count();

    // ✅ NUEVO: Obtener paciente pendiente de sincronización
    @Query("SELECT * FROM pacientes WHERE pendienteSincronizar = 1 LIMIT 1")
    LiveData<PacienteEntity> getPacientePendienteSincronizacion();

    // ✅ NUEVO: Obtener paciente pendiente de forma síncrona
    @Query("SELECT * FROM pacientes WHERE pendienteSincronizar = 1 LIMIT 1")
    PacienteEntity getPacientePendienteSincronizacionSync();

    // ✅ NUEVO: Método para actualizar estado de sincronización
    @Query("UPDATE pacientes SET sincronizado = :sincronizado, pendienteSincronizar = :pendienteSincronizar, ultimaActualizacion = :ultimaActualizacion WHERE id = :id")
    void actualizarEstadoSincronizacion(int id, boolean sincronizado, boolean pendienteSincronizar, Long ultimaActualizacion);
}