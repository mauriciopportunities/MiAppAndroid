package com.example.medicontrolpro.ui.doctores;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.medicontrolpro.data.DoctorEntity;
import com.example.medicontrolpro.data.DoctorRepository;
import java.util.List;

public class DoctoresViewModel extends AndroidViewModel {
    private DoctorRepository doctorRepository;
    private LiveData<List<DoctorEntity>> allDoctores;
    private MutableLiveData<String> mensajeSincronizacion = new MutableLiveData<>();

    public DoctoresViewModel(Application application) {
        super(application);
        doctorRepository = new DoctorRepository(application);
        allDoctores = doctorRepository.getAllDoctores();
    }

    public LiveData<List<DoctorEntity>> getAllDoctores() {
        return allDoctores;
    }

    public LiveData<DoctorEntity> getDoctorById(int id) {
        return doctorRepository.getDoctorById(id);
    }

    public LiveData<List<DoctorEntity>> getDoctoresFavoritos() {
        return doctorRepository.getDoctoresFavoritos();
    }

    public void insert(DoctorEntity doctor) {
        doctorRepository.insert(doctor);
    }

    public void update(DoctorEntity doctor) {
        doctorRepository.update(doctor);
    }

    public void updateFavorito(int id, boolean esFavorito) {
        doctorRepository.updateFavorito(id, esFavorito);
    }

    public void delete(DoctorEntity doctor) {
        doctorRepository.delete(doctor);
    }

    public LiveData<List<DoctorEntity>> searchDoctores(String query) {
        return doctorRepository.searchDoctores(query);
    }

    // MISMO PATRÓN QUE PERFIL: Métodos de sincronización
    public void sincronizarPendientes() {
        doctorRepository.sincronizarPendientes();
        mensajeSincronizacion.setValue("🔄 Sincronizando doctores pendientes...");
    }

    public LiveData<List<DoctorEntity>> getDoctoresPendientesSincronizacion() {
        return doctorRepository.getDoctoresPendientesSincronizacion();
    }

    public LiveData<String> getMensajeSincronizacion() {
        return mensajeSincronizacion;
    }
}