package com.example.medicontrolpro.ui.expediente;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.medicontrolpro.data.ExpedienteEntity;
import com.example.medicontrolpro.data.ExpedienteRepository;
import java.util.List;

public class ExpedienteViewModel extends AndroidViewModel {
    private ExpedienteRepository expedienteRepository;
    private LiveData<List<ExpedienteEntity>> allExpedientes;
    private MutableLiveData<String> mensajeSincronizacion = new MutableLiveData<>();

    public ExpedienteViewModel(Application application) {
        super(application);
        expedienteRepository = new ExpedienteRepository(application);
        allExpedientes = expedienteRepository.getAllExpedientes();
    }

    public LiveData<List<ExpedienteEntity>> getAllExpedientes() {
        return allExpedientes;
    }

    public LiveData<ExpedienteEntity> getExpedienteById(int id) {
        return expedienteRepository.getExpedienteById(id);
    }

    public LiveData<ExpedienteEntity> getExpedienteByCitaId(int citaId) {
        return expedienteRepository.getExpedienteByCitaId(citaId);
    }

    public void insert(ExpedienteEntity expediente) {
        expedienteRepository.insert(expediente);
    }

    public void update(ExpedienteEntity expediente) {
        expedienteRepository.update(expediente);
    }

    public void delete(ExpedienteEntity expediente) {
        expedienteRepository.delete(expediente);
    }

    public LiveData<List<ExpedienteEntity>> searchExpedientes(String query) {
        return expedienteRepository.searchExpedientes(query);
    }

    // MISMO PATRÓN QUE PERFIL: Métodos de sincronización
    public void sincronizarPendientes() {
        expedienteRepository.sincronizarPendientes();
        mensajeSincronizacion.setValue("🔄 Sincronizando expedientes pendientes...");
    }

    public LiveData<List<ExpedienteEntity>> getExpedientesPendientesSincronizacion() {
        return expedienteRepository.getExpedientesPendientesSincronizacion();
    }

    public LiveData<String> getMensajeSincronizacion() {
        return mensajeSincronizacion;
    }
}