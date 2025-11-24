package com.example.medicontrolpro.ui.citas;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.medicontrolpro.data.CitaEntity;
import com.example.medicontrolpro.data.CitaRepository;
import java.util.List;

public class CitasViewModel extends AndroidViewModel {
    private CitaRepository citaRepository;
    private LiveData<List<CitaEntity>> allCitas;
    private MutableLiveData<String> mensajeSincronizacion = new MutableLiveData<>();

    public CitasViewModel(Application application) {
        super(application);
        citaRepository = new CitaRepository(application);
        allCitas = citaRepository.getAllCitas();
    }

    public LiveData<List<CitaEntity>> getAllCitas() {
        return allCitas;
    }

    public void insert(CitaEntity cita) {
        citaRepository.insert(cita);
    }

    public void update(CitaEntity cita) {
        citaRepository.update(cita);
    }

    // ✅ MANTENER: Método delete por ID
    public void delete(int id) {
        citaRepository.delete(id);
    }

    // ✅ NUEVO: Método delete que recibe CitaEntity
    public void delete(CitaEntity cita) {
        citaRepository.delete(cita.getId());
    }

    // MISMO PATRÓN QUE PERFIL: Métodos de sincronización
    public void sincronizarPendientes() {
        citaRepository.sincronizarPendientes();
        mensajeSincronizacion.setValue("🔄 Sincronizando citas pendientes...");
    }

    public LiveData<List<CitaEntity>> getCitasPendientesSincronizacion() {
        return citaRepository.getCitasPendientesSincronizacion();
    }

    public LiveData<String> getMensajeSincronizacion() {
        return mensajeSincronizacion;
    }


    public void crearExpedienteDesdeCita(CitaEntity cita) {
        citaRepository.crearExpedienteDesdeCita(cita);
    }
}