package com.jitu.medicsbiocare.ViewModel_Pack;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.jitu.medicsbiocare.Model_Pack.TourPlanModel;
import com.jitu.medicsbiocare.Repository_Pack.ApproveRepository;

import java.util.List;

public class ApproveViewModel extends ViewModel {

    private ApproveRepository repository;
    private LiveData<List<TourPlanModel>> pendingPlansLive;


    public ApproveViewModel(){
        repository = new ApproveRepository();
        pendingPlansLive = repository.getPendingTour();
    }



    public LiveData<List<TourPlanModel>> getPendingTour(){
        return repository.getPendingTour();
    }





}
