package com.jitu.medicsbiocare.ViewModel_Pack;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.jitu.medicsbiocare.Model_Pack.TourPlanModel;
import com.jitu.medicsbiocare.Repository_Pack.MTourRepository;

import java.util.List;

public class MTourViewModel extends ViewModel {

    private MTourRepository repository;

    private MutableLiveData<String> selectedDateQuery = new MutableLiveData<>();

    private LiveData<List<TourPlanModel>> listLiveData;


    public MTourViewModel(){
        repository = new MTourRepository();

        listLiveData = Transformations.switchMap(selectedDateQuery,dateKey ->
                repository.getMTourPlans(dateKey)
        );
    }



    public void setDateFilter(String date){
        selectedDateQuery.setValue(date);
    }


    public LiveData<List<TourPlanModel>> getMTourPlans(){
        return listLiveData;
    }






}
