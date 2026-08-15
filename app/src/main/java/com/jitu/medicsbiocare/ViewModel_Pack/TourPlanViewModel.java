package com.jitu.medicsbiocare.ViewModel_Pack;

import androidx.lifecycle.ViewModel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.jitu.medicsbiocare.Model_Pack.TourPlanModel;
import com.jitu.medicsbiocare.Repository_Pack.TourPlanRepository;

import java.util.List;

public class TourPlanViewModel extends ViewModel {

    private final TourPlanRepository repository;
    private final MutableLiveData<String> selectedDateQuery = new MutableLiveData<>();
    private final LiveData<List<TourPlanModel>> tourPlansList;
    private String currentUserId = "";



    public TourPlanViewModel() {
        repository = new TourPlanRepository();

        tourPlansList = Transformations.switchMap(selectedDateQuery, date ->
                repository.getTourPlansByDate(currentUserId, date)
        );
    }



    public void setUserId(String userId) {
        this.currentUserId = userId;
    }


    public void setDateFilter(String dateString) {
        selectedDateQuery.setValue(dateString);
    }


    public LiveData<List<TourPlanModel>> getTourPlans() {
        return tourPlansList;
    }
}