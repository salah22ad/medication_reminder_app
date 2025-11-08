package com.hpp.medicationremimber.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hpp.medicationremimber.R;
import com.hpp.medicationremimber.models.Medication;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MedicationAdapter extends RecyclerView.Adapter<MedicationAdapter.MedicationViewHolder> {
    
    private List<Medication> medications = new ArrayList<>();
    private OnMedicationClickListener listener;
    
    public interface OnMedicationClickListener {
        void onMedicationClick(Medication medication);
        void onMedicationDelete(Medication medication);
    }
    
    public MedicationAdapter(OnMedicationClickListener listener) {
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public MedicationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_medication, parent, false);
        return new MedicationViewHolder(view, listener);
    }
    
    @Override
    public void onBindViewHolder(@NonNull MedicationViewHolder holder, int position) {
        Medication medication = medications.get(position);
        holder.bind(medication);
    }
    
    @Override
    public int getItemCount() {
        return medications.size();
    }
    
    public void updateMedications(List<Medication> newMedications) {
        this.medications = newMedications;
        notifyDataSetChanged();
    }
    
    public void addMedication(Medication medication) {
        medications.add(medication);
        notifyItemInserted(medications.size() - 1);
    }
    
    public void removeMedication(Medication medication) {
        int position = medications.indexOf(medication);
        if (position != -1) {
            medications.remove(position);
            notifyItemRemoved(position);
        }
    }
    
    public void updateMedication(Medication medication) {
        int position = medications.indexOf(medication);
        if (position != -1) {
            medications.set(position, medication);
            notifyItemChanged(position);
        }
    }
    
    static class MedicationViewHolder extends RecyclerView.ViewHolder {
        
        private TextView tvMedicationName;
        private TextView tvMedicationType;
        private TextView tvDosage;
        private TextView tvInstructions;
        private TextView tvSchedule;
        private TextView tvStatus;
        private ImageButton btnEdit;
        private ImageButton btnDelete;
        private LinearLayout medicationItem;
        
        private SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        
        public MedicationViewHolder(@NonNull View itemView, OnMedicationClickListener listener) {
            super(itemView);
            
            tvMedicationName = itemView.findViewById(R.id.tv_medication_name);
            tvMedicationType = itemView.findViewById(R.id.tv_medication_type);
            tvDosage = itemView.findViewById(R.id.tv_dosage);
            tvInstructions = itemView.findViewById(R.id.tv_instructions);
            tvSchedule = itemView.findViewById(R.id.tv_schedule);
            tvStatus = itemView.findViewById(R.id.tv_status);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);
            medicationItem = itemView.findViewById(R.id.medication_item);
            
            btnEdit.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onMedicationClick(medications.get(position));
                }
            });
            
            btnDelete.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onMedicationDelete(medications.get(position));
                }
            });
            
            medicationItem.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onMedicationClick(medications.get(position));
                }
            });
        }
        
        public void bind(Medication medication) {
            tvMedicationName.setText(medication.getName());
            tvMedicationType.setText(medication.getType());
            tvDosage.setText(medication.getDosage());
            
            // Set instructions
            if (medication.getInstructions() != null && !medication.getInstructions().isEmpty()) {
                tvInstructions.setText(medication.getInstructions());
                tvInstructions.setVisibility(android.view.View.VISIBLE);
            } else {
                tvInstructions.setVisibility(android.view.View.GONE);
            }
            
            // Set schedule
            String scheduleText = getScheduleText(medication);
            tvSchedule.setText(scheduleText);
            
            // Set status
            String statusText = medication.isActive() ? "نشط" : "غير نشط";
            tvStatus.setText(statusText);
            tvStatus.setBackgroundColor(medication.isActive() ? 
                itemView.getContext().getColor(R.color.success) : 
                itemView.getContext().getColor(R.color.error));
            
            // Set color based on medication type
            int colorResId = getColorForMedicationType(medication.getType());
            tvMedicationName.setTextColor(itemView.getContext().getColor(colorResId));
        }
        
        private String getScheduleText(Medication medication) {
            StringBuilder schedule = new StringBuilder();
            
            // Add reminder type
            switch (medication.getReminderType()) {
                case DAILY:
                    schedule.append("يومي");
                    break;
                case WEEKLY:
                    schedule.append("أسبوعي");
                    break;
                case MONTHLY:
                    schedule.append("شهري");
                    break;
                case CUSTOM:
                    schedule.append("مخصص");
                    break;
            }
            
            // Add times if available
            if (medication.getReminderTimes() != null && !medication.getReminderTimes().isEmpty()) {
                schedule.append(" - ");
                for (int i = 0; i < medication.getReminderTimes().size(); i++) {
                    if (i > 0) {
                        schedule.append(", ");
                    }
                    schedule.append(medication.getReminderTimes().get(i));
                }
            }
            
            return schedule.toString();
        }
        
        private int getColorForMedicationType(String type) {
            if (type == null) return R.color.on_surface;
            
            type = type.toLowerCase();
            switch (type) {
                case "tablet":
                case "قرص":
                    return R.color.medicine_blue;
                case "capsule":
                case "كبسولة":
                    return R.color.medicine_green;
                case "liquid":
                case "سائل":
                    return R.color.medicine_orange;
                case "injection":
                case "حقنة":
                    return R.color.medicine_red;
                case "cream":
                case "كريم":
                    return R.color.medicine_purple;
                case "vitamin":
                case "فيتامين":
                    return R.color.medicine_brown;
                default:
                    return R.color.on_surface;
            }
        }
    }
}