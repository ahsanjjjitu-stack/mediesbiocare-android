package com.jitu.medicsbiocare.Adapter_Pack;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.jitu.medicsbiocare.Model_Pack.OrderItem;
import com.jitu.medicsbiocare.R;

import java.util.ArrayList;
import java.util.Locale;

public class OrderItemsAdapter extends RecyclerView.Adapter<OrderItemsAdapter.ViewHolder>{

    private  ArrayList<OrderItem> itemList;
    private  OnItemDeleteListener deleteListener;


    public interface OnItemDeleteListener {
        void onItemDeleted(int position, double itemPrice);
    }


    public OrderItemsAdapter(ArrayList<OrderItem> itemList, OnItemDeleteListener deleteListener) {
        this.itemList = itemList;
        this.deleteListener = deleteListener;
    }




    @NonNull
    @Override
    public OrderItemsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_selected_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderItemsAdapter.ViewHolder holder, int position) {

        OrderItem model = itemList.get(position);

        holder.tvItemProductName.setText(model.getProductName());

        double totalItemPrice = model.getQuantity() * model.getPrice();
        holder.tvItemDetails.setText(String.format(Locale.US, "Qty: %d  |  Unit Price: ৳ %.2f", model.getQuantity(), model.getPrice()));
        holder.tvItemTotalPrice.setText(String.format(Locale.US, "৳ %.2f", totalItemPrice));


        holder.btnDelete.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (deleteListener != null && currentPosition != RecyclerView.NO_POSITION) {
                deleteListener.onItemDeleted(currentPosition, totalItemPrice);
            }
        });


    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvItemProductName, tvItemDetails, tvItemTotalPrice;
        ImageView btnDelete;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvItemProductName = itemView.findViewById(R.id.tvItemProductName);
            tvItemDetails = itemView.findViewById(R.id.tvItemDetails);
            tvItemTotalPrice = itemView.findViewById(R.id.tvItemTotalPrice);
            btnDelete = itemView.findViewById(R.id.btnDelete);


        }
    }
}
