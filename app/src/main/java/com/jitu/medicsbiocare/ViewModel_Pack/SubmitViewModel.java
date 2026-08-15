package com.jitu.medicsbiocare.ViewModel_Pack;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.jitu.medicsbiocare.Model_Pack.DoctorVisitModel;
import com.jitu.medicsbiocare.Repository_Pack.SubmitRepository;

import java.util.ArrayList;
import java.util.List;

public class SubmitViewModel extends ViewModel {

    private final SubmitRepository repository;
    private final MutableLiveData<String> dateKey = new MutableLiveData<>();
    private final LiveData<List<DoctorVisitModel>> doctorVisitModels;
    String userId = "";

    public SubmitViewModel(){

        repository = new SubmitRepository();
        doctorVisitModels = Transformations.switchMap(dateKey, date->
                repository.getSubmitDoctorData(userId,date));

    }


    public void setUserId(String userId){
        this.userId = userId;
    }
    public void setDateKey(String date){
        dateKey.setValue(date);
    }


    public LiveData<List<DoctorVisitModel>> getDoctorVisitModels(){
        return doctorVisitModels;
    }



}
