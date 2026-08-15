package com.jitu.medicsbiocare.Adapter_Pack;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.jitu.medicsbiocare.Model_Pack.ReportItem;
import com.jitu.medicsbiocare.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReportingAdapter extends RecyclerView.Adapter<ReportingAdapter.ViewModel> {

    private List<ReportItem> reportItemList = new ArrayList<>();
    private final boolean isAreaType;


    public ReportingAdapter(boolean isAreaType) {
        this.isAreaType = isAreaType;
    }



    public void updateData(List<ReportItem> reportItemList){
        this.reportItemList = reportItemList;
        notifyDataSetChanged();
    }






    @NonNull
    @Override
    public ReportingAdapter.ViewModel onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reporting_product_row, parent, false);
        return new ViewModel(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportingAdapter.ViewModel holder, int position) {


        ReportItem reportItem = reportItemList.get(position);

        holder.tvProdRank.setText(String.valueOf(position + 1));

        holder.tvProdName.setText(reportItem.getName());

        if (isAreaType) {
            holder.tvProdQty.setText(String.format(Locale.US, "৳ %.2f", reportItem.getValue()));
        } else {
            holder.tvProdQty.setText((int) reportItem.getValue() + " Pcs");
        }




    }

    @Override
    public int getItemCount() {
        return reportItemList.size();
    }

    public class ViewModel extends RecyclerView.ViewHolder {
        TextView tvProdRank, tvProdName, tvProdQty;
        public ViewModel(@NonNull View itemView) {
            super(itemView);

            tvProdRank = itemView.findViewById(R.id.tvProdRank);
            tvProdName = itemView.findViewById(R.id.tvProdName);
            tvProdQty = itemView.findViewById(R.id.tvProdQty);

        }
    }
}
