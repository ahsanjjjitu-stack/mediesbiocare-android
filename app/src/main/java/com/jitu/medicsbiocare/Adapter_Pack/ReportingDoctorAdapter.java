package com.jitu.medicsbiocare.Adapter_Pack;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.jitu.medicsbiocare.Model_Pack.TourPlanModel;
import com.jitu.medicsbiocare.OtherActivity.DoctorVisitingActivity;
import com.jitu.medicsbiocare.R;

import java.util.List;

public class ReportingDoctorAdapter extends RecyclerView.Adapter<ReportingDoctorAdapter.DoctorViewHolder> {


    private Context context;
    private List<TourPlanModel> doctorList;


    public ReportingDoctorAdapter(Context context, List<TourPlanModel> doctorList) {
        this.context = context;
        this.doctorList = doctorList;
    }


    @NonNull
    @Override
    public ReportingDoctorAdapter.DoctorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reporting_doctor_row, parent, false);
        return new DoctorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportingDoctorAdapter.DoctorViewHolder holder, int position) {

        TourPlanModel model = doctorList.get(position);

        holder.tvDocName.setText(model.getDoctorName());
        holder.tvHospitalName.setText(model.getHospitalName());



        holder.main.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, DoctorVisitingActivity.class);
                intent.putExtra("model",model);
                context.startActivity(intent);
            }
        });




    }

    @Override
    public int getItemCount() {
        return doctorList.size();
    }

    public class DoctorViewHolder extends RecyclerView.ViewHolder {
        TextView tvDocName, tvHospitalName, tvVisitStatus;
        View iconIndicator;
        CardView main;
        public DoctorViewHolder(@NonNull View itemView) {
            super(itemView);

            main = itemView.findViewById(R.id.main);
            tvDocName = itemView.findViewById(R.id.tvDocName);
            tvHospitalName = itemView.findViewById(R.id.tvHospitalName);
            tvVisitStatus = itemView.findViewById(R.id.tvVisitStatus);
            iconIndicator = itemView.findViewById(R.id.iconIndicator);


        }
    }
}
