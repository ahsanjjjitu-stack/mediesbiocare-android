package com.jitu.medicsbiocare.Adapter_Pack;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.jitu.medicsbiocare.Model_Pack.DateModel;
import com.jitu.medicsbiocare.R;

import java.util.List;

public class Calender_Adapter extends RecyclerView.Adapter<Calender_Adapter.CalenderView> {

    private Context context;
    private  List<DateModel> dateList;
    private  OnDateClickListener listener;
    private int selectedPosition = 0;

    public interface OnDateClickListener {
        void onDateClick(DateModel dateModel);
    }


    public Calender_Adapter(Context context, List<DateModel> dateList, OnDateClickListener listener) {
        this.context = context;
        this.dateList = dateList;
        this.listener = listener;
    }




    @NonNull
    @Override
    public Calender_Adapter.CalenderView onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.calender_item,parent,false);
        return new CalenderView(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Calender_Adapter.CalenderView holder, int position) {

        DateModel model = dateList.get(position);

        holder.tvDayName.setText(model.getDayName());
        holder.tvDateNumber.setText(model.getDateNumber());


        if (position == selectedPosition){
            holder.tvDayName.setTextColor(Color.parseColor("#1493A5"));
            holder.tvDateNumber.setTextColor(Color.parseColor("#1493A5"));
            holder.viewSelectionDot.setVisibility(View.VISIBLE);
        }
        else {
            holder.tvDayName.setTextColor(Color.parseColor("#757575"));
            holder.tvDateNumber.setTextColor(Color.parseColor("#757575"));
            holder.viewSelectionDot.setVisibility(View.INVISIBLE);
        }


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int previousSelected = selectedPosition;
                selectedPosition = holder.getAdapterPosition();

                notifyItemChanged(previousSelected);
                notifyItemChanged(selectedPosition);

                listener.onDateClick(model);
            }
        });




    }

    @Override
    public int getItemCount() {
        return dateList.size();
    }



    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
        notifyDataSetChanged();
    }



    public class CalenderView extends RecyclerView.ViewHolder {

        TextView tvDayName, tvDateNumber;
        View viewSelectionDot;
        public CalenderView(@NonNull View itemView) {
            super(itemView);

            tvDayName = itemView.findViewById(R.id.tvDayName);
            tvDateNumber = itemView.findViewById(R.id.tvDateNumber);
            viewSelectionDot = itemView.findViewById(R.id.viewSelectionDot);


        }
    }
}
