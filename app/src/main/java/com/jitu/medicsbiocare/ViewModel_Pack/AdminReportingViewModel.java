package com.jitu.medicsbiocare.ViewModel_Pack;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.jitu.medicsbiocare.Adapter_Pack.ReportingAdapter;
import com.jitu.medicsbiocare.Model_Pack.DoctorVisitModel;
import com.jitu.medicsbiocare.Model_Pack.OrderHistoryModel;
import com.jitu.medicsbiocare.Model_Pack.UserModel;
import com.jitu.medicsbiocare.Repository_Pack.AdminReportingRepository;

import java.util.List;

public class AdminReportingViewModel extends ViewModel {

    private  AdminReportingRepository repository;
    private MutableLiveData<Boolean> loadTrigger = new MutableLiveData<>();
    private LiveData<List<UserModel>> mrList;



    private MutableLiveData<String> filterTigger = new MutableLiveData<>();
    private LiveData<List<DoctorVisitModel>> doctorList;




    private final MutableLiveData<List<OrderHistoryModel>> pagedOrdersResult = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLastPageLive = new MutableLiveData<>();
    private final MutableLiveData<String> errorLive = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoadingLive = new MutableLiveData<>();





    private final MutableLiveData<Double> globalTotalSalesLive = new MutableLiveData<>();
    private final MutableLiveData<Integer> globalPendingMemosLive = new MutableLiveData<>();
    private final MutableLiveData<Integer> totalMrCountLive = new MutableLiveData<>();




    String mrId = "ALL_MR";
    String date = "";
    private String lastOrderId = "";
    private boolean isLast_page = false;
    private boolean isLoading = false;

    public AdminReportingViewModel(){

        repository = new AdminReportingRepository();
        mrList = Transformations.switchMap(loadTrigger,aBoolean ->
                repository.getMRListData()
        );


        doctorList = Transformations.switchMap(filterTigger,s ->
                repository.getDoctorVisitList(mrId,date)
        );

    }



    public void triggerFetchMR() {
        loadTrigger.setValue(true);
    }

    public LiveData<List<UserModel>> getMrList() {
        return mrList;
    }




    public void setMrId(String mr_id){
        this.mrId = mr_id;
        executeFilter();
    }


    public void setDate(String date){
        this.date = date;
        executeFilter();
    }



    public void executeFilter(){
        if (!mrId.isEmpty() && !date.isEmpty()){
            filterTigger.setValue(mrId + "_" + date);
        }
    }



    public LiveData<List<DoctorVisitModel>> getDoctorList(){
        return doctorList;
    }







    public void resetFetchOrders(String userId, String date){
        this.mrId = userId;
        this.date = date;
        this.lastOrderId = "";
        this.isLast_page = false;
        this.isLoading = false;
        isLastPageLive.setValue(false);

        fetchNextPage();
        loadMPOAchievement(userId);

    }



    public void fetchNextPage(){

        if (isLoading || isLast_page){
            return;
        }


        isLoading = true;
        isLoadingLive.setValue(true);


        repository.fetchOrderHistory(mrId, date, lastOrderId, new AdminReportingRepository.OnPagedOrdersLoadedListener() {
            @Override
            public void onSuccess(List<OrderHistoryModel> orders, boolean isLastPage) {


                isLoading = false;
                isLoadingLive.setValue(false);
                isLast_page = isLastPage;
                isLastPageLive.setValue(isLastPage);


                if (!orders.isEmpty()){
                    lastOrderId = orders.get(orders.size() - 1).getOrderId();
                }

                pagedOrdersResult.setValue(orders);

            }

            @Override
            public void onError(String error) {

            }
        });



    }




    public LiveData<List<OrderHistoryModel>> getPagedOrdersResult() { return pagedOrdersResult; }
    public LiveData<Boolean> getIsLastPageLive() { return isLastPageLive; }
    public LiveData<Boolean> getIsLoadingLive() { return isLoadingLive; }
    public LiveData<String> getErrorLive() { return errorLive; }

























    public void loadGlobalDash(){



        repository.fetchGlobalTodayAnalytics(new AdminReportingRepository.OnGlobalAnalyticsLoadedListener() {
            @Override
            public void onSuccess(double totalSales, int pendingMemos) {

                globalTotalSalesLive.setValue(totalSales);
                globalPendingMemosLive.setValue(pendingMemos);

            }

            @Override
            public void onError(String error) {
                errorLive.setValue(error);
            }
        });




        repository.fetchTotalMRCount(new AdminReportingRepository.OnCountLoadedListener() {
            @Override
            public void onSuccess(int count) {
                totalMrCountLive.setValue(count);
            }

            @Override
            public void onError(String error) {
                errorLive.setValue(error);
            }
        });



    }






    public LiveData<Double> getGlobalTotalSalesLive() { return globalTotalSalesLive; }
    public LiveData<Integer> getGlobalPendingMemosLive() { return globalPendingMemosLive; }
    public LiveData<Integer> getGlobalOnlineMpoCountLive() { return totalMrCountLive; }















    // achievement
    private final MutableLiveData<Long> achievementTargetLive = new MutableLiveData<>();
    private final MutableLiveData<Double> achievementSalesLive = new MutableLiveData<>();
    private final MutableLiveData<Integer> achievementPercentageLive = new MutableLiveData<>();








    public void loadMPOAchievement(String userId){

        isLoadingLive.setValue(true);

        repository.fetchTargetAmount(userId, new AdminReportingRepository.OnTargetLoadedListener() {
            @Override
            public void onSuccess(long targetAmount) {
                achievementTargetLive.setValue(targetAmount);


                repository.fetchAllTimeSales(userId, new AdminReportingRepository.OnSalesLoadedListener() {
                    @Override
                    public void onSuccess(double totalSales) {

                        isLoadingLive.setValue(false);
                        achievementSalesLive.setValue(totalSales);

                        int percentage = 0;
                        if (targetAmount > 0) {
                            percentage = (int) ((totalSales / targetAmount) * 100);
                        }
                        achievementPercentageLive.setValue(percentage);


                    }

                    @Override
                    public void onError(String error) {
                        isLoadingLive.setValue(false);
                        errorLive.setValue(error);
                    }
                });


            }

            @Override
            public void onError(String error) {
                isLoadingLive.setValue(false);
                errorLive.setValue(error);
            }
        });



    }












    public LiveData<Long> getAchievementTargetLive() { return achievementTargetLive; }
    public LiveData<Double> getAchievementSalesLive() { return achievementSalesLive; }
    public LiveData<Integer> getAchievementPercentageLive() { return achievementPercentageLive; }






}
