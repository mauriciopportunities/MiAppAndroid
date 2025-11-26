package com.example.medicontrolpro.ui.doctores;

import android.app.Application;
import android.util.Log;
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

    private static final String TAG = "DoctoresViewModel";

    public DoctoresViewModel(Application application) {
        super(application);
        try {
            doctorRepository = new DoctorRepository(application);
            allDoctores = doctorRepository.getAllDoctores();
            Log.d(TAG, "✅ ViewModel inicializado correctamente");
        } catch (Exception e) {
            Log.e(TAG, "❌ Error inicializando ViewModel: " + e.getMessage(), e);
            // Inicializar con valores por defecto para evitar crash
            allDoctores = new MutableLiveData<List<DoctorEntity>>();
        }
    }

    public LiveData<List<DoctorEntity>> getAllDoctores() {
        if (allDoctores == null) {
            Log.w(TAG, "⚠️ allDoctores es NULL, retornando LiveData vacío");
            return new MutableLiveData<List<DoctorEntity>>();
        }
        return allDoctores;
    }

    public LiveData<DoctorEntity> getDoctorById(int id) {
        try {
            return doctorRepository.getDoctorById(id);
        } catch (Exception e) {
            Log.e(TAG, "❌ Error obteniendo doctor por ID: " + e.getMessage());
            return new MutableLiveData<DoctorEntity>();
        }
    }

    public LiveData<List<DoctorEntity>> getDoctoresFavoritos() {
        try {
            return doctorRepository.getDoctoresFavoritos();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error obteniendo favoritos: " + e.getMessage());
            return new MutableLiveData<List<DoctorEntity>>();
        }
    }

    public void insert(DoctorEntity doctor) {
        try {
            doctorRepository.insert(doctor);
        } catch (Exception e) {
            Log.e(TAG, "❌ Error insertando doctor: " + e.getMessage(), e);
        }
    }

    public void update(DoctorEntity doctor) {
        try {
            doctorRepository.update(doctor);
        } catch (Exception e) {
            Log.e(TAG, "❌ Error actualizando doctor: " + e.getMessage(), e);
        }
    }

    public void updateFavorito(int id, boolean esFavorito) {
        try {
            doctorRepository.updateFavorito(id, esFavorito);
        } catch (Exception e) {
            Log.e(TAG, "❌ Error actualizando favorito: " + e.getMessage(), e);
        }
    }

    public void delete(DoctorEntity doctor) {
        try {
            doctorRepository.delete(doctor);
        } catch (Exception e) {
            Log.e(TAG, "❌ Error eliminando doctor: " + e.getMessage(), e);
        }
    }

    public LiveData<List<DoctorEntity>> searchDoctores(String query) {
        try {
            return doctorRepository.searchDoctores(query);
        } catch (Exception e) {
            Log.e(TAG, "❌ Error buscando doctores: " + e.getMessage());
            return new MutableLiveData<List<DoctorEntity>>();
        }
    }

    // MISMO PATRÓN QUE PERFIL: Métodos de sincronización
    public void sincronizarPendientes() {
        try {
            doctorRepository.sincronizarPendientes();
            mensajeSincronizacion.setValue("🔄 Sincronizando doctores pendientes...");
        } catch (Exception e) {
            Log.e(TAG, "❌ Error sincronizando: " + e.getMessage());
            mensajeSincronizacion.setValue("❌ Error sincronizando doctores");
        }
    }

    public LiveData<List<DoctorEntity>> getDoctoresPendientesSincronizacion() {
        try {
            return doctorRepository.getDoctoresPendientesSincronizacion();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error obteniendo pendientes: " + e.getMessage());
            return new MutableLiveData<List<DoctorEntity>>();
        }
    }

    public LiveData<String> getMensajeSincronizacion() {
        return mensajeSincronizacion;
    }
}