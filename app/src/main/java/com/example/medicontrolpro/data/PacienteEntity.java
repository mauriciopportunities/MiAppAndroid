package com.example.medicontrolpro.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "pacientes")
public class PacienteEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String nombreCompleto;
    public String email;
    public String fechaNacimiento;
    public String genero;
    public String telefono;
    public String direccion;
    public String tipoSangre;
    public String alergias;
    public String condicionesMedicas;
    public String medicamentos;
    public String fotoPath;
    public String fechaCreacion;
    public String fechaActualizacion;

    // ✅ AGREGADO: Campos de sincronización (MISMO PATRÓN QUE LAS OTRAS ENTIDADES)
    public boolean sincronizado = false;
    public Long ultimaActualizacion; // ✅ USANDO Long EN LUGAR DE Date
    public boolean pendienteSincronizar = true;

    public PacienteEntity() {
        this.fechaCreacion = java.time.LocalDateTime.now().toString();
        this.fechaActualizacion = java.time.LocalDateTime.now().toString();
        this.ultimaActualizacion = System.currentTimeMillis(); // ✅ INICIALIZADO
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(String fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getTipoSangre() { return tipoSangre; }
    public void setTipoSangre(String tipoSangre) { this.tipoSangre = tipoSangre; }

    public String getAlergias() { return alergias; }
    public void setAlergias(String alergias) { this.alergias = alergias; }

    public String getCondicionesMedicas() { return condicionesMedicas; }
    public void setCondicionesMedicas(String condicionesMedicas) { this.condicionesMedicas = condicionesMedicas; }

    public String getMedicamentos() { return medicamentos; }
    public void setMedicamentos(String medicamentos) { this.medicamentos = medicamentos; }

    public String getFotoPath() { return fotoPath; }
    public void setFotoPath(String fotoPath) { this.fotoPath = fotoPath; }

    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public String getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(String fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    // ✅ AGREGADO: Getters y Setters para sincronización
    public boolean isSincronizado() { return sincronizado; }
    public void setSincronizado(boolean sincronizado) { this.sincronizado = sincronizado; }

    public Long getUltimaActualizacion() { return ultimaActualizacion; }
    public void setUltimaActualizacion(Long ultimaActualizacion) { this.ultimaActualizacion = ultimaActualizacion; }

    public boolean isPendienteSincronizar() { return pendienteSincronizar; }
    public void setPendienteSincronizar(boolean pendienteSincronizar) { this.pendienteSincronizar = pendienteSincronizar; }
}