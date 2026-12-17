package com.example.clinicpatientregister;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class PatientAdapter extends
        RecyclerView.Adapter<PatientAdapter.PatientViewHolder> {

    public interface OnPatientClickListener {
        void onPatientClick(Patient patient);
    }

    private final List<Patient> patients =
            new ArrayList<>();

    private final OnPatientClickListener listener;

    public PatientAdapter(OnPatientClickListener listener) {

        this.listener = listener;
    }

    public void setPatients(List<Patient> newPatients) {

        patients.clear();

        patients.addAll(newPatients);

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PatientViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(
                        R.layout.item_patient,
                        parent,
                        false
                );

        return new PatientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull PatientViewHolder holder,
            int position) {

        Patient patient = patients.get(position);

        holder.name.setText(
                patient.getFullName() != null ? patient.getFullName() : ""
        );

        holder.id.setText(
                "Patient ID: " + (patient.getPatientId() != null ? patient.getPatientId() : "")
        );

        holder.details.setText(
                (patient.getGender() != null ? patient.getGender() : "") + " | " +
                        patient.getAge() + " years | " +
                        (patient.getPhone() != null ? patient.getPhone() : "")
        );

        holder.ward.setText(
                "Ward: " + (patient.getWard() != null ? patient.getWard() : "") +
                        " | " +
                        (patient.isAdmitted()
                                ? "Admitted"
                                : "Not admitted")
        );

        holder.itemView.setOnClickListener(v ->
                listener.onPatientClick(patient)
        );
    }

    @Override
    public int getItemCount() {

        return patients.size();
    }

    static class PatientViewHolder
            extends RecyclerView.ViewHolder {

        TextView name, id, details, ward;

        public PatientViewHolder(
                @NonNull View itemView) {

            super(itemView);

            name = itemView.findViewById(
                    R.id.txtName
            );

            id = itemView.findViewById(
                    R.id.txtId
            );

            details = itemView.findViewById(
                    R.id.txtDetails
            );

            ward = itemView.findViewById(
                    R.id.txtWard
            );
        }
    }
}