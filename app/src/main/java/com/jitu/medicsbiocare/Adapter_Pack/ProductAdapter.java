package com.jitu.medicsbiocare.Adapter_Pack;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.jitu.medicsbiocare.Model_Pack.Product;
import com.jitu.medicsbiocare.OtherActivity.ProductDetailsActivity;
import com.jitu.medicsbiocare.R;

import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductView> {
    List<Product> list = new ArrayList<>();
    public void submitList(List<Product> list){
        this.list = list;
        notifyDataSetChanged();
    }



    @NonNull
    @Override
    public ProductAdapter.ProductView onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.products_item, parent, false);
        return new ProductView(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductAdapter.ProductView holder, int position) {


        Product product = list.get(position);

        holder.txtProductTitle.setText(product.getTitle());
        holder.txtProductSub.setText(product.getSubtitle());
        holder.txtTag.setText(product.getType());




        if (product.getImage_url() != null && !product.getImage_url().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(product.getImage_url())
                    .into(holder.imgProduct);
        }



        holder.btnViewDetails.setOnClickListener(v -> {

            Context context = v.getContext();
            Intent intent = new Intent(context, ProductDetailsActivity.class);
            intent.putExtra("product",product);
            context.startActivity(intent);


        });


        holder.itemView.setOnClickListener(v ->{
            Context context = v.getContext();
            Intent intent = new Intent(context, ProductDetailsActivity.class);
            intent.putExtra("product",product);
            context.startActivity(intent);
        });





    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ProductView extends RecyclerView.ViewHolder {

        TextView txtTag, txtProductTitle, txtProductSub;
        ImageView imgProduct;
        View btnViewDetails;

        public ProductView(@NonNull View itemView) {
            super(itemView);

            txtTag = itemView.findViewById(R.id.txtTag);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            txtProductTitle = itemView.findViewById(R.id.txtProductTitle);
            txtProductSub = itemView.findViewById(R.id.txtProductSub);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);

        }
    }
}
