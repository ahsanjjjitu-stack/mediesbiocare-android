package com.jitu.medicsbiocare.ViewModel_Pack;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.jitu.medicsbiocare.Model_Pack.Product;
import com.jitu.medicsbiocare.Repository_Pack.ProductRepository;

import java.util.ArrayList;
import java.util.List;

public class ProductView extends ViewModel {


    private ProductRepository repository;
    private LiveData<List<Product>> list;
    private final MutableLiveData<List<Product>> filterProductList = new MutableLiveData<>();


    public ProductView(){
        repository = new ProductRepository();
        list = repository.getProducts();
    }

    public LiveData<List<Product>> getProducts(){
        return list;
    }




    public LiveData<List<Product>> getFilteredProducts(){
        return filterProductList;
    }



    public void filterProduct(String q){

        List<Product> orginalList = list.getValue();

        if (orginalList == null) return;

        if (q != null && !q.isEmpty()){
            List<Product> filterList = new ArrayList<>();
            String lowercaseQuery = q.toLowerCase().trim();


            for (Product product : orginalList){

                if ((product.getTitle() != null && product.getTitle().toLowerCase().contains(lowercaseQuery)) ||
                        (product.getType() != null && product.getType().toLowerCase().contains(lowercaseQuery)) ||
                        (product.getSubtitle() != null && product.getSubtitle().toLowerCase().contains(lowercaseQuery))) {

                    filterList.add(product);
                }

            }
            filterProductList.setValue(filterList);

        }




    }















}
