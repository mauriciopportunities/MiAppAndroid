package com.example.medicontrolpro.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import androidx.annotation.NonNull;

import static androidx.room.ForeignKey.CASCADE;

@Entity(tableName = "expedientes",
        foreignKeys = @ForeignKey(entity = CitaEntity.class,
                parentColumns = "id",
                childColumns = "citaId",
                onDelete = CASCADE))
public class ExpedienteEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int citaId; // ID de la cita relacionada

    @NonNull
    public String doctor = "";

    @NonNull
    public String especialidad = "";

    @NonNull
    public String fechaCita = "";

    @NonNull
    public String diagnostico = "";

    @NonNull
    public String tratamiento = "";

    @NonNull
    public String medicamentos = "";

    @NonNull
    public String notas = "";

    @NonNull
    public String fechaCreacion = "";

    @NonNull
    public String fechaModificacion = "";

    // ✅ CAMPOS EXISTENTES de sincronización
    public boolean sincronizado = false;
    public Long ultimaActualizacion;
    public boolean pendienteSincronizar = true;

    // ✅ NUEVOS CAMPOS PROFESIONALES
    @NonNull
    public String paciente = ""; // ✅ NUEVO: Nombre del paciente

    @NonNull
    public String sintomas = ""; // ✅ NUEVO: Síntomas reportados

    @NonNull
    public String antecedentes = ""; // ✅ NUEVO: Antecedentes médicos

    @NonNull
    public String alergias = ""; // ✅ NUEVO: Alergias conocidas

    @NonNull
    public String signosVitales = ""; // ✅ NUEVO: TA: 120/80, FC: 75, Temp: 36.5

    @NonNull
    public String examenesSolicitados = ""; // ✅ NUEVO: Exámenes solicitados

    @NonNull
    public String resultadosExamenes = ""; // ✅ NUEVO: Resultados de exámenes

    @NonNull
    public String procedimientos = ""; // ✅ NUEVO: Procedimientos realizados

    @NonNull
    public String observaciones = ""; // ✅ NUEVO: Observaciones adicionales

    @NonNull
    public String recomendaciones = ""; // ✅ NUEVO: Recomendaciones médicas

    @NonNull
    public String proximaCita = ""; // ✅ NUEVO: Fecha próxima cita

    @NonNull
    public String archivosAdjuntos = ""; // ✅ NUEVO: Rutas de fotos/documentos

    @NonNull
    public String estado = "Activo"; // ✅ NUEVO: Activo, Cerrado, En Seguimiento

    public boolean requiereSeguimiento = false; // ✅ NUEVO: Si requiere seguimiento

    // Constructor por defecto
    public ExpedienteEntity() {
        this.ultimaActualizacion = System.currentTimeMillis();
    }

    // Constructor desde cita (ACTUALIZADO con nuevos campos)
    public ExpedienteEntity(CitaEntity cita) {
        this.citaId = cita.id;
        this.doctor = cita.doctor;
        this.especialidad = cita.especialidad;
        this.fechaCita = cita.fecha;
        this.paciente = "Paciente"; // ✅ NUEVO: Puedes obtenerlo de tu sistema
        this.diagnostico = "";
        this.tratamiento = "";
        this.medicamentos = "";
        this.sintomas = "";
        this.antecedentes = "";
        this.alergias = "";
        this.signosVitales = "";
        this.examenesSolicitados = "";
        this.resultadosExamenes = "";
        this.procedimientos = "";
        this.observaciones = "";
        this.recomendaciones = "";
        this.notas = "Cita completada: " + cita.motivo;
        this.proximaCita = "";
        this.archivosAdjuntos = "";
        this.estado = "Activo";
        this.requiereSeguimiento = false;
        this.fechaCreacion = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());
        this.fechaModificacion = this.fechaCreacion;
        this.ultimaActualizacion = System.currentTimeMillis();
        this.pendienteSincronizar = true;
    }

    // Getters y Setters existentes...
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCitaId() { return citaId; }
    public void setCitaId(int citaId) { this.citaId = citaId; }

    @NonNull
    public String getDoctor() { return doctor; }
    public void setDoctor(@NonNull String doctor) { this.doctor = doctor; }

    @NonNull
    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(@NonNull String especialidad) { this.especialidad = especialidad; }

    @NonNull
    public String getFechaCita() { return fechaCita; }
    public void setFechaCita(@NonNull String fechaCita) { this.fechaCita = fechaCita; }

    @NonNull
    public String getDiagnostico() { return diagnostico; }
    public void setDiagnostico(@NonNull String diagnostico) { this.diagnostico = diagnostico; }

    @NonNull
    public String getTratamiento() { return tratamiento; }
    public void setTratamiento(@NonNull String tratamiento) { this.tratamiento = tratamiento; }

    @NonNull
    public String getMedicamentos() { return medicamentos; }
    public void setMedicamentos(@NonNull String medicamentos) { this.medicamentos = medicamentos; }

    @NonNull
    public String getNotas() { return notas; }
    public void setNotas(@NonNull String notas) { this.notas = notas; }

    @NonNull
    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(@NonNull String fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    @NonNull
    public String getFechaModificacion() { return fechaModificacion; }
    public void setFechaModificacion(@NonNull String fechaModificacion) { this.fechaModificacion = fechaModificacion; }

    public boolean isSincronizado() { return sincronizado; }
    public void setSincronizado(boolean sincronizado) { this.sincronizado = sincronizado; }

    public Long getUltimaActualizacion() { return ultimaActualizacion; }
    public void setUltimaActualizacion(Long ultimaActualizacion) { this.ultimaActualizacion = ultimaActualizacion; }

    public boolean isPendienteSincronizar() { return pendienteSincronizar; }
    public void setPendienteSincronizar(boolean pendienteSincronizar) { this.pendienteSincronizar = pendienteSincronizar; }

    // ✅ NUEVOS Getters y Setters
    @NonNull
    public String getPaciente() { return paciente; }
    public void setPaciente(@NonNull String paciente) { this.paciente = paciente; }

    @NonNull
    public String getSintomas() { return sintomas; }
    public void setSintomas(@NonNull String sintomas) { this.sintomas = sintomas; }

    @NonNull
    public String getAntecedentes() { return antecedentes; }
    public void setAntecedentes(@NonNull String antecedentes) { this.antecedentes = antecedentes; }

    @NonNull
    public String getAlergias() { return alergias; }
    public void setAlergias(@NonNull String alergias) { this.alergias = alergias; }

    @NonNull
    public String getSignosVitales() { return signosVitales; }
    public void setSignosVitales(@NonNull String signosVitales) { this.signosVitales = signosVitales; }

    @NonNull
    public String getExamenesSolicitados() { return examenesSolicitados; }
    public void setExamenesSolicitados(@NonNull String examenesSolicitados) { this.examenesSolicitados = examenesSolicitados; }

    @NonNull
    public String getResultadosExamenes() { return resultadosExamenes; }
    public void setResultadosExamenes(@NonNull String resultadosExamenes) { this.resultadosExamenes = resultadosExamenes; }

    @NonNull
    public String getProcedimientos() { return procedimientos; }
    public void setProcedimientos(@NonNull String procedimientos) { this.procedimientos = procedimientos; }

    @NonNull
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(@NonNull String observaciones) { this.observaciones = observaciones; }

    @NonNull
    public String getRecomendaciones() { return recomendaciones; }
    public void setRecomendaciones(@NonNull String recomendaciones) { this.recomendaciones = recomendaciones; }

    @NonNull
    public String getProximaCita() { return proximaCita; }
    public void setProximaCita(@NonNull String proximaCita) { this.proximaCita = proximaCita; }

    @NonNull
    public String getArchivosAdjuntos() { return archivosAdjuntos; }
    public void setArchivosAdjuntos(@NonNull String archivosAdjuntos) { this.archivosAdjuntos = archivosAdjuntos; }

    @NonNull
    public String getEstado() { return estado; }
    public void setEstado(@NonNull String estado) { this.estado = estado; }

    public boolean isRequiereSeguimiento() { return requiereSeguimiento; }
    public void setRequiereSeguimiento(boolean requiereSeguimiento) { this.requiereSeguimiento = requiereSeguimiento; }
}